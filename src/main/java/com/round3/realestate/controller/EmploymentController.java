package com.round3.realestate.controller;

import com.round3.realestate.payload.requests.EmploymentRequest;
import com.round3.realestate.payload.responses.EmploymentResponse;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.service.EmploymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/employment")
@RequiredArgsConstructor
public class EmploymentController {

    private final EmploymentService employmentService;

    @PostMapping
    public ResponseEntity<EmploymentResponse> updateEmploymentData(@Valid @RequestBody EmploymentRequest employmentRequest) {
        EmploymentResponse responseBody = employmentService.updateEmploymentResponse(employmentRequest);
        return ResponseEntity.status(OK).body(responseBody);
    }

}
