package com.round3.realestate.controller;

import com.round3.realestate.entity.UserDao;
import com.round3.realestate.payload.requests.SignInRequest;
import com.round3.realestate.payload.responses.DashboardResponse;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.payload.requests.SignupRequest;
import com.round3.realestate.payload.responses.JwtResponse;
import com.round3.realestate.payload.responses.UserDetailsResponse;
import com.round3.realestate.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.*;


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/auth/register")
    public ResponseEntity<GenericResponse> register (@Valid @RequestBody SignupRequest signupRequest) {
        GenericResponse response = authService.register(signupRequest);
        return ResponseEntity.status(response.success() ? OK : BAD_REQUEST).body(response);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<JwtResponse> login (@Valid @RequestBody SignInRequest signInRequest) {
        String bearerToken = authService.login(signInRequest);
        return ResponseEntity.status(OK).body(new JwtResponse(bearerToken, "bearer"));
    }

    @GetMapping("/user/me")
    public ResponseEntity<?> getUserInfo () {
        UserDao userDao = authService.getUserDetails();
        if (userDao != null) {
            userDao.setPassword(null);
            return ResponseEntity.status(OK).body(new UserDetailsResponse(userDao.getId(), userDao.getUsername(), userDao.getEmail()));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new GenericResponse(false,  "Unauthorised: Full authentication is required to access this resource", null));
    }

    @GetMapping("/user/dashboard")
    public ResponseEntity<DashboardResponse> getUserDashboard() {
        DashboardResponse dashboardResponse = authService.getUserDashboard();
        return ResponseEntity.status(OK).body(dashboardResponse);
    }

}
