package com.example.bankcards.repository;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.CardTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    Page<CardTransaction> findByFromCard_UserOrToCard_User(BankCard fromCard, BankCard toCard, Pageable pageable);
    List<CardTransaction> findByFromCardOrToCard(BankCard fromCard, BankCard toCard);
}