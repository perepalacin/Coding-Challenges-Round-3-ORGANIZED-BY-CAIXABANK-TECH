package com.round3.realestate.payload.responses;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DashboardResponse(
        List<MortgageDetail> mortgages,
        EmploymentDetail employmentData
) {

    public record MortgageDetail(
            Long id,
            Property property,
            UserDetailsResponse user,
            BigDecimal monthlyPayment,
            Integer numberOfMonths
    ){}

    public record Property(
            Long id,
            String name,
            String location,
            BigDecimal price,
            String size,
            String rooms,
            String availability
    ){}

    public record EmploymentDetail(
            Long id,
            UserDetailsResponse user,
            String contract,
            BigDecimal salary,
            BigDecimal netMonthly,
            String employmentStatus
    ){}
}