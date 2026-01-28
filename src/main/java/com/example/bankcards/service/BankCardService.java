package com.example.bankcards.service;

import com.example.bankcards.dto.BankCardDTO;
import com.example.bankcards.dto.CardResponseDTO;
import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.BankCardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardNumberEncryptor;
import com.example.bankcards.util.CardNumberMasker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BankCardService {

    @Autowired
    private BankCardRepository bankCardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CardNumberEncryptor cardNumberEncryptor;

    @Autowired
    private CardNumberMasker cardNumberMasker;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public BankCard createCard(BankCardDTO cardDTO) throws Exception {
        User currentUser = getCurrentUser();

        BankCard card = new BankCard();
        card.setCardNumber(cardDTO.getCardNumber());

        // Encrypt card number
        String encryptedCardNumber = cardNumberEncryptor.encrypt(cardDTO.getCardNumber());
        card.setEncryptedCardNumber(encryptedCardNumber);

        card.setOwnerName(cardDTO.getOwnerName());
        card.setExpirationDate(cardDTO.getExpirationDate());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(cardDTO.getBalance() != null ? cardDTO.getBalance() : BigDecimal.ZERO);
        card.setUser(currentUser);

        return bankCardRepository.save(card);
    }

    public Page<CardResponseDTO> getUserCards(Pageable pageable, String search, CardStatus status) {
        User currentUser = getCurrentUser();

        Page<BankCard> cards;
        if (search != null && !search.isEmpty()) {
            cards = bankCardRepository.searchByUser(currentUser, search, pageable);
        } else if (status != null) {
            cards = bankCardRepository.findByUserAndStatus(currentUser, status, pageable);
        } else {
            cards = bankCardRepository.findByUser(currentUser, pageable);
        }

        return cards.map(this::convertToResponseDTO);
    }

    public CardResponseDTO getCardById(Long cardId) {
        User currentUser = getCurrentUser();
        BankCard card = bankCardRepository.findByUserAndId(currentUser, cardId).orElseThrow(() -> new RuntimeException("Card not found"));

        return convertToResponseDTO(card);
    }

    @Transactional
    public BankCard updateCardStatus(Long cardId, CardStatus status) {
        User currentUser = getCurrentUser();
        BankCard card = bankCardRepository.findByUserAndId(currentUser, cardId).orElseThrow(() -> new RuntimeException("Card not found"));

        card.setStatus(status);
        return bankCardRepository.save(card);
    }

    public BigDecimal getCardBalance(Long cardId) {
        User currentUser = getCurrentUser();
        BankCard card = bankCardRepository.findByUserAndId(currentUser, cardId).orElseThrow(() -> new RuntimeException("Card not found"));

        return card.getBalance();
    }

    @Transactional
    public void deleteCard(Long cardId) {
        User currentUser = getCurrentUser();
        BankCard card = bankCardRepository.findByUserAndId(currentUser, cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        bankCardRepository.delete(card);
    }

    private CardResponseDTO convertToResponseDTO(BankCard card) {
        CardResponseDTO dto = new CardResponseDTO();
        dto.setId(card.getId());
        dto.setMaskedCardNumber(cardNumberMasker.maskCardNumber(card.getCardNumber()));
        dto.setOwnerName(card.getOwnerName());
        dto.setExpirationDate(card.getExpirationDate());
        dto.setStatus(card.getStatus());
        dto.setBalance(card.getBalance());
        return dto;
    }

    // Admin methods
    public Page<CardResponseDTO> getAllCards(Pageable pageable, CardStatus status) {
        Page<BankCard> cards;
        if (status != null) {
            cards = bankCardRepository.findAll(pageable);//.filter(card -> card.getStatus()== status);
        } else {
            cards = bankCardRepository.findAll(pageable);
        }

        return cards.map(this::convertToResponseDTO);
    }

    @Transactional
    public BankCard adminUpdateCard(Long cardId, BankCardDTO cardDTO) throws Exception {
        BankCard card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        if (cardDTO.getCardNumber() != null) {
            card.setCardNumber(cardDTO.getCardNumber());
            String encryptedCardNumber = cardNumberEncryptor.encrypt(cardDTO.getCardNumber());
            card.setEncryptedCardNumber(encryptedCardNumber);
        }

        if (cardDTO.getOwnerName() != null) {
            card.setOwnerName(cardDTO.getOwnerName());
        }

        if (cardDTO.getExpirationDate() != null) {
            card.setExpirationDate(cardDTO.getExpirationDate());
        }

        if (cardDTO.getStatus() != null) {
            card.setStatus(cardDTO.getStatus());
        }

        if (cardDTO.getBalance() != null) {
            card.setBalance(cardDTO.getBalance());
        }

        return bankCardRepository.save(card);
    }
}