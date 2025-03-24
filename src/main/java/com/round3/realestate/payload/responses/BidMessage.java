package com.round3.realestate.payload.responses;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BidMessage {
    private Long auctionId;
    private Long userId;
    private BigDecimal bidAmount;
    private LocalDateTime timestamp;
}

