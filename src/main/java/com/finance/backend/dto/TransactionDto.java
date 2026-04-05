package com.finance.backend.dto;

import com.finance.backend.enums.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionDto {

    @Data
    public static class CreateRequest {
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        @Digits(integer = 15, fraction = 2, message = "Invalid amount format")
        private BigDecimal amount;

        @NotNull(message = "Type is required (INCOME or EXPENSE)")
        private TransactionType type;

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category too long")
        private String category;

        @NotNull(message = "Date is required")
        @PastOrPresent(message = "Date cannot be in the future")
        private LocalDate date;

        @Size(max = 500, message = "Notes too long")
        private String notes;
    }

    @Data
    public static class UpdateRequest {
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        @Digits(integer = 15, fraction = 2, message = "Invalid amount format")
        private BigDecimal amount;

        private TransactionType type;

        @Size(max = 100, message = "Category too long")
        private String category;

        @PastOrPresent(message = "Date cannot be in the future")
        private LocalDate date;

        @Size(max = 500, message = "Notes too long")
        private String notes;
    }

    @Data
    public static class Response {
        private Long id;
        private BigDecimal amount;
        private TransactionType type;
        private String category;
        private LocalDate date;
        private String notes;
        private String createdBy;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
