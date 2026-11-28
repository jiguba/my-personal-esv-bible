package dev.jasonguba.esvbible.clients;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.jasonguba.esvbible.models.PassageLine;
import dev.jasonguba.esvbible.models.PassageParagraph;
import dev.jasonguba.esvbible.models.VerseSegment;

class ESVTextParser {
    private static final Pattern VERSE_MARKER = Pattern.compile("\\[(\\d+)\\]");
    static final int POETRY_INDENT_WIDTH = 4;

    static List<PassageParagraph> parse(String esvText) {

        if (esvText == null || esvText.isBlank()) {
            return List.of();
        }

        List<PassageParagraph> passageParagraphs = new ArrayList<>();
        List<PassageLine> currentLines = new ArrayList<>();

        for (String rawLine: esvText.split("\n")) {
            if (rawLine.isBlank()) {
                if (!currentLines.isEmpty()) {
                    passageParagraphs.add(
                        new PassageParagraph(List.copyOf(currentLines))
                    );
                    currentLines = new ArrayList<>();
                }
                continue;
            }

            int leadingSpaces = rawLine.length() - rawLine.stripLeading().length();
            int indentLevel = leadingSpaces / POETRY_INDENT_WIDTH;

            List<VerseSegment> segments = parseSegments(rawLine);

            if (!segments.isEmpty()) {
                currentLines.add(new PassageLine(indentLevel, segments));
            }
        }

        if (!currentLines.isEmpty()) {
            passageParagraphs.add(new PassageParagraph(List.copyOf(currentLines)));
        }

        return passageParagraphs;
    }

    private static List<VerseSegment> parseSegments(String line) {
        List<VerseSegment> verseSegments = new ArrayList<>();

        Matcher matcher = VERSE_MARKER.matcher(line);

        Integer verseNumber = null;
        int startText = 0;
        while (matcher.find()) {
            String text = line.substring(startText, matcher.start()).strip();

            if (!text.isBlank()) {
                verseSegments.add(new VerseSegment(verseNumber, text));
            }
            verseNumber = Integer.parseInt(matcher.group(1));
            startText = matcher.end();
        }
        String text = line.substring(startText).strip();

        if (!text.isBlank()) {
            verseSegments.add(new VerseSegment(verseNumber, text));
        }

        return verseSegments;
    }
}
