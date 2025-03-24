package com.round3.realestate.controller;

import com.round3.realestate.payload.requests.MortgageRequest;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.payload.responses.MortgageSuccessResponse;
import com.round3.realestate.service.MortgageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/mortgage")
@RequiredArgsConstructor
public class MortgageController {

    private final MortgageService mortgageService;

    @PostMapping
    public ResponseEntity<MortgageSuccessResponse> calculateMortgage (@Valid @RequestBody MortgageRequest mortgageRequest) {
        MortgageSuccessResponse mortgageSuccessResponse = mortgageService.requestMortgage(mortgageRequest);
        return ResponseEntity.status(OK).body(mortgageSuccessResponse);
    }

}
