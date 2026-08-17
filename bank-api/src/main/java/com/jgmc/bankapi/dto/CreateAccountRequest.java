package com.jgmc.bankapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateAccountRequest(

        @NotBlank(message = "Owner name is required")
        String ownerName,

        @DecimalMin(value = "0.0", message = "Initial balance cannot be negative")
        BigDecimal initialBalance

) {}
