/**
 * 
 */
package com.crypto.portfolio.repository;

import com.crypto.portfolio.entity.CryptoPrice;
import com.crypto.portfolio.entity.Portfolio;
import com.crypto.portfolio.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * PortfolioRepository.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    List<Portfolio> findByUser(User user);
    //Optional<Portfolio> findByUserAndCrypto_UserId(User user, Long cryptoId);
    Optional<Portfolio> findByUserAndCrypto_CryptoId(User user, Long cryptoId);
    boolean existsByCrypto(CryptoPrice crypto);

}

