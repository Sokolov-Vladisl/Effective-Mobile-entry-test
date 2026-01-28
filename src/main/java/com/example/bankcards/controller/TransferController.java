package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequestDTO;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@Tag(name = "Transfers", description = "Money transfer operations")
@SecurityRequirement(name = "bearerAuth")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Transfer money between own cards")
    public ResponseEntity<?> transferBetweenCards(@Valid @RequestBody TransferRequestDTO transferRequest) {
        return ResponseEntity.ok(transferService.transferBetweenOwnCards(transferRequest));
    }
}