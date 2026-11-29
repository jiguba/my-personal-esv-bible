package dev.jasonguba.esvbible.passage;

import java.util.List;

import dev.jasonguba.esvbible.models.PassageSection;

public record PassageResponse(String reference, List<PassageSection> sections) {}
