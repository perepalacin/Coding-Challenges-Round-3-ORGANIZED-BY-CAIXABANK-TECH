package com.round3.realestate.service;

import com.round3.realestate.entity.EmploymentDetailDao;
import com.round3.realestate.entity.MortgageDao;
import com.round3.realestate.entity.PropertyDao;
import com.round3.realestate.entity.UserDao;
import com.round3.realestate.exception.MortgageException;
import com.round3.realestate.payload.requests.MortgageRequest;
import com.round3.realestate.payload.responses.MortgageSuccessResponse;
import com.round3.realestate.repository.MortgageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MortgageService {

    private final EmploymentService employmentService;
    private final PropertyService propertyService;
    private final MortgageRepository mortgageRepository;

    public MortgageSuccessResponse requestMortgage (MortgageRequest mortgageRequest) {
        if (mortgageRequest.getYears() < 15) {
            throw new MortgageException("Minimum mortgage term is 15 years.", HttpStatus.BAD_REQUEST);
        }

        EmploymentDetailDao employmentDetailDao = employmentService.getEmploymentDetails();
        if (employmentDetailDao.getEmploymentStatus() == null || employmentDetailDao.getContract() == null || employmentDetailDao.getSalary() == null) {
            throw new MortgageException("Missing financial information. Please update your employment data.", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        PropertyDao property = propertyService.getById(mortgageRequest.getPropertyId());
        if (property == null || !"Available".equals(property.getAvailability())) {
            throw new MortgageException("Property is unavailable for mortgage.", HttpStatus.BAD_REQUEST);
        }

        BigDecimal totalPropertyPrice = property.getPrice().multiply(new BigDecimal("1.15"));
        BigDecimal allowedPercentage = "temporary".equals(employmentDetailDao.getContract()) ? new BigDecimal("0.15") : new BigDecimal("0.3");
        String allowedPercentageString = "temporary".equals(employmentDetailDao.getContract()) ? "15.0%" : "30.0%";
        BigDecimal monthlyInterestRate = new BigDecimal("0.00166666666");
        BigDecimal monthlyPayment = calculateMonthlyPayment(totalPropertyPrice, monthlyInterestRate, mortgageRequest.getYears());

        if (!approveMortgage(monthlyPayment, allowedPercentage, employmentDetailDao.getNetMonthly())) {
            return new MortgageSuccessResponse(null, false, employmentDetailDao.getNetMonthly(), monthlyPayment, allowedPercentageString, "Mortgage rejected. The monthly payment exceeds the allowed percentage of your net income", null);
        }

        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        MortgageDao mortgageDao = MortgageDao.builder()
                .user(UserDao.builder().id(userId).build())
                .property(property)
                .numberOfMonths(mortgageRequest.getYears() * 12)
                .monthlyPayment(monthlyPayment)
                .build();

        MortgageDao newMortgage = mortgageRepository.save(mortgageDao);
        return new MortgageSuccessResponse(newMortgage.getId(), true, employmentDetailDao.getNetMonthly(), monthlyPayment, allowedPercentageString, "Mortgage approved.", mortgageRequest.getYears()*12);
    }

    public List<MortgageDao> getAllFromUser() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return mortgageRepository.findAllByUserId(userId);
    }

    private static BigDecimal calculateMonthlyPayment(BigDecimal totalPrice, BigDecimal monthlyInterestRate, int years) {
        int numberOfPayments = years * 12;
        BigDecimal base = BigDecimal.ONE.add(monthlyInterestRate);
        BigDecimal powerResult = base.pow(numberOfPayments);
        return totalPrice.multiply(monthlyInterestRate).multiply(powerResult)
                .divide(powerResult.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
    }

    private static boolean approveMortgage (BigDecimal monthlyPayment, BigDecimal allowedPercentage, BigDecimal monthlySalary) {
        return monthlyPayment.compareTo(allowedPercentage.multiply(monthlySalary)) <= 0;
    }


}
