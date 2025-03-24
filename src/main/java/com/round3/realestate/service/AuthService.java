package com.round3.realestate.service;

import com.round3.realestate.entity.EmploymentDetailDao;
import com.round3.realestate.entity.MortgageDao;
import com.round3.realestate.entity.UserDao;
import com.round3.realestate.exception.UnauthorizedRequestException;
import com.round3.realestate.payload.requests.SignInRequest;
import com.round3.realestate.payload.responses.DashboardResponse;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.payload.requests.SignupRequest;
import com.round3.realestate.payload.responses.MortgageSuccessResponse;
import com.round3.realestate.payload.responses.UserDetailsResponse;
import com.round3.realestate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.OK;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;
    private final AuthenticationManager authManager;
    private final EmploymentService employmentService;
    private final MortgageService mortgageService;

    public GenericResponse register (SignupRequest signupRequest) {

        UserDetails userDetails = userDetailsService.loadUserByUsername(signupRequest.getUsername().toLowerCase());
        if (userDetails != null) {
            return new GenericResponse(false,"The username already exists", null);
        }

        if (this.isEmailTaken(signupRequest.getEmail())) {
            return new GenericResponse(false,"Email already exists", null);
        }

        UserDao user =  userRepository.save(UserDao.builder().username(signupRequest.getUsername()).password(encoder.encode(signupRequest.getPassword())).email(signupRequest.getEmail()).build());
        employmentService.initializeUserEmployment(user);
        return new GenericResponse(true,"User successfully registered", null);
    }

    private boolean isEmailTaken(String email) {
        UserDao user = userRepository.findByEmail(email.toLowerCase());
        return user != null;
    }

    public String login(SignInRequest signInRequest) {
        UserDao userDao;
        boolean isEmail = this.isEmail(signInRequest.getUsernameOrEmail());
        if (isEmail) {
            userDao = userRepository.findByEmail(signInRequest.getUsernameOrEmail().toLowerCase());
        } else {
            userDao = userRepository.findByUsername(signInRequest.getUsernameOrEmail().toLowerCase());
        }

        if (userDao == null) {
            throw new BadCredentialsException(isEmail ? "Invalid email or password" : "Invalid username or password");
        }

        try {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                    userDao.getUsername(),
                    signInRequest.getPassword()
            );
            Authentication authentication = authManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            return jwtService.generateToken(userDao.getId());
        } catch (BadCredentialsException e) {
                throw new BadCredentialsException(isEmail ? "Invalid email or password" : "Invalid username or password");
        } catch (Exception e) {
            throw new RuntimeException("Something went wrong, please try again later");
        }

    }

    private boolean isEmail(String usernameOrEmail) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(usernameOrEmail).matches();
    }

    public UserDao getUserDetails() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<UserDao> user = userRepository.findById(userId);
        return user.orElse(null);
    }

    public DashboardResponse getUserDashboard() {
        UserDao userDetails = this.getUserDetails();
        if (userDetails == null) {
            throw new UnauthorizedRequestException("");
        }
        userDetails.setPassword(null);

        List<DashboardResponse.MortgageDetail> mortgageList = mortgageService.getAllFromUser().stream()
                .map(mortgage -> new DashboardResponse.MortgageDetail(
                        mortgage.getId(),
                        new DashboardResponse.Property(
                                mortgage.getProperty().getId(),
                                mortgage.getProperty().getName(),
                                mortgage.getProperty().getLocation(),
                                mortgage.getProperty().getPrice(),
                                mortgage.getProperty().getSize(),
                                mortgage.getProperty().getRooms(),
                                mortgage.getProperty().getAvailability()
                        ),
                        new UserDetailsResponse(
                                mortgage.getUser().getId(),
                                mortgage.getUser().getUsername(),
                                mortgage.getUser().getEmail()
                        ),
                        mortgage.getMonthlyPayment(),
                        mortgage.getNumberOfMonths()
                )).collect(Collectors.toList());

        DashboardResponse.EmploymentDetail employmentDetail = getEmploymentDetail();

        return new DashboardResponse(mortgageList, employmentDetail);
    }

    private DashboardResponse.EmploymentDetail getEmploymentDetail() {
        EmploymentDetailDao employmentDetailDao = employmentService.getEmploymentDetails();

        return new DashboardResponse.EmploymentDetail(
                employmentDetailDao.getId(),
                new UserDetailsResponse(
                        employmentDetailDao.getUser().getId(),
                        employmentDetailDao.getUser().getUsername(),
                        employmentDetailDao.getUser().getEmail()
                ),
                employmentDetailDao.getContract(),
                employmentDetailDao.getSalary(),
                employmentDetailDao.getNetMonthly(),
                employmentDetailDao.getEmploymentStatus()
            );
    }

}
