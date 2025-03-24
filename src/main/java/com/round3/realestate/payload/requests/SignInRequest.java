package com.round3.realestate.payload.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignInRequest {
    @NotBlank(message = "Username or email are required")
    private String usernameOrEmail;
    @NotBlank(message = "Password is required")
    private String password;
}
