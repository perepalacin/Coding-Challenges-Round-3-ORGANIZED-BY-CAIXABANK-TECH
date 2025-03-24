package com.round3.realestate.payload.responses;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.round3.realestate.entity.EmploymentDetailDao;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmploymentResponse(EmploymentDetailDao employmentData, String message, boolean success) {
}

