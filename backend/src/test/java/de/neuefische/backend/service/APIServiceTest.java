package de.neuefische.backend.service;

import de.neuefische.backend.model.NasaPicture;
import de.neuefische.backend.repository.FavouritesRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;


class APIServiceTest {

    private static final String PICTURE = """
            [{
                "title": "Stars &amp; Dust",
                "date": "2026-12-24",
                "explanation": "<strong>Explanation:</strong> Many <a href=\\"https://example.org\\">lights</a>",
                "copyright": "<b> Image Credit: </b> <a href=\\"https://www.nasa.gov/\\">NASA</a>",
                "url": "https://science.nasa.gov/image-article/stars/",
                "hdurl": "https://assets.science.nasa.gov/stars.jpg",
                "media_type": "image",
                "basic_html": "<!doctype html>"
            }]
            """;

    private final List<URI> requests = new ArrayList<>();

    @Test
    void pictureOfTheDay_isNewestEntryWithPlainTextAndImageUrl() {
        NasaPicture actual = serviceAnswering(PICTURE, "11507").getPictureOfTheDay();

        assertEquals(NasaPicture.builder()
                .title("Stars & Dust")
                .date("2026-12-24")
                .explanation("Many lights")
                .copyright("NASA")
                .url("https://assets.science.nasa.gov/stars.jpg")
                .hdurl("https://assets.science.nasa.gov/stars.jpg")
                .mediaType("image")
                .build(), actual);
        assertEquals(List.of(URI.create("/wp-json/wp/v2/apod-basic?per_page=1&page=1")), requests);
    }

    @Test
    void missingTexts_becomeEmptyStrings() {
        NasaPicture actual = serviceAnswering("[{\"date\": \"2018-10-30\"}]", "1").getPictureOfTheDay();

        assertEquals("", actual.getTitle());
        assertEquals("", actual.getExplanation());
        assertEquals("", actual.getCopyright());
    }

    @Test
    void archive_requestsTenPicturesOfTheGivenPage() {
        List<NasaPicture> actual = serviceAnswering(PICTURE, "11507").getArchive(3);

        assertEquals(1, actual.size());
        assertEquals(List.of(URI.create("/wp-json/wp/v2/apod-basic?per_page=10&page=3")), requests);
    }

    @Test
    void archive_isEmptyAfterTheLastPage() {
        assertEquals(List.of(), serviceAnswering("[]", "0").getArchive(9999));
    }

    @Test
    void randomPicture_staysWithinTheReportedTotal() {
        APIService service = serviceAnswering(PICTURE, "3");

        for (int i = 0; i < 50; i++) {
            service.getRandomPicture();
        }

        assertEquals(100, requests.size());
        assertTrue(requests.stream().allMatch(uri -> uri.getQuery().matches("per_page=1&page=[123]")));
        assertTrue(requests.stream().anyMatch(uri -> !uri.getQuery().endsWith("&page=1")));
    }

    @Test
    void noPicture_isReportedAsBadGateway() {
        APIService service = serviceAnswering("[]", "0");

        ResponseStatusException actual = assertThrows(ResponseStatusException.class, service::getPictureOfTheDay);

        assertTrue(actual.getMessage().contains("502"));
    }

    @Test
    void missingTotal_isReportedAsBadGateway() {
        APIService service = serviceAnswering(PICTURE, null);

        ResponseStatusException actual = assertThrows(ResponseStatusException.class, service::getRandomPicture);

        assertTrue(actual.getMessage().contains("502"));
    }

    private APIService serviceAnswering(String json, String total) {
        WebClient webClient = WebClient.builder()
                .exchangeFunction(request -> {
                    requests.add(request.url());
                    ClientResponse.Builder response = ClientResponse.create(HttpStatus.OK)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    if (total != null) {
                        response.header("X-WP-Total", total);
                    }
                    return Mono.just(response.body(json).build());
                })
                .build();
        return new APIService(webClient, mock(FavouritesRepository.class));
    }
}
