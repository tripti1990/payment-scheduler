package com.mini.payment_scheduler.repository;

import com.mini.payment_scheduler.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer,Integer> {
}
