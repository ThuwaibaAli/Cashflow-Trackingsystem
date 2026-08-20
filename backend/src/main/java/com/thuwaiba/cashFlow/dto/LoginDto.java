package com.thuwaiba.cashFlow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDto {
    @NotBlank(message = "identity is required")
    private String identity;
    @NotBlank(message = "Password is required")
    private String password;
}
