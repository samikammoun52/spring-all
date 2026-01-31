package com.school.payment.controller;

import com.school.payment.entity.Payment;
import com.school.payment.entity.Transaction;
import com.school.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // ========== Admin Only: Payment CRUD ==========

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT')")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT')")
    public ResponseEntity<Payment> createPayment(@Valid @RequestBody Payment payment) {
        Payment created = paymentService.createPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, 
                                                  @Valid @RequestBody Payment payment) {
        return ResponseEntity.ok(paymentService.updatePayment(id, payment));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Student: View Payments by Student ID ==========
    // Students pass their ID from frontend (stored in localStorage from /api/auth/me)

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT')")
    public ResponseEntity<List<Payment>> getPaymentsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(paymentService.getPaymentsByStudent(studentId));
    }

    @GetMapping("/student/{studentId}/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT')")
    public ResponseEntity<List<Payment>> getPendingPaymentsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(paymentService.getPendingPaymentsByStudent(studentId));
    }

    @GetMapping("/student/{studentId}/year/{academicYear}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT')")
    public ResponseEntity<List<Payment>> getPaymentsByStudentAndYear(
            @PathVariable Long studentId, 
            @PathVariable String academicYear) {
        return ResponseEntity.ok(paymentService.getPaymentsByStudentAndYear(studentId, academicYear));
    }

    // ========== Admin Only: Payment Status ==========

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Payment>> getPendingPayments() {
        return ResponseEntity.ok(paymentService.getPendingPayments());
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Payment>> getPaymentsByStatus(@PathVariable String status) {
        Payment.PaymentStatus paymentStatus = Payment.PaymentStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(paymentService.getPaymentsByStatus(paymentStatus));
    }

    // ========== Payment Processing ==========

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT')")
    public ResponseEntity<Transaction> processPayment(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        Transaction.PaymentMethod method = Transaction.PaymentMethod.valueOf(
                request.get("paymentMethod").toString().toUpperCase());
        String notes = request.get("notes") != null ? request.get("notes").toString() : null;
        
        Transaction transaction = paymentService.processPayment(id, amount, method, notes);
        return ResponseEntity.ok(transaction);
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Transaction> processRefund(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String notes = request.get("notes") != null ? request.get("notes").toString() : null;
        
        Transaction transaction = paymentService.processRefund(id, amount, notes);
        return ResponseEntity.ok(transaction);
    }
}
