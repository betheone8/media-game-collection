package com.betheone8.mediagamecollection.metadata;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class TvMazeMetadataService {

    private static final String TVMAZE_BASE_URL = "https://api.tvmaze.com";
    private static final int RESULT_LIMIT = 6;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public TvMazeMetadataService(ObjectMapper objectMapper) {
        this(defaultBuilder(), objectMapper);
    }

    TvMazeMetadataService(RestClient.Builder builder, ObjectMapper objectMapper) {
        this.restClient = builder
                .baseUrl(TVMAZE_BASE_URL)
                .defaultHeader(HttpHeaders.USER_AGENT, "MediaShelf/0.0.1 personal-media-library")
                .build();
        this.objectMapper = objectMapper;
    }

    public List<ScreenMetadataSuggestion> searchSeries(String query) {
        String normalizedQuery = normalizeQuery(query);
        try {
            String response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/shows")
                            .queryParam("q", normalizedQuery)
                            .build())
                    .retrieve()
                    .body(String.class);
            return parseSuggestions(response);
        } catch (RestClientException | JacksonException exception) {
            throw new MetadataLookupException("TVmaze 暂时无法访问，请稍后重试；本地收藏功能不受影响。", exception);
        }
    }

    private List<ScreenMetadataSuggestion> parseSuggestions(String response) throws JacksonException {
        if (response == null || response.isBlank()) {
            return List.of();
        }
        JsonNode root = objectMapper.readTree(response);
        if (!root.isArray()) {
            return List.of();
        }
        List<ScreenMetadataSuggestion> suggestions = new ArrayList<>();
        for (JsonNode result : root) {
            JsonNode show = result.path("show");
            String title = limitedText(show.path("name").stringValue(null), 255);
            if (title == null) {
                continue;
            }
            Integer runtime = positiveInteger(show.path("runtime"));
            if (runtime == null) {
                runtime = positiveInteger(show.path("averageRuntime"));
            }
            suggestions.add(new ScreenMetadataSuggestion(
                    title,
                    parseDate(show.path("premiered").stringValue(null)),
                    runtime,
                    joinValues(show.path("genres"), 255),
                    limitedText(show.path("language").stringValue(null), 64),
                    safeHttpUrl(show.path("image").path("medium").stringValue(null), 1000),
                    safeHttpUrl(show.path("url").stringValue(null), 1000)
            ));
            if (suggestions.size() == RESULT_LIMIT) {
                break;
            }
        }
        return List.copyOf(suggestions);
    }

    private static String normalizeQuery(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("请输入剧集名称");
        }
        String normalized = query.trim();
        if (normalized.length() > 120) {
            throw new IllegalArgumentException("检索词不能超过 120 个字符");
        }
        return normalized;
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private static Integer positiveInteger(JsonNode node) {
        if (!node.canConvertToInt()) {
            return null;
        }
        int value = node.asInt();
        return value > 0 ? value : null;
    }

    private static String joinValues(JsonNode values, int maxLength) {
        if (!values.isArray()) {
            return null;
        }
        List<String> normalized = new ArrayList<>();
        for (JsonNode value : values) {
            String text = limitedText(value.stringValue(null), maxLength);
            if (text != null) {
                normalized.add(text);
            }
        }
        return limitedText(String.join("、", normalized), maxLength);
    }

    private static String safeHttpUrl(String value, int maxLength) {
        String normalized = limitedText(value, maxLength);
        if (normalized == null) {
            return null;
        }
        try {
            URI uri = URI.create(normalized);
            return ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null ? normalized : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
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
