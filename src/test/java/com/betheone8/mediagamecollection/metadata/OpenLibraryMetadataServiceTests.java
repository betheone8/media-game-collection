package com.betheone8.mediagamecollection.metadata;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenLibraryMetadataServiceTests {

    @Test
    void mapsOpenLibraryResponseToSafeBookSuggestions() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        OpenLibraryMetadataService service = new OpenLibraryMetadataService(builder, new ObjectMapper());
        server.expect(requestTo(containsString("/search.json")))
                .andExpect(requestTo(containsString("q=Earthsea")))
                .andRespond(withSuccess("""
                        {
                          "docs": [
                            {
                              "key": "/works/OL598181W",
                              "title": "A Wizard of Earthsea",
                              "author_name": ["Ursula K. Le Guin"],
                              "first_publish_year": 1968,
                              "isbn": ["9780547773742"],
                              "cover_i": 8231856
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<BookMetadataSuggestion> results = service.searchBooks("Earthsea");

        assertEquals(1, results.size());
        BookMetadataSuggestion book = results.getFirst();
        assertEquals("A Wizard of Earthsea", book.title());
        assertEquals("Ursula K. Le Guin", book.authors());
        assertEquals(1968, book.firstPublishYear());
        assertEquals("9780547773742", book.isbn());
        assertTrue(book.coverUrl().endsWith("8231856-M.jpg"));
        assertEquals("https://openlibrary.org/works/OL598181W", book.sourceUrl());
        server.verify();
    }

    @Test
    void reportsExternalFailureWithoutExposingTechnicalDetails() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        OpenLibraryMetadataService service = new OpenLibraryMetadataService(builder, new ObjectMapper());
        server.expect(requestTo(containsString("/search.json")))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        MetadataLookupException exception = assertThrows(
                MetadataLookupException.class,
                () -> service.searchBooks("temporarily unavailable")
        );

        assertTrue(exception.getMessage().contains("本地收藏功能不受影响"));
    }
}
