package com.school.payment.controller;

import com.school.payment.entity.Transaction;
import com.school.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final PaymentService paymentService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(paymentService.getAllTransactions());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getTransactionById(id));
    }

    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Transaction>> getTransactionsByPayment(@PathVariable Long paymentId) {
        return ResponseEntity.ok(paymentService.getTransactionsByPayment(paymentId));
    }

    // ========== Student: View Transactions by Student ID ==========
    // Frontend passes studentId from user context (localStorage)
    // Security only checks role - students can access this endpoint

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT')")
    public ResponseEntity<List<Transaction>> getTransactionsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(paymentService.getTransactionsByStudent(studentId));
    }
}
