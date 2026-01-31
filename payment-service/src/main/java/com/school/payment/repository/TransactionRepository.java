package com.school.payment.repository;

import com.school.payment.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByPaymentId(Long paymentId);

    List<Transaction> findByStudentId(Long studentId);

    List<Transaction> findByStudentIdOrderByTransactionDateDesc(Long studentId);

    List<Transaction> findByTransactionDateBetween(LocalDateTime start, LocalDateTime end);

    List<Transaction> findByPaymentMethod(Transaction.PaymentMethod paymentMethod);

    List<Transaction> findByReferenceNumber(String referenceNumber);
}
