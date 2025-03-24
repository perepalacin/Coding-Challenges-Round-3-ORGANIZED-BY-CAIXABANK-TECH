package com.round3.realestate.controller;

import com.round3.realestate.payload.requests.EmploymentRequest;
import com.round3.realestate.payload.responses.EmploymentResponse;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.service.EmploymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/employment")
@RequiredArgsConstructor
public class EmploymentController {

    private final EmploymentService employmentService;

    @PostMapping
    public ResponseEntity<EmploymentResponse> createEmploymentData(@Valid @RequestBody EmploymentRequest employmentRequest) {
        EmploymentResponse responseBody = employmentService.createEmploymentResponse(employmentRequest);

        return ResponseEntity.status(OK).body(responseBody);
    }

    @PatchMapping
    public ResponseEntity<EmploymentResponse> updateEmploymentData(@Valid @RequestBody EmploymentRequest employmentRequest) {
        EmploymentResponse responseBody = employmentService.updateEmploymentResponse(employmentRequest);
        return ResponseEntity.status(OK).body(responseBody);
    }

}
