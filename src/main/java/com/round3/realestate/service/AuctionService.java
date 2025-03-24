package com.round3.realestate.service;

import com.round3.realestate.config.RabbitMQConfig;
import com.round3.realestate.entity.AuctionDao;
import com.round3.realestate.entity.BidDao;
import com.round3.realestate.entity.PropertyDao;
import com.round3.realestate.entity.UserDao;
import com.round3.realestate.exception.AuctionException;
import com.round3.realestate.payload.requests.AuctionRequest;
import com.round3.realestate.payload.responses.BidMessage;
import com.round3.realestate.repository.AuctionRepository;
import com.round3.realestate.repository.BidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private final PropertyService propertyService;
    private final AuctionRepository auctionRepository;
    private final RabbitTemplate rabbitTemplate;
    private final BidRepository bidRepository;

    public AuctionDao getAuctionById(Long auctionId) {
        return auctionRepository.findById(auctionId)
                .orElseThrow(() -> new AuctionException("Auction not found", HttpStatus.BAD_REQUEST));
    }

    @Transactional
    public BidDao closeAuction(Long auctionId) {
        AuctionDao auction = getAuctionById(auctionId);
        System.out.println(auction.getId() + auction.getStatus());
        if(!auction.getStatus().equals("open")) {
            throw new AuctionException("Auction is not open.", HttpStatus.BAD_REQUEST);
        }
        auction.setStatus("closed");

        List<BidDao> bids = bidRepository.findByAuctionId(auctionId);

        if (bids.isEmpty()) {
            System.out.println("NO BIDS AT ALL!");
            return null;
        }
        bids.forEach((BidDao bid) -> {
            System.out.println("AMOUNT: " + bid.getBidAmount() + " USER ID: " + bid.getUser().getUsername());
        });
        BidDao winningBid = bids.stream()
                .max(Comparator.comparing(BidDao::getBidAmount))
                .orElse(null);

        auction.getProperty().setAvailability("Unavailable");
        auctionRepository.save(auction);

        return winningBid;
    }

    public AuctionDao createAuction(AuctionRequest auctionRequest) {
        PropertyDao propertyDao = propertyService.getById(auctionRequest.getPropertyId());
        if (propertyDao == null) {
            throw new AuctionException("Property not found.", HttpStatus.BAD_REQUEST);
        }

        AuctionDao auctionDao = auctionRepository.findByPropertyId(propertyDao.getId());
        if (auctionDao != null) {
            throw new AuctionException("Property is not available.", HttpStatus.BAD_REQUEST);
        }

        AuctionDao newAuction = AuctionDao.builder()
                .currentHighestBid(auctionRequest.getStartingPrice())
                .startingPrice(auctionRequest.getStartingPrice())
                .property(propertyDao)
                .status(
                        LocalDateTime.now().isBefore(auctionRequest.getStartTime())
                                ? "scheduled"
                                : LocalDateTime.now().isAfter(auctionRequest.getEndTime()) ? "closed"
                                : "open"
                )
                .minIncrement(auctionRequest.getMinIncrement())
                .startTime(auctionRequest.getStartTime())
                .endTime(auctionRequest.getEndTime())
                .build();

        System.out.println(newAuction.getStartTime().toString() + newAuction.getEndTime().toString() + LocalDateTime.now().toString() + newAuction.getStatus());

        newAuction = auctionRepository.save(newAuction);

        return newAuction;
    }


    private boolean isAuctionOpen(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    private boolean isAuctionOpen(AuctionDao auctionDao) {
        return isAuctionOpen(auctionDao.getStartTime(), auctionDao.getEndTime());
    }

    public void placeBid(Long auctionId, BigDecimal amount) {
        AuctionDao auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new AuctionException("Auction not found", HttpStatus.BAD_REQUEST));

        if(!isAuctionOpen(auction)) {
            throw new AuctionException("Auction is closed.", HttpStatus.BAD_REQUEST);
        }

        if (amount.compareTo(auction.getMinIncrement()) <= 0) {
            throw new AuctionException("Bid amount must not exceed the established minimum increase.", HttpStatus.BAD_REQUEST);
        }

        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LocalDateTime now = LocalDateTime.now();
        BidMessage bidMessage = BidMessage.builder()
                .auctionId(auctionId)
                .userId(userId)
                .bidAmount(amount)
                .timestamp(now)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BID_EXCHANGE,
                RabbitMQConfig.BID_ROUTING_KEY,
                bidMessage
        );
    }

    @org.springframework.amqp.rabbit.annotation.RabbitListener(queues = RabbitMQConfig.BID_QUEUE)
    public void processBid(BidMessage bidMessage) {
        Long auctionId = ((Number) bidMessage.getAuctionId()).longValue();
        Long userId = ((Number) bidMessage.getUserId()).longValue();
        BigDecimal amount = new BigDecimal(bidMessage.getBidAmount().toString());
        LocalDateTime bidTime = LocalDateTime.parse(bidMessage.getTimestamp().toString());

        AuctionDao auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new AuctionException("Auction not found", HttpStatus.NOT_FOUND));

        if (amount.compareTo(auction.getCurrentHighestBid()) > 0 &&
                amount.subtract(auction.getCurrentHighestBid())
                        .compareTo(auction.getMinIncrement()) >= 0) {
            auction.setCurrentHighestBid(amount);
            auctionRepository.save(auction);
        }

        BidDao bidRecord = BidDao.builder()
                .auction(auction)
                .user(UserDao.builder().id(userId).build())
                .bidAmount(amount)
                .timestamp(bidTime)
                .build();

        bidRepository.save(bidRecord);
    }
}
