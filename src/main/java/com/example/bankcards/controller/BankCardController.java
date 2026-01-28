package com.example.bankcards.controller;

import com.example.bankcards.dto.BankCardDTO;
import com.example.bankcards.dto.CardResponseDTO;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.BankCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cards")
@Tag(name = "Bank Cards", description = "Bank cards management")
@SecurityRequirement(name = "bearerAuth")
public class BankCardController {

    @Autowired
    private BankCardService bankCardService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create new bank card")
    public ResponseEntity<?> createCard(@Valid @RequestBody BankCardDTO cardDTO) throws Exception {
        return ResponseEntity.ok(bankCardService.createCard(cardDTO));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get user's cards with pagination and filtering")
    public ResponseEntity<Page<CardResponseDTO>> getUserCards(
            @PageableDefault(size = 10) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CardStatus status) {
        return ResponseEntity.ok(bankCardService.getUserCards(pageable, search, status));
    }

    @GetMapping("/{cardId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get card by ID")
    public ResponseEntity<CardResponseDTO> getCardById(@PathVariable Long cardId) {
        return ResponseEntity.ok(bankCardService.getCardById(cardId));
    }

    @PatchMapping("/{cardId}/status")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Update card status (block/activate)")
    public ResponseEntity<?> updateCardStatus(@PathVariable Long cardId,
                                              @RequestParam CardStatus status) {
        return ResponseEntity.ok(bankCardService.updateCardStatus(cardId, status));
    }

    @GetMapping("/{cardId}/balance")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get card balance")
    public ResponseEntity<BigDecimal> getCardBalance(@PathVariable Long cardId) {
        return ResponseEntity.ok(bankCardService.getCardBalance(cardId));
    }

    @DeleteMapping("/{cardId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Delete card")
    public ResponseEntity<?> deleteCard(@PathVariable Long cardId) {
        bankCardService.deleteCard(cardId);
        return ResponseEntity.ok("Card deleted successfully");
    }

    // Admin endpoints
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all cards (admin only)")
    public ResponseEntity<Page<CardResponseDTO>> getAllCards(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) CardStatus status) {
        return ResponseEntity.ok(bankCardService.getAllCards(pageable, status));
    }

    @PutMapping("/admin/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update any card (admin only)")
    public ResponseEntity<?> adminUpdateCard(@PathVariable Long cardId,
                                             @Valid @RequestBody BankCardDTO cardDTO) throws Exception {
        return ResponseEntity.ok(bankCardService.adminUpdateCard(cardId, cardDTO));
    }
}