package com.mini.payment_scheduler.repository;

import com.mini.payment_scheduler.entity.PaymentStatus;
import com.mini.payment_scheduler.entity.ScheduledPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ScheduledPaymentRepository extends JpaRepository<ScheduledPayment,Integer> {
    // all payments for the one customer
    List<ScheduledPayment> findByCustomerId(int customerId);
    // the extractor : payment due on a given due date
    List<ScheduledPayment> findByNextRunDateAndPaymentStatus(LocalDate date, PaymentStatus status);
}
