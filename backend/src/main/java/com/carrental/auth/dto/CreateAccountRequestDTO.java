package com.carrental.auth.dto;

import com.carrental.common.constant.ValidationConstants;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

public class CreateAccountRequestDTO {

    @NotBlank(message = "Email must not be blank")
    @Email(regexp = ValidationConstants.EMAIL_REGEX, message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password must not be blank")
    @Pattern(
        regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{8,}$",
        message = "Password must be at least 8 characters and contain both letters and numbers"
    )
    private String password;

    @NotBlank(message = "Full name must not be blank")
    private String fullName;

    @NotBlank(message = "Phone number must not be blank")
    @Pattern(
        regexp = "^0\\d{9,10}$",
        message = "Phone number must start with 0, contain only digits, and be 10 or 11 characters long"
    )
    private String phone;

    @NotNull(message = "Role must not be null")
    @Min(value = 2, message = "Role must be 2 (STAFF) or 3 (SALE)")
    @Max(value = 3, message = "Role must be 2 (STAFF) or 3 (SALE)")
    private Integer role;

    private List<UUID> branchIds;

    public CreateAccountRequestDTO() {}

    public CreateAccountRequestDTO(String email, String password, String fullName, String phone, Integer role, List<UUID> branchIds) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.branchIds = branchIds;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }

    public List<UUID> getBranchIds() { return branchIds; }
    public void setBranchIds(List<UUID> branchIds) { this.branchIds = branchIds; }
}
