package com.round3.realestate.repository;

import com.round3.realestate.entity.EmploymentDetailDao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmploymentRepository extends JpaRepository<EmploymentDetailDao, Long> {
    EmploymentDetailDao findByUserId(Long userId);
}
