package com.mini.payment_scheduler.repository;

import com.mini.payment_scheduler.entity.BatchRun;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchRunRepository extends JpaRepository<BatchRun,Integer> {
}
