package com.round3.realestate.controller;

import com.round3.realestate.entity.AuctionDao;
import com.round3.realestate.entity.BidDao;
import com.round3.realestate.payload.requests.AuctionRequest;
import com.round3.realestate.payload.requests.BidRequest;
import com.round3.realestate.payload.responses.AuctionCreatedResponse;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.payload.responses.WinningBidResponse;
import com.round3.realestate.service.AuctionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auction")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    @GetMapping("/{auctionId}")
    public ResponseEntity<AuctionDao> getAuctionDetails(@PathVariable Long auctionId) {
        AuctionDao auction = auctionService.getAuctionById(auctionId);
        return ResponseEntity.ok(auction);
    }


    @PostMapping("/create")
    public ResponseEntity<AuctionCreatedResponse> createAuction(@Valid @RequestBody AuctionRequest auctionRequest) {
        AuctionDao newAuction = auctionService.createAuction(auctionRequest);
        return ResponseEntity.status(HttpStatus.OK).body(new AuctionCreatedResponse("Auction created successfully.", true, newAuction.getId()));
    }

    @PostMapping("/{auctionId}/bid")
    public ResponseEntity<GenericResponse> placeBid(@PathVariable Long auctionId, @Valid @RequestBody BidRequest bidRequest) {
        auctionService.placeBid(auctionId, bidRequest.getBidAmount());
        return ResponseEntity.status(HttpStatus.OK).body(new GenericResponse(true, "Bid submitted successfully", null));
    }

    @PatchMapping("/{auctionId}/close")
    public ResponseEntity<WinningBidResponse> closeAuction(@PathVariable Long auctionId) {
        BidDao winningBid = auctionService.closeAuction(auctionId);
        if (winningBid == null) {return ResponseEntity.ok(new WinningBidResponse( null, true, null, "Auction closed successfully."));
        }
        return ResponseEntity.ok(new WinningBidResponse( winningBid.getBidAmount(), true, winningBid.getUser().getId(), "Auction closed successfully."));
    }

}

