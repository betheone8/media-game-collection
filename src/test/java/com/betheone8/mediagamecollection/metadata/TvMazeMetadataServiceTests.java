package com.betheone8.mediagamecollection.metadata;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TvMazeMetadataServiceTests {

    @Test
    void mapsTvMazeResponseToSafeSeriesSuggestions() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        TvMazeMetadataService service = new TvMazeMetadataService(builder, new ObjectMapper());
        server.expect(requestTo(containsString("/search/shows")))
                .andExpect(requestTo(containsString("q=Dark")))
                .andRespond(withSuccess("""
                        [
                          {
                            "show": {
                              "name": "Dark",
                              "language": "German",
                              "genres": ["Drama", "Science-Fiction"],
                              "premiered": "2017-12-01",
                              "runtime": null,
                              "averageRuntime": 52,
                              "url": "https://www.tvmaze.com/shows/17861/dark",
                              "image": {"medium": "https://static.tvmaze.com/uploads/images/medium_portrait/111/278698.jpg"}
                            }
                          }
                        ]
                        """, MediaType.APPLICATION_JSON));

        List<ScreenMetadataSuggestion> results = service.searchSeries("Dark");

        assertEquals(1, results.size());
        ScreenMetadataSuggestion series = results.getFirst();
        assertEquals("Dark", series.title());
        assertEquals(LocalDate.of(2017, 12, 1), series.releaseDate());
        assertEquals(52, series.durationMinutes());
        assertEquals("Drama、Science-Fiction", series.genres());
        assertEquals("German", series.language());
        assertTrue(series.coverUrl().startsWith("https://static.tvmaze.com/"));
        assertEquals("https://www.tvmaze.com/shows/17861/dark", series.sourceUrl());
        server.verify();
    }

    @Test
    void ignoresUnsafeExternalUrls() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        TvMazeMetadataService service = new TvMazeMetadataService(builder, new ObjectMapper());
        server.expect(requestTo(containsString("q=Unsafe")))
                .andRespond(withSuccess("""
                        [{"show":{"name":"Unsafe","url":"javascript:alert(1)","image":{"medium":"data:text/html,bad"}}}]
                        """, MediaType.APPLICATION_JSON));

        ScreenMetadataSuggestion series = service.searchSeries("Unsafe").getFirst();

        assertNull(series.coverUrl());
        assertNull(series.sourceUrl());
        server.verify();
    }

    @Test
    void reportsExternalFailureWithoutExposingTechnicalDetails() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        TvMazeMetadataService service = new TvMazeMetadataService(builder, new ObjectMapper());
        server.expect(requestTo(containsString("/search/shows")))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        MetadataLookupException exception = assertThrows(
                MetadataLookupException.class,
                () -> service.searchSeries("rate limited")
        );

        assertTrue(exception.getMessage().contains("本地收藏功能不受影响"));
    }
}
