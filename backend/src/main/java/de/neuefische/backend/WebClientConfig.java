package de.neuefische.backend;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;


@Configuration
@ConditionalOnProperty(name = "nasa-api-active", havingValue = "true", matchIfMissing = true)
public class WebClientConfig {

    // An archive page can come close to the default limit of 256 KB.
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;

    @Bean
    public WebClient getWebClient(){
        return WebClient.builder()
                .baseUrl("https://science.nasa.gov")
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(MAX_RESPONSE_BYTES))
                .build();
    }

}
