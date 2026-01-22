/**
 * 
 */
package com.crypto.portfolio.controller;

import java.util.*;

import org.json.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.crypto.portfolio.entity.CryptoPrice;
import com.crypto.portfolio.entity.Transaction;
import com.crypto.portfolio.repository.CryptoPriceRepository;
import com.crypto.portfolio.repository.PortfolioRepository;
import com.crypto.portfolio.repository.TransactionRepository;
import com.crypto.portfolio.service.CryptoPriceService;

/**
 * CryptoAdminController.java
 *
 * Admin REST controller for managing cryptocurrencies.
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */
@RestController
@RequestMapping("/api/admin/cryptos")
@CrossOrigin(origins = "*")
public class CryptoAdminController {

    @Autowired
    private CryptoPriceRepository cryptoRepo;
    
    @Autowired
    private CryptoPriceService priceService;
    
    @Autowired
    private PortfolioRepository portfolioRepo;
    
    @Autowired
    private TransactionRepository transactionRepo;

    /**
     * Get all cryptocurrencies
     */
    @GetMapping
    public ResponseEntity<List<CryptoPrice>> getAllCryptos() {
        return ResponseEntity.ok(cryptoRepo.findAll());
    }

    /**
     * Add a new cryptocurrency
     */
    @PostMapping
    public ResponseEntity<?> addCrypto(@RequestBody CryptoPrice crypto) {
        if (crypto.getCryptoName() == null || crypto.getPrice() == null) {
            return ResponseEntity.badRequest().body("Missing crypto name or price.");
        }
        
        if (crypto.getPrice() < 0) {
            return ResponseEntity.badRequest().body("Price must be non-negative");
        }
        return ResponseEntity.ok(cryptoRepo.save(crypto));
    }

    /**
     * Update the price of an existing cryptocurrency
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCrypto(@PathVariable Long id, @RequestBody CryptoPrice cryptoData) {
        Optional<CryptoPrice> opt = cryptoRepo.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        CryptoPrice existing = opt.get();
        existing.setPrice(cryptoData.getPrice());
        return ResponseEntity.ok(cryptoRepo.save(existing));
    }

    /**
     * Delete a cryptocurrency by ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCrypto(@PathVariable Long id) {
        Optional<CryptoPrice> opt = cryptoRepo.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        CryptoPrice crypto = opt.get();

        // Check if this crypto is in use
        boolean inUse = portfolioRepo.existsByCrypto(crypto) || transactionRepo.existsByCrypto(crypto);
        if (inUse) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Cannot delete: This cryptocurrency is used in portfolios or transactions.");
        }

        cryptoRepo.deleteById(id);
        return ResponseEntity.ok("Deleted successfully.");
    }



    /**
     * Get total market value of all cryptocurrencies
     */
    @GetMapping("/total-value")
    public ResponseEntity<Double> getTotalMarketValue() {
        List<CryptoPrice> all = cryptoRepo.findAll();
        double total = all.stream().mapToDouble(c -> c.getPrice() != null ? c.getPrice() : 0).sum();
        return ResponseEntity.ok(total);
    }

    /**
     * Search cryptocurrency by name (case-insensitive contains match)
     */
    @GetMapping("/search")
    public ResponseEntity<List<CryptoPrice>> searchCrypto(@RequestParam String name) {
        List<CryptoPrice> all = cryptoRepo.findAll();
        List<CryptoPrice> filtered = all.stream()
            .filter(c -> c.getCryptoName() != null && c.getCryptoName().toLowerCase().contains(name.toLowerCase()))
            .toList();
        return ResponseEntity.ok(filtered);
    }

    @PostMapping("/update-prices")
    public ResponseEntity<String> updateCryptoPrices() {
        Map<String, Double> prices = priceService.fetchCurrentPrices();

        for (Map.Entry<String, Double> entry : prices.entrySet()) {
            String cryptoName = entry.getKey();
            Double newPrice = entry.getValue();

            Optional<CryptoPrice> optionalCrypto = cryptoRepo.findByCryptoName(cryptoName);
            if (optionalCrypto.isPresent()) {
                CryptoPrice crypto = optionalCrypto.get();
                crypto.setPrice(newPrice);
                cryptoRepo.save(crypto);
            } else {
                // Optionally add a new entry if the crypto doesn't exist
                CryptoPrice newCrypto = new CryptoPrice();
                newCrypto.setCryptoName(cryptoName);
                newCrypto.setPrice(newPrice);
                cryptoRepo.save(newCrypto);
            }
        }

        return ResponseEntity.ok("Prices updated successfully.");
    }
    
    @GetMapping("/coingecko-list")
    public ResponseEntity<List<Map<String, Object>>> getCoinGeckoList() {
        List<Map<String, Object>> coinList = priceService.fetchAllCoinsList();
        return ResponseEntity.ok(coinList);
    }
    
    @GetMapping("/coingecko-top-cryptos")
    public ResponseEntity<List<Map<String, String>>> getTopCryptos() {
        String url = "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&order=market_cap_desc&per_page=50&page=1&sparkline=false";

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        
        try {
            JSONArray jsonArray = new JSONArray(response.getBody());
            List<Map<String, String>> topCryptos = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject coin = jsonArray.getJSONObject(i);
                Map<String, String> coinData = new HashMap<>();
                coinData.put("id", coin.getString("id"));
                coinData.put("name", coin.getString("name"));
                coinData.put("symbol", coin.getString("symbol"));
                topCryptos.add(coinData);
            }
            return ResponseEntity.ok(topCryptos);
        } catch (JSONException e) {
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }
    
    @GetMapping("/transactions")
    public List<Transaction> getAllTransactions() {
        return transactionRepo.findAll(); // Or a DTO list to avoid sending full entities
    }



}
