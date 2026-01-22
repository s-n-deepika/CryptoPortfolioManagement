package com.crypto.portfolio.service;

import com.crypto.portfolio.entity.CryptoPrice;
import com.crypto.portfolio.repository.CryptoPriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

/**
 * CryptoPriceService.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */
@Service
public class CryptoPriceService {

    @Autowired
    private CryptoPriceRepository cryptoRepo;
    
    private final RestTemplate restTemplate = new RestTemplate();

    public List<CryptoPrice> getAllCryptoPrices() {
        return cryptoRepo.findAll();
    }
    
    private static final Map<String, String> CRYPTO_NAME_TO_COINGECKO_ID = Map.of(
            "Bitcoin", "bitcoin",
            "Ethereum", "ethereum",
            "Ripple", "ripple",
            "Tether", "tether",
            "Solana", "solana"
            
            // Add other mappings here as needed
        );

        public Map<String, Double> fetchCurrentPrices() {
            // Get all crypto names from DB
            List<CryptoPrice> cryptos = cryptoRepo.findAll();
            List<String> coinIds = new ArrayList<>();

            for (CryptoPrice c : cryptos) {
                String cgId = CRYPTO_NAME_TO_COINGECKO_ID.get(c.getCryptoName());
                if (cgId != null) {
                    coinIds.add(cgId);
                }
            }

            if (coinIds.isEmpty()) {
                return Collections.emptyMap();
            }

            // Build the CoinGecko API URL dynamically
            String idsParam = String.join(",", coinIds);
            String url = "https://api.coingecko.com/api/v3/simple/price?ids=" + idsParam + "&vs_currencies=usd";

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            JSONObject json = new JSONObject(response.getBody());
            Map<String, Double> priceMap = new HashMap<>();

            // Map response back to your DB crypto names
            for (Map.Entry<String, String> entry : CRYPTO_NAME_TO_COINGECKO_ID.entrySet()) {
                String dbName = entry.getKey();
                String cgId = entry.getValue();
                if (json.has(cgId)) {
                    double price = json.getJSONObject(cgId).getDouble("usd");
                    priceMap.put(dbName, price);
                }
            }

            return priceMap;
        }
        
        public List<Map<String, Object>> fetchAllCoinsList() {
            String url = "https://api.coingecko.com/api/v3/coins/list";

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            JSONArray jsonArray = new JSONArray(response.getBody());
            List<Map<String, Object>> coinsList = new ArrayList<>();

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Map<String, Object> coin = new HashMap<>();
                coin.put("id", obj.getString("id"));             // CoinGecko coin id
                coin.put("symbol", obj.getString("symbol"));     // coin symbol e.g. btc
                coin.put("name", obj.getString("name"));         // coin name e.g. Bitcoin
                coinsList.add(coin);
            }

            return coinsList;
        }

}