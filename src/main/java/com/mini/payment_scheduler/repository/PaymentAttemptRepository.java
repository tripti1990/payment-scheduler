package com.mini.payment_scheduler.repository;

import com.mini.payment_scheduler.entity.PaymentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt,Integer> {
  List<PaymentAttempt> findByPaymentId(int paymentId);
}
