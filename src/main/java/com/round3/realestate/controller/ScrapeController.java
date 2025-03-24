package com.round3.realestate.controller;

import com.round3.realestate.payload.requests.ScrapeRequest;
import com.round3.realestate.payload.responses.ScrapeResponse;
import com.round3.realestate.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ScrapeController {

    private final PropertyService scrapeService;

    @PostMapping("/scrape")
    public ResponseEntity<ScrapeResponse> scrapeProperty (@Valid @RequestBody ScrapeRequest scrapeRequest) {
        ScrapeResponse response = scrapeService.scrapeUrl(scrapeRequest);
        return ResponseEntity.status(OK).body(response);
    }

}
