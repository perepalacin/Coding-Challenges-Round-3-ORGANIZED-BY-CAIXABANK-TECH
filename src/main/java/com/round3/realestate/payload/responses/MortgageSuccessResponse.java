package com.round3.realestate.payload.responses;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MortgageSuccessResponse(
        Long mortgageId,
        boolean approved,
        BigDecimal netMonthly,
        BigDecimal monthlyPayment,
        String allowedPercentage,
        String message,
        Integer numberOfMonths
) {
}
