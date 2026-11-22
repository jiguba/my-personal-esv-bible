package dev.jasonguba.esvbible.clients;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import dev.jasonguba.esvbible.models.PassageParagraph;
import dev.jasonguba.esvbible.models.VerseSegment;

public class ESVTextParserTest {
    @Test
    void parseReturnsEmptyListForBlankInput() {
        var expected = List.of();

        var result = ESVTextParser.parse("");
        assertEquals(expected, result);
    }

    @Test
    void parseSplitsSingleParagraphIntoVerseSegments() {
        var expected = List.of(
            new PassageParagraph(List.of(
                new VerseSegment(1, "In the beginning."),
                new VerseSegment(2, "And the earth.")
            ))
        );
        var result = ESVTextParser.parse("[1] In the beginning. [2] And the earth.");
        assertEquals(expected, result);
    }

    @Test
    void parseSplitsParagraphsOnBlankLines() {
        var expected = List.of(
            new PassageParagraph(List.of(
                new VerseSegment(1, "A.")
            )),
            new PassageParagraph(List.of(
                new VerseSegment(2, "B.")
            ))
        );
        var result = ESVTextParser.parse("[1] A.\n\n[2] B.");
        assertEquals(expected, result);
    }

    @Test
    void parseTreatsHeadingAsSegmentWithoutVerseNumber() {
        var expected = List.of(
            new PassageParagraph(List.of(
                new VerseSegment(null, "The Creation")
            )),
            new PassageParagraph(List.of(
                new VerseSegment(1, "In the beginning.")
            ))
        );
        var result = ESVTextParser.parse("The Creation\n\n[1] In the beginning.");
        assertEquals(expected, result);
    }

    @Test
    void parseKeepsTextBeforeFirstMarkerAsSegmentWithoutVerseNumber() {
        var expected = List.of(
            new PassageParagraph(List.of(
                new VerseSegment(null, "continued text."),
                new VerseSegment(5, "Next verse.")
            ))
        );
        var result = ESVTextParser.parse("continued text. [5] Next verse.");
        assertEquals(expected, result);
    }

    @Test
    void parseReadsMultiDigitVerseNumbers() {
        var expected = List.of(
            new PassageParagraph(List.of(
                new VerseSegment(10, "Ten."),
                new VerseSegment(11, "Eleven.")
            ))
        );
        var result = ESVTextParser.parse("[10] Ten. [11] Eleven.");
        assertEquals(expected, result);
    }

    @Test
    void parseIgnoresLeadingAndTrailingBlankLines() {
        var expected = List.of(
            new PassageParagraph(List.of(
                new VerseSegment(1, "A.")
            ))
        );
        var result = ESVTextParser.parse("\n\n[1] A.\n\n");
        assertEquals(expected, result);
    }
}
