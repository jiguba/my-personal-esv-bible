package dev.jasonguba.esvbible.models;

import java.util.List;

public record PassageSection(String heading, List<PassageParagraph> paragraphs) {}
