package com.school.payment.repository;

import com.school.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByStudentId(Long studentId);

    List<Payment> findByStatus(Payment.PaymentStatus status);

    List<Payment> findByPaymentType(String paymentType);

    List<Payment> findByAcademicYear(String academicYear);

    List<Payment> findByStudentIdAndAcademicYear(Long studentId, String academicYear);

    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING' OR p.status = 'PARTIAL'")
    List<Payment> findPendingPayments();

    @Query("SELECT p FROM Payment p WHERE p.studentId = :studentId AND (p.status = 'PENDING' OR p.status = 'PARTIAL')")
    List<Payment> findPendingPaymentsByStudent(Long studentId);
}
