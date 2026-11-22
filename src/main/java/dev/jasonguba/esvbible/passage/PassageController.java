package dev.jasonguba.esvbible.passage;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.jasonguba.esvbible.clients.ESVCrosswayClient;
import dev.jasonguba.esvbible.models.BibleBook;
import dev.jasonguba.esvbible.models.PassageParagraph;

@RestController
@RequestMapping("/api/passages")
public class PassageController {

    private final ESVCrosswayClient esvCrosswayClient;

    public PassageController(ESVCrosswayClient esvCrosswayClient) {
        this.esvCrosswayClient = esvCrosswayClient;
    }

    @GetMapping("/{bookCode}/{chapterNumber}")
    public PassageResponse getPassage(
        @PathVariable String bookCode,
        @PathVariable int chapterNumber
    ) {
        BibleBook bibleBook = BibleBook.requireValidChapter(bookCode, chapterNumber);

        List<PassageParagraph> paragraphs = esvCrosswayClient.getChapterParagraphs(bibleBook, chapterNumber);
        String reference = bibleBook.buildReference(chapterNumber);
        
        return new PassageResponse(reference, paragraphs);
    }

}
