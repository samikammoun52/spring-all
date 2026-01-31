package com.school.payment.service;

import com.school.payment.entity.Payment;
import com.school.payment.entity.Transaction;
import com.school.payment.repository.PaymentRepository;
import com.school.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;

    // ========== Payment CRUD ==========

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
    }

    public Payment createPayment(Payment payment) {
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        if (payment.getAmountPaid() == null) {
            payment.setAmountPaid(BigDecimal.ZERO);
        }
        return paymentRepository.save(payment);
    }

    public Payment updatePayment(Long id, Payment paymentDetails) {
        Payment payment = getPaymentById(id);
        payment.setStudentName(paymentDetails.getStudentName());
        payment.setPaymentType(paymentDetails.getPaymentType());
        payment.setAmount(paymentDetails.getAmount());
        payment.setDueDate(paymentDetails.getDueDate());
        payment.setAcademicYear(paymentDetails.getAcademicYear());
        payment.setDescription(paymentDetails.getDescription());
        payment.setUpdatedAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    public void deletePayment(Long id) {
        Payment payment = getPaymentById(id);
        paymentRepository.delete(payment);
    }

    // ========== Payment by Student ==========

    public List<Payment> getPaymentsByStudent(Long studentId) {
        return paymentRepository.findByStudentId(studentId);
    }

    public List<Payment> getPendingPaymentsByStudent(Long studentId) {
        return paymentRepository.findPendingPaymentsByStudent(studentId);
    }

    public List<Payment> getPaymentsByStudentAndYear(Long studentId, String academicYear) {
        return paymentRepository.findByStudentIdAndAcademicYear(studentId, academicYear);
    }

    // ========== Payment Processing ==========

    @Transactional
    public Transaction processPayment(Long paymentId, BigDecimal amount, 
                                       Transaction.PaymentMethod paymentMethod, String notes) {
        Payment payment = getPaymentById(paymentId);
        
        // Create transaction
        Transaction transaction = new Transaction();
        transaction.setPaymentId(paymentId);
        transaction.setStudentId(payment.getStudentId());
        transaction.setAmount(amount);
        transaction.setTransactionType(Transaction.TransactionType.PAYMENT);
        transaction.setPaymentMethod(paymentMethod);
        transaction.setReferenceNumber(generateReferenceNumber());
        transaction.setNotes(notes);
        transaction.setTransactionDate(LocalDateTime.now());
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Update payment
        BigDecimal newAmountPaid = payment.getAmountPaid().add(amount);
        payment.setAmountPaid(newAmountPaid);
        
        if (newAmountPaid.compareTo(payment.getAmount()) >= 0) {
            payment.setStatus(Payment.PaymentStatus.PAID);
        } else {
            payment.setStatus(Payment.PaymentStatus.PARTIAL);
        }
        
        paymentRepository.save(payment);
        
        return savedTransaction;
    }

    @Transactional
    public Transaction processRefund(Long paymentId, BigDecimal amount, String notes) {
        Payment payment = getPaymentById(paymentId);
        
        // Create refund transaction
        Transaction transaction = new Transaction();
        transaction.setPaymentId(paymentId);
        transaction.setStudentId(payment.getStudentId());
        transaction.setAmount(amount);
        transaction.setTransactionType(Transaction.TransactionType.REFUND);
        transaction.setPaymentMethod(Transaction.PaymentMethod.BANK_TRANSFER);
        transaction.setReferenceNumber(generateReferenceNumber());
        transaction.setNotes(notes);
        transaction.setTransactionDate(LocalDateTime.now());
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Update payment
        BigDecimal newAmountPaid = payment.getAmountPaid().subtract(amount);
        payment.setAmountPaid(newAmountPaid.max(BigDecimal.ZERO));
        
        if (newAmountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            payment.setStatus(Payment.PaymentStatus.PENDING);
        } else if (newAmountPaid.compareTo(payment.getAmount()) < 0) {
            payment.setStatus(Payment.PaymentStatus.PARTIAL);
        }
        
        paymentRepository.save(payment);
        
        return savedTransaction;
    }

    // ========== Transaction History ==========

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getTransactionsByPayment(Long paymentId) {
        return transactionRepository.findByPaymentId(paymentId);
    }

    public List<Transaction> getTransactionsByStudent(Long studentId) {
        return transactionRepository.findByStudentIdOrderByTransactionDateDesc(studentId);
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + id));
    }

    // ========== Stats ==========

    public List<Payment> getPendingPayments() {
        return paymentRepository.findPendingPayments();
    }

    public List<Payment> getPaymentsByStatus(Payment.PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    // ========== Helper ==========

    private String generateReferenceNumber() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
