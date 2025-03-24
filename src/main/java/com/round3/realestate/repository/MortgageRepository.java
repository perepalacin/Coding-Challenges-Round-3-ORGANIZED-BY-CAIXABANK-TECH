package com.round3.realestate.repository;

import com.round3.realestate.entity.MortgageDao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MortgageRepository extends JpaRepository<MortgageDao, Long> {
    List<MortgageDao> findAllByUserId(Long userId);
}

