package com.thuwaiba.cashFlow.dto;

import com.thuwaiba.cashFlow.other.TransactionType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntryDto {
    private Long id = -26L;
    @NotBlank(message = "Name is required")
    private String name;
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private Double amount;
    @NotNull(message = "Transaction type is required")
    private TransactionType type;
}
