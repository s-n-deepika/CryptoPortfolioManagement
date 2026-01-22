package com.crypto.portfolio.controller;

import com.crypto.portfolio.entity.*;
import com.crypto.portfolio.repository.*;
import com.crypto.portfolio.service.CryptoPriceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * PortfolioController.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */
@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin(origins = "*")
public class PortfolioController {

    @Autowired private PortfolioRepository portfolioRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private CryptoPriceRepository cryptoRepo;
    @Autowired private TransactionRepository transactionRepo; 
    @Autowired private CryptoPriceService cryptoPriceService;

    // Get portfolio for a user
    @GetMapping("/{userId}")
    public ResponseEntity<?> getPortfolio(@PathVariable Long userId) {
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();

        List<Portfolio> holdings = portfolioRepo.findByUser(userOpt.get());
        List<Map<String, Object>> response = new ArrayList<>();
        double totalValue = 0;

        for (Portfolio p : holdings) {
            double value = p.getQuantity() * p.getCrypto().getPrice();
            totalValue += value;

            Map<String, Object> item = new HashMap<>();
            item.put("cryptoId", p.getCrypto().getCryptoId());   // <--- Add this line
            item.put("crypto", p.getCrypto().getCryptoName());
            item.put("quantity", p.getQuantity());
            item.put("price", p.getCrypto().getPrice());
            item.put("value", value);
            response.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalValue", totalValue);
        result.put("portfolio", response);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateQuantity(@RequestParam Long userId,
                                            @RequestParam Long cryptoId,
                                            @RequestParam String action,
                                            @RequestParam Double quantity) {
        Optional<User> userOpt = userRepo.findById(userId);
        Optional<CryptoPrice> cryptoOpt = cryptoRepo.findById(cryptoId);

        if (userOpt.isEmpty() || cryptoOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid user or crypto ID");
        }

        User user = userOpt.get();
        CryptoPrice crypto = cryptoOpt.get();

        Optional<Portfolio> portfolioOpt = portfolioRepo.findByUserAndCrypto_CryptoId(user, cryptoId);

        if (portfolioOpt.isEmpty()) {
            if (action.equalsIgnoreCase("remove")) {
                return ResponseEntity.badRequest().body("No holdings found to remove");
            }
            // If adding and portfolio doesn't exist, create new
            Portfolio newPortfolio = new Portfolio(null, user, crypto, quantity);
            portfolioRepo.save(newPortfolio);
        } else {
            Portfolio p = portfolioOpt.get();

            if (action.equalsIgnoreCase("add")) {
                p.setQuantity(p.getQuantity() + quantity);
                portfolioRepo.save(p);
            } else if (action.equalsIgnoreCase("remove")) {
                if (p.getQuantity() < quantity) {
                    return ResponseEntity.badRequest().body("Not enough holdings to remove");
                }
                double newQuantity = p.getQuantity() - quantity;
                if (newQuantity == 0) {
                    portfolioRepo.delete(p);  // Remove the portfolio entry completely if zero
                } else {
                    p.setQuantity(newQuantity);
                    portfolioRepo.save(p);
                }
            } else {
                return ResponseEntity.badRequest().body("Invalid action: use 'add' or 'remove'");
            }
        }

        // Save transaction record as usual
        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setCrypto(crypto);
        tx.setAction(action);
        tx.setQuantity(quantity);
        tx.setPrice(crypto.getPrice());
        tx.setTransactionDate(LocalDateTime.now());

        transactionRepo.save(tx);

        return ResponseEntity.ok("Portfolio updated.");
    }

    
    @GetMapping("/cryptoprices")
    public ResponseEntity<List<CryptoPrice>> getAllCryptoPrices() {
        List<CryptoPrice> cryptoPrices = cryptoPriceService.getAllCryptoPrices();
        return ResponseEntity.ok(cryptoPrices);
    }
}

