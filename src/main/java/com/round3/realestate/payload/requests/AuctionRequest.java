package com.round3.realestate.payload.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuctionRequest {
    @NotNull(message = "Property ID is required.")
    private Long propertyId;

    @NotNull(message = "Start time is required.")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required.")
    private LocalDateTime endTime;

    @NotNull(message = "Minimum increment is required.")
    @DecimalMin(value = "0.01", message = "Minimum increment must be greater than zero.")
    private BigDecimal minIncrement;

    @NotNull(message = "Starting price is required.")
    @DecimalMin(value = "0.01", message = "Starting price must be greater than zero.")
    private BigDecimal startingPrice;
}
