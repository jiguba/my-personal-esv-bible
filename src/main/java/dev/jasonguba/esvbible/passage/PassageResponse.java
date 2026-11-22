package dev.jasonguba.esvbible.passage;

import java.util.List;

import dev.jasonguba.esvbible.models.PassageParagraph;

public record PassageResponse(String reference, List<PassageParagraph> paragraphs) {}
