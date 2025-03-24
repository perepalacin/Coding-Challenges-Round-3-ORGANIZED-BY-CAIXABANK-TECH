package com.round3.realestate.payload.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class MortgageRequest {
    @NotNull(message = "Property id is required")
    @Min(value = 1, message = "The first valid property id is 1")
    private Long propertyId;
    private int years;
}
