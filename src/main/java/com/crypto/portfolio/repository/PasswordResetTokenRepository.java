/**
 * 
 */
package com.crypto.portfolio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crypto.portfolio.entity.PasswordResetToken;

/**
 * PasswordResetTokenRepository.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
}

