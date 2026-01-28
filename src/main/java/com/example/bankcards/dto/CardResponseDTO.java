package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CardResponseDTO {
    private Long id;
    private String maskedCardNumber;
    private String ownerName;

    @JsonFormat(pattern = "MM/yy")
    private LocalDate expirationDate;
    private CardStatus status;
    private BigDecimal balance;
}