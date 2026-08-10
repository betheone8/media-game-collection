package com.betheone8.mediagamecollection.metadata;

import org.springframework.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.net.http.HttpClient;
import java.time.Duration;

@Service
public class OpenLibraryMetadataService {

    private static final String OPEN_LIBRARY_BASE_URL = "https://openlibrary.org";
    private static final String COVER_BASE_URL = "https://covers.openlibrary.org/b/id/";
    private static final int RESULT_LIMIT = 6;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public OpenLibraryMetadataService(ObjectMapper objectMapper) {
        this(defaultBuilder(), objectMapper);
    }

    OpenLibraryMetadataService(RestClient.Builder builder, ObjectMapper objectMapper) {
        this.restClient = builder
                .baseUrl(OPEN_LIBRARY_BASE_URL)
                .defaultHeader(HttpHeaders.USER_AGENT, "MediaShelf/0.0.1 personal-media-library")
                .build();
        this.objectMapper = objectMapper;
    }

    public List<BookMetadataSuggestion> searchBooks(String query) {
        String normalizedQuery = normalizeQuery(query);
        try {
            String response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search.json")
                            .queryParam("q", normalizedQuery)
                            .queryParam("fields", "key,title,author_name,first_publish_year,isbn,cover_i")
                            .queryParam("limit", RESULT_LIMIT)
                            .build())
                    .retrieve()
                    .body(String.class);
            return parseSuggestions(response);
        } catch (RestClientException | JacksonException exception) {
            throw new MetadataLookupException("Open Library 暂时无法访问，请稍后重试；本地收藏功能不受影响。", exception);
        }
    }

    private List<BookMetadataSuggestion> parseSuggestions(String response) throws JacksonException {
        if (response == null || response.isBlank()) {
            return List.of();
        }
        JsonNode docs = objectMapper.readTree(response).path("docs");
        if (!docs.isArray()) {
            return List.of();
        }
        List<BookMetadataSuggestion> suggestions = new ArrayList<>();
        for (JsonNode doc : docs) {
            String title = limitedText(doc.path("title").stringValue(null), 255);
            if (title == null) {
                continue;
            }
            String authors = joinAuthors(doc.path("author_name"));
            Integer firstPublishYear = doc.path("first_publish_year").canConvertToInt()
                    ? doc.path("first_publish_year").asInt()
                    : null;
            String isbn = firstText(doc.path("isbn"), 32);
            long coverId = doc.path("cover_i").asLong(0);
            String coverUrl = coverId > 0 ? COVER_BASE_URL + coverId + "-M.jpg" : null;
            String key = doc.path("key").stringValue("");
            String sourceUrl = key.startsWith("/") ? OPEN_LIBRARY_BASE_URL + key : OPEN_LIBRARY_BASE_URL;
            suggestions.add(new BookMetadataSuggestion(
                    title,
                    authors,
                    firstPublishYear,
                    isbn,
                    coverUrl,
                    sourceUrl
            ));
        }
        return List.copyOf(suggestions);
    }

    private static String normalizeQuery(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("请输入书名、作者或 ISBN");
        }
        String normalized = query.trim();
        if (normalized.length() > 120) {
            throw new IllegalArgumentException("检索词不能超过 120 个字符");
        }
        return normalized;
    }

    private static String joinAuthors(JsonNode authorsNode) {
        if (!authorsNode.isArray()) {
            return null;
        }
        List<String> authors = new ArrayList<>();
        for (JsonNode author : authorsNode) {
            String name = limitedText(author.stringValue(null), 255);
            if (name != null) {
                authors.add(name);
            }
        }
        return limitedText(String.join(", ", authors), 255);
    }

    private static String firstText(JsonNode values, int maxLength) {
        if (!values.isArray() || values.isEmpty()) {
            return null;
        }
        return limitedText(values.get(0).stringValue(null), maxLength);
    }

    private static String limitedText(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        return normalized.length() <= maxLength ? normalized : normalized.substring(0, maxLength);
    }

    private static RestClient.Builder defaultBuilder() {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        return RestClient.builder().requestFactory(requestFactory);
    }
}
