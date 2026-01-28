package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BankCardDTO {
    private Long id;

    @NotBlank(message = "Card number is required")
    @Pattern(regexp = "\\d{16}", message = "Card number must be 16 digits")
    private String cardNumber;

    @NotBlank(message = "Owner name is required")
    private String ownerName;

    @Future(message = "Expiration date must be in the future")
    @JsonFormat(pattern = "MM/yy")
    private LocalDate expirationDate;

    private CardStatus status;

    @DecimalMin(value = "0.0", message = "Balance must be positive")
    private BigDecimal balance;

    @NotBlank(message = "CVV is required")
    @Pattern(regexp = "\\d{3}", message = "CVV must be 3 digits")
    private String cvv;

    private String maskedCardNumber;
}