package com.round3.realestate.payload.responses;

import java.math.BigDecimal;

public record WinningBidResponse(
        BigDecimal winningBid,
        boolean success,
        Long winningUserId,
        String message
) {
}
