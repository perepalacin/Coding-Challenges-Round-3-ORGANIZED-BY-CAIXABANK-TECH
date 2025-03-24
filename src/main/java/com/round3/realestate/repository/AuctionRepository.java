package com.round3.realestate.repository;

import com.round3.realestate.entity.AuctionDao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuctionRepository extends JpaRepository<AuctionDao, Long> {
    AuctionDao findByPropertyId(Long propertyId);
    List<AuctionDao> findByStatusAndStartTimeBefore(String status, LocalDateTime time);
    List<AuctionDao> findByStatusAndEndTimeBefore(String status, LocalDateTime time);
}
