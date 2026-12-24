package de.neuefische.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One entry of NASA's APOD feed. "url" is left out on purpose: it links to the
 * article page, the picture itself is in "hdurl". Texts contain HTML.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApodResponse {
    private String title;
    private String date;
    private String explanation;
    private String copyright;
    private String hdurl;
    @JsonProperty("media_type")
    private String mediaType;
}
