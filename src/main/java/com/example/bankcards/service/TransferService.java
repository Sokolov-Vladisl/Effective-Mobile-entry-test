package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequestDTO;
import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.CardTransaction;
import com.example.bankcards.entity.TransactionStatus;
import com.example.bankcards.repository.BankCardRepository;
import com.example.bankcards.repository.CardTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransferService {

    @Autowired
    private BankCardRepository bankCardRepository;

    @Autowired
    private CardTransactionRepository transactionRepository;

    @Transactional
    public CardTransaction transferBetweenOwnCards(TransferRequestDTO transferRequest) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        BankCard fromCard = bankCardRepository.findById(transferRequest.getFromCardId())
                .orElseThrow(() -> new RuntimeException("From card not found"));

        BankCard toCard = bankCardRepository.findById(transferRequest.getToCardId())
                .orElseThrow(() -> new RuntimeException("To card not found"));

        // Check if both cards belong to the current user
        if (!fromCard.getUser().getUsername().equals(username) ||
                !toCard.getUser().getUsername().equals(username)) {
            throw new RuntimeException("You can only transfer between your own cards");
        }

        // Validate cards
        validateCardForTransfer(fromCard);
        validateCardForTransfer(toCard);

        // Check balance
        if (fromCard.getBalance().compareTo(transferRequest.getAmount()) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        // Perform transfer
        fromCard.setBalance(fromCard.getBalance().subtract(transferRequest.getAmount()));
        toCard.setBalance(toCard.getBalance().add(transferRequest.getAmount()));

        // Save updated cards
        bankCardRepository.save(fromCard);
        bankCardRepository.save(toCard);

        // Create transaction record
        CardTransaction transaction = new CardTransaction();
        transaction.setFromCard(fromCard);
        transaction.setToCard(toCard);
        transaction.setAmount(transferRequest.getAmount());
        transaction.setDescription(transferRequest.getDescription());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.COMPLETED);

        return transactionRepository.save(transaction);
    }

    private void validateCardForTransfer(BankCard card) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new RuntimeException("Card must be active for transfers");
        }

        if (card.getExpirationDate().isBefore(LocalDateTime.now().toLocalDate())) {
            throw new RuntimeException("Card has expired");
        }
    }
}