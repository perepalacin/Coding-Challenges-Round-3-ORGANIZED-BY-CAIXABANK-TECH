package com.round3.realestate.service;

import com.round3.realestate.entity.EmploymentDetailDao;
import com.round3.realestate.entity.UserDao;
import com.round3.realestate.exception.EmploymentException;
import com.round3.realestate.payload.requests.EmploymentRequest;
import com.round3.realestate.payload.responses.EmploymentResponse;
import com.round3.realestate.repository.EmploymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class EmploymentService {

    private final EmploymentRepository employmentRepository;

    public EmploymentDetailDao getEmploymentDetails() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return employmentRepository.findByUserId(userId);
    }

    public void initializeUserEmployment(UserDao user) {
        EmploymentDetailDao employmentDetailDao = EmploymentDetailDao.builder()
                .user(user)
                .build();
        employmentRepository.save(employmentDetailDao);
    }

    public EmploymentResponse createEmploymentResponse(EmploymentRequest employmentRequest) {
        if (employmentRequest.getSalary() == null || employmentRequest.getContract() == null) {
            throw new EmploymentException("Missing employment details to complete this request.");
        }

        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        EmploymentDetailDao employmentDetailDao = employmentRepository.findByUserId(userId);

        employmentDetailDao.setSalary(employmentRequest.getSalary());
        employmentDetailDao.setNetMonthly(calculateNetMonthlySalary(employmentRequest.getSalary()));
        employmentDetailDao.setContract(employmentRequest.getContract());
        employmentDetailDao.setEmploymentStatus("employed");

        employmentRepository.save(employmentDetailDao);
        employmentDetailDao.getUser().setPassword(null);
        return new EmploymentResponse(employmentDetailDao, "Employment data updated successfully", null);
    }

    public EmploymentResponse updateEmploymentResponse(EmploymentRequest employmentRequest) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        EmploymentDetailDao employmentDetailDao = employmentRepository.findByUserId(userId);

        if (employmentDetailDao == null) {
            throw new EmploymentException("No employment details found for this user");
        }

        if (employmentRequest.getSalary() != null) {
            employmentDetailDao.setSalary(employmentRequest.getSalary());
            employmentDetailDao.setNetMonthly(calculateNetMonthlySalary(employmentRequest.getSalary()));
        }

        if (employmentRequest.getContract() != null) {
            employmentDetailDao.setContract(employmentRequest.getContract());
        }

        if (employmentRequest.getSalary() != null || employmentRequest.getContract() != null) {
            employmentDetailDao.setEmploymentStatus("employed");
            if (employmentDetailDao.getContract() == null) {
                employmentDetailDao.setContract("temporary");
            }
            if (employmentDetailDao.getSalary() == null) {
                employmentDetailDao.setSalary(new BigDecimal(0));
                employmentDetailDao.setNetMonthly(new BigDecimal(0));
            }
        } else {
            employmentDetailDao.setSalary(null);
            employmentDetailDao.setContract(null);
            employmentDetailDao.setEmploymentStatus(null);
            employmentDetailDao.setNetMonthly(null);
        }

        employmentRepository.save(employmentDetailDao);
        employmentDetailDao.getUser().setPassword(null);
        return new EmploymentResponse(employmentDetailDao, "Employment data updated successfully", true);
    }

    public static BigDecimal calculateNetMonthlySalary(BigDecimal salary) {
        BigDecimal taxRate = getIRPFBracket(salary);
        BigDecimal netSalary = salary.subtract(salary.multiply(taxRate));
        return netSalary.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }


    private static BigDecimal getIRPFBracket(BigDecimal salary) {
        if (salary.compareTo(BigDecimal.valueOf(12450)) <= 0) {
            return BigDecimal.valueOf(0.19);
        } else if (salary.compareTo(BigDecimal.valueOf(20199)) <= 0) {
            return BigDecimal.valueOf(0.24);
        } else if (salary.compareTo(BigDecimal.valueOf(35199)) <= 0) {
            return BigDecimal.valueOf(0.30);
        } else if (salary.compareTo(BigDecimal.valueOf(59999)) <= 0) {
            return BigDecimal.valueOf(0.37);
        } else if (salary.compareTo(BigDecimal.valueOf(299999)) <= 0) {
            return BigDecimal.valueOf(0.45);
        } else {
            return BigDecimal.valueOf(0.50);
        }
    }
}
