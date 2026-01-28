package com.example.bankcards.repository;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BankCardRepository extends JpaRepository<BankCard, Long> {
    Page<BankCard> findByUser(User user, Pageable pageable);
    Page<BankCard> findByUserAndStatus(User user, CardStatus status, Pageable pageable);
    List<BankCard> findByUserAndStatus(User user, CardStatus status);
    Optional<BankCard> findByEncryptedCardNumber(String encryptedCardNumber);
    Optional<BankCard> findByUserAndId(User user, Long cardId);

    @Query("SELECT c FROM BankCard c WHERE c.user = :user AND (LOWER(c.ownerName) LIKE LOWER(CONCAT('%', :search, '%')) OR c.cardNumber LIKE CONCAT('%', :search, '%'))")
    Page<BankCard> searchByUser(@Param("user") User user, @Param("search") String search, Pageable pageable);

    List<BankCard> findByUser(User user);
}