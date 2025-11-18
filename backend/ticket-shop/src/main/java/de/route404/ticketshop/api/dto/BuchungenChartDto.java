package de.route404.ticketshop.api.dto;

import java.util.List;

public record BuchungenChartDto(
    List<String> labels,
    List<Integer> data
) {}
