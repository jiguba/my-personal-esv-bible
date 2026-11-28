package dev.jasonguba.esvbible.models;

import java.util.List;

public record PassageLine(int indentLevel, List<VerseSegment> segments) {}
