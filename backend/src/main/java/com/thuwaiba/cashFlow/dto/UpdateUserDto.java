package com.thuwaiba.cashFlow.dto;

import com.thuwaiba.cashFlow.other.Gender;
import com.thuwaiba.cashFlow.other.ValidTanzaniaPhone;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserDto {
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    private String username;
    @NotBlank(message = "email is required")
    @Email(message = "Invalid email")
    private String email;
    @NotBlank(message = "Phone number is required")
    @ValidTanzaniaPhone
    private String phone;
    @NotBlank(message = "Full name is required")
    @Size(min = 5, max = 50, message = "Full name must be between 5 and 50 characters")
    private String fullName;
    @NotBlank(message = "address is required")
    private String address;
    @NotNull(message = "gender is required")
    private Gender gender;
}
