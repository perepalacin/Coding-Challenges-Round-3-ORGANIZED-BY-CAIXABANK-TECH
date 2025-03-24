package com.round3.realestate.repository;

import com.round3.realestate.entity.BidDao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BidRepository extends JpaRepository<BidDao, Long> {
    List<BidDao> findByAuctionId(Long auctionId);
}