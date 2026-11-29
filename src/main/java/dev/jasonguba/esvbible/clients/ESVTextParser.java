package dev.jasonguba.esvbible.clients;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.jasonguba.esvbible.models.PassageLine;
import dev.jasonguba.esvbible.models.PassageParagraph;
import dev.jasonguba.esvbible.models.PassageSection;
import dev.jasonguba.esvbible.models.VerseSegment;

class ESVTextParser {
    private static final Pattern VERSE_MARKER = Pattern.compile("\\[(\\d+)\\]");
    private static final Pattern HEADING_MARKER = Pattern.compile("_+");
    static final int POETRY_INDENT_WIDTH = 4;

    static List<PassageSection> parse(String esvText) {

        if (esvText == null || esvText.isBlank()) {
            return List.of();
        }

        List<PassageSection> sections = new ArrayList<>();
        String currentHeading = null;

        List<PassageParagraph> currentParagraphs = new ArrayList<>();
        List<PassageLine> currentLines = new ArrayList<>();

        boolean expectingHeading = false;

        for (String rawLine : esvText.split("\n")) {
            if (expectingHeading && !rawLine.isBlank()) {
                currentHeading = rawLine.strip();
                expectingHeading = false;
                continue;
            }

            if (rawLine.isBlank()) {
                flushLines(currentLines, currentParagraphs);
                continue;
            }

            if (HEADING_MARKER.matcher(rawLine.strip()).matches()) {
                flushLines(currentLines, currentParagraphs);
                flushSection(currentHeading, currentParagraphs, sections);
                currentHeading = null;
                expectingHeading = true;
                continue;
            }

            int leadingSpaces = rawLine.length() - rawLine.stripLeading().length();
            int indentLevel = leadingSpaces / POETRY_INDENT_WIDTH;

            List<VerseSegment> segments = parseSegments(rawLine);

            if (!segments.isEmpty()) {
                currentLines.add(new PassageLine(indentLevel, segments));
            }
        }

        flushLines(currentLines, currentParagraphs);
        flushSection(currentHeading, currentParagraphs, sections);

        return sections;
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

    private static void flushLines(List<PassageLine> currentLines, List<PassageParagraph> currentParagraphs) {
        if (!currentLines.isEmpty()) {
            currentParagraphs.add(new PassageParagraph(List.copyOf(currentLines)));
            currentLines.clear();
        }
    }

    private static void flushSection(String currentHeading, List<PassageParagraph> currentParagraphs,
            List<PassageSection> sections) {
        if (!currentParagraphs.isEmpty() || currentHeading != null) {
            sections.add(new PassageSection(currentHeading, List.copyOf(currentParagraphs)));
        }
        currentParagraphs.clear();
    }
}
