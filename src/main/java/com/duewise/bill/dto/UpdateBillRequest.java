package com.duewise.bill.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateBillRequest(
        @NotBlank
        @Size(max = 120)
        String title,
        @NotNull
        @Positive
        @DecimalMax("9999999999.99")
        BigDecimal amount,
        @NotNull
        @PastOrPresent
        LocalDate dueDate,
        @NotBlank
        @Size(max = 40)
        String category,
        boolean paid
) {
}
