/**
 * 
 */
package com.crypto.portfolio.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.crypto.portfolio.entity.CryptoPrice;
import com.crypto.portfolio.repository.CryptoPriceRepository;

/**
 * CryptoPriceController.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */

@RestController
@RequestMapping("/api/cryptos")
@CrossOrigin(origins = "*")
public class CryptoPriceController {

    @Autowired
    private CryptoPriceRepository cryptoRepo;

    @GetMapping
    public List<CryptoPrice> getAllCryptos() {
        return cryptoRepo.findAll();
    }

    @PostMapping("/add")
    public ResponseEntity<?> addCrypto(@RequestBody CryptoPrice crypto) {
        if (cryptoRepo.findByCryptoName(crypto.getCryptoName()).isPresent()) {
            return ResponseEntity.badRequest().body("Cryptocurrency already exists.");
        }
        cryptoRepo.save(crypto);
        return ResponseEntity.ok("Cryptocurrency added successfully.");
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updatePrice(@PathVariable Long id, @RequestBody CryptoPrice updated) {
        return cryptoRepo.findById(id)
                .map(c -> {
                    c.setCryptoName(updated.getCryptoName());
                    c.setPrice(updated.getPrice());
                    cryptoRepo.save(c);
                    return ResponseEntity.ok("Cryptocurrency updated.");
                })
                .orElse(ResponseEntity.notFound().build());
    }
}

