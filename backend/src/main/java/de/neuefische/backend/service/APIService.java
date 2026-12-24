package de.neuefische.backend.service;


import de.neuefische.backend.dto.ApodResponse;
import de.neuefische.backend.model.NasaPicture;
import de.neuefische.backend.repository.FavouritesRepository;
import org.jsoup.Jsoup;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class APIService {

    private static final String APOD_URI = "/wp-json/wp/v2/apod-basic?per_page={size}&page={page}";
    private static final String TOTAL_HEADER = "X-WP-Total";
    private static final int PAGE_SIZE = 10;

    private final WebClient webClient;
    private final FavouritesRepository pictureRepository;

    public APIService(WebClient webClient, FavouritesRepository pictureRepository){
        this.webClient = webClient;
        this.pictureRepository = pictureRepository;
    }

    public NasaPicture getPictureOfTheDay(){
        return firstPicture(fetchPage(1, 1));
    }

    public NasaPicture getRandomPicture() {
        // The feed has no random mode, but with one picture per page every page is one picture.
        int total = totalPictures(fetchPage(1, 1));
        int randomPage = ThreadLocalRandom.current().nextInt(total) + 1;
        return firstPicture(fetchPage(1, randomPage));
    }

    public List<NasaPicture> getArchive(int pageNumber) {
        return toPictures(fetchPage(PAGE_SIZE, pageNumber));
    }

    public NasaPicture saveNewPicture(NasaPicture nasaPicture) {
        return pictureRepository.insert(nasaPicture);
    }

    public List<NasaPicture> getFavourites() {
        return pictureRepository.findAll();
    }

    public void deletePicture(String id) {
        pictureRepository.deleteById(id);
    }

    private ResponseEntity<List<ApodResponse>> fetchPage(int size, int page) {
        return webClient
                .get()
                .uri(APOD_URI, size, page)
                .retrieve()
                .toEntityList(ApodResponse.class)
                .block();
    }

    private int totalPictures(ResponseEntity<List<ApodResponse>> response) {
        String total = response.getHeaders().getFirst(TOTAL_HEADER);
        try {
            return Math.max(1, Integer.parseInt(total));
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "NASA did not report the number of pictures", e);
        }
    }

    private NasaPicture firstPicture(ResponseEntity<List<ApodResponse>> response) {
        return toPictures(response).stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_GATEWAY, "NASA returned no picture"));
    }

    private List<NasaPicture> toPictures(ResponseEntity<List<ApodResponse>> response) {
        List<ApodResponse> body = response.getBody();
        return body == null ? List.of() : body.stream().map(this::toPicture).toList();
    }

    private NasaPicture toPicture(ApodResponse apod) {
        return NasaPicture.builder()
                .title(plainText(apod.getTitle()))
                .date(apod.getDate())
                .explanation(plainText(apod.getExplanation()).replaceFirst("^Explanation:\\s*", ""))
                .copyright(plainText(apod.getCopyright()).replaceFirst("^(Image )?(Credit( & Copyright)?|Copyright)\\s*:\\s*", ""))
                .url(apod.getHdurl())
                .hdurl(apod.getHdurl())
                .mediaType(apod.getMediaType())
                .build();
    }

    private String plainText(String html) {
        return html == null ? "" : Jsoup.parse(html).text();
    }

}
