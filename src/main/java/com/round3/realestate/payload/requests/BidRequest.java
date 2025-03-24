package com.round3.realestate.payload.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BidRequest {
    @NotNull(message="Bid amount is required")
    @DecimalMin(value = "0.1", message = "The minimum bid amount is 0.1")
    private BigDecimal bidAmount;
}
