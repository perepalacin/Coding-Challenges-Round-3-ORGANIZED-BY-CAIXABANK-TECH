package com.round3.realestate.payload.responses;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GenericResponse(
        boolean success,
        String message,
        String error
) {
}
