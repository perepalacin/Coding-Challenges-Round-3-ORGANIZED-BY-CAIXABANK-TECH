package com.round3.realestate.payload.responses;

public record AuctionCreatedResponse(
        String message,
        boolean success,
        Long auctionId
) {
}
