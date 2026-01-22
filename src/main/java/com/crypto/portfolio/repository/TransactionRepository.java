package com.crypto.portfolio.repository;

import com.crypto.portfolio.entity.CryptoPrice;
import com.crypto.portfolio.entity.Transaction;
import com.crypto.portfolio.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * TransactionRepository.java
 * 
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUser(User user);
    List<Transaction> findByUserAndTransactionDateBetween(User user, LocalDateTime start, LocalDateTime end);
    boolean existsByCrypto(CryptoPrice crypto);

}

