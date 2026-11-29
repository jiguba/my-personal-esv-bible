package dev.jasonguba.esvbible.clients;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import dev.jasonguba.esvbible.models.BibleBook;
import dev.jasonguba.esvbible.models.PassageSection;

@Component
public class ESVCrosswayClient {
    private static final Logger logger = LoggerFactory.getLogger(ESVCrosswayClient.class);

    private static final String BASE_URL = "https://api.esv.org";
    private static final String PASSAGE_PATH = "/v3/passage/text/";

    private final RestClient restClient;
    private final String apiKey;

    public ESVCrosswayClient(RestClient.Builder restClientBuilder, @Value("${esvbible.api.key}") String apiKey) {
        this.restClient = restClientBuilder
                .baseUrl(BASE_URL)
                .build();

        if (apiKey.isBlank()) {
            logger.warn("ESV API key not configured");
        }
        this.apiKey = apiKey;
    }

    public List<PassageSection> getChapterSections(BibleBook bibleBook, int chapterNumber) {
        if (this.apiKey.isBlank()) {
            throw new FailedPassageTextFetchException("ESV API key not configured");
        }

        try {
            String reference = bibleBook.buildReference(chapterNumber);

            ESVCrosswayResponse response = restClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(PASSAGE_PATH)
                            .queryParam("q", reference)
                            .queryParam("include-passage-references", false)
                            .queryParam("include-footnotes", false)
                            .queryParam("indent-paragraphs", 0)
                            .queryParam("indent-poetry-lines", ESVTextParser.POETRY_INDENT_WIDTH)
                            .queryParam("include-short-copyright", false)
                            .queryParam("include-heading-horizontal-lines", true)
                            .build())
                    .header("Authorization", apiKey)
                    .retrieve()
                    .body(ESVCrosswayResponse.class);

            if (response == null || response.passages() == null || response.passages().isEmpty()) {
                throw new FailedPassageTextFetchException("ESV returned no passage text.");
            }

            String passageText = response.passages().get(0);

            return ESVTextParser.parse(passageText);
        } catch (RestClientException e) {
            throw new FailedPassageTextFetchException("Could not get passage text.", e);
        }
    }
}
