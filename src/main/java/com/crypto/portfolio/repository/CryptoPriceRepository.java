
package com.crypto.portfolio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crypto.portfolio.entity.CryptoPrice;

/**
 * CryptoPriceRepository.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */
public interface CryptoPriceRepository extends JpaRepository<CryptoPrice, Long> {
    Optional<CryptoPrice> findByCryptoName(String cryptoName);
}



