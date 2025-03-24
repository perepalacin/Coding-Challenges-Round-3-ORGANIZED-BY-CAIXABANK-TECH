package com.round3.realestate.service;

import com.round3.realestate.entity.AuctionDao;
import com.round3.realestate.repository.AuctionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuctionStatusScheduler {

    private final AuctionRepository auctionRepository;

    @Scheduled(fixedRate = 60000)
    public void updateAuctionStatuses() {
        LocalDateTime now = LocalDateTime.now();

        List<AuctionDao> scheduledAuctions = auctionRepository
                .findByStatusAndStartTimeBefore("scheduled", now);
        for (AuctionDao auction : scheduledAuctions) {
            auction.setStatus("open");
            auctionRepository.save(auction);
        }

        List<AuctionDao> openAuctions = auctionRepository
                .findByStatusAndEndTimeBefore("open", now);
        for (AuctionDao auction : openAuctions) {
            auction.setStatus("closed");
            auction.getProperty().setAvailability("Unavailable");
            auctionRepository.save(auction);
        }
    }
}