package dev.jasonguba.esvbible.clients;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.jasonguba.esvbible.models.PassageParagraph;
import dev.jasonguba.esvbible.models.VerseSegment;

class ESVTextParser {
    private static final Pattern VERSE_MARKER = Pattern.compile("\\[(\\d+)\\]");

    static List<PassageParagraph> parse(String esvText) {

        if (esvText == null || esvText.isBlank()) {
            return List.of();
        }

        String[] paragraphs = esvText.split("\n\n");

        List<PassageParagraph> passageParagraphs = new ArrayList<>();
        for (String paragraph: paragraphs) {
            String strippedParagraph = paragraph.strip();

            if (strippedParagraph.isBlank()) {
                continue;
            }

            List<VerseSegment> verseSegments = new ArrayList<>();

            Matcher matcher = VERSE_MARKER.matcher(strippedParagraph);

            Integer verseNumber = null;
            int startText = 0;
            while (matcher.find()) {
                String text = strippedParagraph.substring(startText, matcher.start()).strip();

                if (!text.isBlank()) {
                    verseSegments.add(new VerseSegment(verseNumber, text));
                }
                verseNumber = Integer.parseInt(matcher.group(1));
                startText = matcher.end();
            }
            String text = strippedParagraph.substring(startText).strip();

            if (!text.isBlank()) {
                verseSegments.add(new VerseSegment(verseNumber, text));
            }

            passageParagraphs.add(new PassageParagraph(verseSegments));
        }
        return passageParagraphs;
    }
}
