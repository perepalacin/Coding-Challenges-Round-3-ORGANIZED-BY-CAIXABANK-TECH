package com.round3.realestate.payload.responses;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MortgageErrorResponse(
        boolean success,
        String error
) {
}
