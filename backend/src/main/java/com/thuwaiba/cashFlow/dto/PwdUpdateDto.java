package com.thuwaiba.cashFlow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PwdUpdateDto {
    @NotBlank(message = "New password is required")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!*])(?=\\S+$).{8,}$",
            message = "New Password must be at least 8 characters long, contain one digit, one uppercase, one lowercase, and one special character (@#$%^&+=!*)"
    )
    private String newPassword;
    @NotBlank(message = "Old password is required")
    private String oldPassword;
    @NotNull(message = "User ID is required")
    private Long userId;
}
