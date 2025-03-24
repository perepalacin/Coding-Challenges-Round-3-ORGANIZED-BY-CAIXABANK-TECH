package com.round3.realestate.payload.responses;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ScrapeResponse (PropertyData data, boolean saved) {
    public record PropertyData(
            String fullTitle,
            String rooms,
            String size,
            BigDecimal price,
            String location,
            String type,
            String url
    ) {}
}
