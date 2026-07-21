package com.carrental.auth.dto;

import com.carrental.common.constant.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "Email must not be empty")
    @Email(regexp = ValidationConstants.EMAIL_REGEX, message = "Email must be a valid email address")
    private String email;

    @NotBlank(message = "Password must not be empty")
    private String password;

    public LoginRequest() {}

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
