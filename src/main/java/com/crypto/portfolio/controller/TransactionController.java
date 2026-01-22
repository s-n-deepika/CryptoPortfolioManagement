package com.crypto.portfolio.controller;

import com.crypto.portfolio.entity.Transaction;
import com.crypto.portfolio.entity.User;
import com.crypto.portfolio.repository.TransactionRepository;
import com.crypto.portfolio.repository.UserRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * TransactionController.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */
@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepo;

    @Autowired
    private UserRepository userRepo;

    // 🔹 Get all transactions for a specific user
    @GetMapping("/{userId}")
    public ResponseEntity<?> getTransactions(@PathVariable Long userId) {
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found.");
        }

        List<Transaction> transactions = transactionRepo.findByUser(userOpt.get());
        return ResponseEntity.ok(transactions);
    }
    
  @GetMapping("/report/weekly/{userId}")
    public ResponseEntity<?> generateWeeklyReport(@PathVariable Long userId) {
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found.");
        }

        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(7);

        List<Transaction> txs = transactionRepo.findByUserAndTransactionDateBetween(userOpt.get(), start, end);

        try {
            String folderPath = "reports";
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get(folderPath));
            String fileName = "Weekly_Report_" + userId + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf";
            String filePath = folderPath + "/" + fileName;

            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            document.addTitle("Weekly Crypto Transaction Report");
            document.add(new Paragraph("Weekly Transaction Report"));
            document.add(new Paragraph("User: " + userOpt.get().getName()));
            document.add(new Paragraph("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
            document.add(new Paragraph(" "));
            
            document.add(new Paragraph("\n\n")); // 2 lines of spacing before table
            
            PdfPTable table = new PdfPTable(6);
            table.addCell("ID");
            table.addCell("Crypto");
            table.addCell("Action");
            table.addCell("Quantity");
            table.addCell("Price");
            table.addCell("Date");

            for (Transaction tx : txs) {
                table.addCell(String.valueOf(tx.getTransactionId()));
                table.addCell(tx.getCrypto().getCryptoName());
                table.addCell(tx.getAction());
                table.addCell(String.valueOf(tx.getQuantity()));
                table.addCell(String.valueOf(tx.getPrice()));
                table.addCell(tx.getTransactionDate().toString());
            }

            document.add(table);
            document.close();

            return ResponseEntity.ok("PDF Report generated: " + filePath);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error generating report: " + e.getMessage());
        }
    }
}
