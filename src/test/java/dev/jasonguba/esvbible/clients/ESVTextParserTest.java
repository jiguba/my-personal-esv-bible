package dev.jasonguba.esvbible.clients;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import dev.jasonguba.esvbible.models.PassageLine;
import dev.jasonguba.esvbible.models.PassageParagraph;
import dev.jasonguba.esvbible.models.PassageSection;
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
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(1, "In the beginning."),
                        new VerseSegment(2, "And the earth.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse("[1] In the beginning. [2] And the earth.");
        assertEquals(expected, result);
    }

    @Test
    void parseSplitsParagraphsOnBlankLines() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(1, "A.")
                    ))
                )),
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(2, "B.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse("[1] A.\n\n[2] B.");
        assertEquals(expected, result);
    }

    @Test
    void parseTreatsUnmarkedLineAsTextNotHeading() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(null, "The Creation")
                    ))
                )),
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(1, "In the beginning.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse("The Creation\n\n[1] In the beginning.");
        assertEquals(expected, result);
    }

    @Test
    void parseKeepsTextBeforeFirstMarkerAsSegmentWithoutVerseNumber() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(null, "continued text."),
                        new VerseSegment(5, "Next verse.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse("continued text. [5] Next verse.");
        assertEquals(expected, result);
    }

    @Test
    void parseReadsMultiDigitVerseNumbers() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(10, "Ten."),
                        new VerseSegment(11, "Eleven.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse("[10] Ten. [11] Eleven.");
        assertEquals(expected, result);
    }

    @Test
    void parseIgnoresLeadingAndTrailingBlankLines() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(1, "A.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse("\n\n[1] A.\n\n");
        assertEquals(expected, result);
    }

    @Test
    void parseEndsParagraphOnWhitespaceOnlyLine() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(1, List.of(
                        new VerseSegment(3, "He restores my soul.")
                    ))
                )),
                new PassageParagraph(List.of(
                    new PassageLine(1, List.of(
                        new VerseSegment(4, "Even though I walk through the valley of the shadow of death,")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "    [3]     He restores my soul.\n    \n    \n    [4] Even though I walk through the valley of the shadow of death,");
        assertEquals(expected, result);
    }

    @Test
    void parseSplitsPoetryParagraphIntoLines() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(1, List.of(
                        new VerseSegment(1, "The LORD is my shepherd; I shall not want.")
                    )),
                    new PassageLine(1, List.of(
                        new VerseSegment(2, "He makes me lie down in green pastures.")
                    )),
                    new PassageLine(1, List.of(
                        new VerseSegment(null, "He leads me beside still waters.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "    [1] The LORD is my shepherd; I shall not want.\n    [2]     He makes me lie down in green pastures.\n    He leads me beside still waters.");
        assertEquals(expected, result);
    }

    @Test
    void parseConvertsLeadingSpacesToIndentLevel() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(1, List.of(
                        new VerseSegment(5, "You prepare a table before me")
                    )),
                    new PassageLine(2, List.of(
                        new VerseSegment(null, "in the presence of my enemies;")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "    [5] You prepare a table before me\n        in the presence of my enemies;");
        assertEquals(expected, result);
    }

    @Test
    void parseStartsNewVerseOnItsOwnLine() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(2, List.of(
                        new VerseSegment(null, "my cup overflows.")
                    )),
                    new PassageLine(1, List.of(
                        new VerseSegment(6, "Surely goodness and mercy shall follow me")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "        my cup overflows.\n    [6] Surely goodness and mercy shall follow me");
        assertEquals(expected, result);
    }

    @Test
    void parseGivesContinuationLineNullVerseNumber() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(1, List.of(
                        new VerseSegment(6, "Surely goodness and mercy shall follow me")
                    )),
                    new PassageLine(2, List.of(
                        new VerseSegment(null, "all the days of my life,")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "    [6] Surely goodness and mercy shall follow me\n        all the days of my life,");
        assertEquals(expected, result);
    }

    @Test
    void parseTurnsMarkedLineIntoSectionHeading() {
        var expected = List.of(
            new PassageSection("The Seventh Day, God Rests", List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(1, "Thus the heavens and the earth were finished.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "___\nThe Seventh Day, God Rests\n\n[1] Thus the heavens and the earth were finished.");
        assertEquals(expected, result);
    }

    @Test
    void parseStartsNewSectionAtMidChapterHeading() {
        var expected = List.of(
            new PassageSection("A", List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(3, "So God blessed the seventh day.")
                    ))
                ))
            )),
            new PassageSection("B", List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(4, "These are the generations")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "___\nA\n\n[3] So God blessed the seventh day.\n\n___\nB\n\n[4] These are the generations");
        assertEquals(expected, result);
    }

    @Test
    void parsePutsTextBeforeFirstHeadingInUntitledSection() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(1, "Before any heading.")
                    ))
                ))
            )),
            new PassageSection("B", List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(2, "After the heading.")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse("[1] Before any heading.\n\n___\nB\n\n[2] After the heading.");
        assertEquals(expected, result);
    }

    @Test
    void parseKeepsUnmarkedVerselessParagraphAsText() {
        var expected = List.of(
            new PassageSection(null, List.of(
                new PassageParagraph(List.of(
                    new PassageLine(0, List.of(
                        new VerseSegment(23, "Then the man said,")
                    ))
                )),
                new PassageParagraph(List.of(
                    new PassageLine(1, List.of(
                        new VerseSegment(null, "“This at last is bone of my bones")
                    )),
                    new PassageLine(2, List.of(
                        new VerseSegment(null, "and flesh of my flesh;")
                    ))
                ))
            ))
        );
        var result = ESVTextParser.parse(
            "[23] Then the man said,\n\n    “This at last is bone of my bones\n        and flesh of my flesh;");
        assertEquals(expected, result);
    }
}
