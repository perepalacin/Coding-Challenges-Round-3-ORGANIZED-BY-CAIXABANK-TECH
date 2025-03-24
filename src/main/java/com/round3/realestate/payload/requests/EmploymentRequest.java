package com.round3.realestate.payload.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmploymentRequest {
    @Pattern(regexp = "indefinite|temporary|null", message = "Contract must be 'indefinite', 'temporary', or null")
    private String contract;
    @Min(value = 0, message = "Salary can't be a negative value")
    private BigDecimal salary;
}
