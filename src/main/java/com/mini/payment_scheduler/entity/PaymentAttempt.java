package com.mini.payment_scheduler.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment_attempt")
public class PaymentAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @ManyToOne
    @JoinColumn(name = "payment_id")
    private ScheduledPayment payment;
    @ManyToOne
    @JoinColumn(name = "batch_run_id")
    private BatchRun batchRun;
    @Column(name = "attempt_number")
    private  int attemptNumber;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AttemptStatus status;
    @Column(name = "failure_reason")
    private String failureReason;
    @Column(name = "attempted_at")
    private LocalDateTime attemptedAt;
    public PaymentAttempt() {
    }
    public PaymentAttempt(ScheduledPayment payment,BatchRun batchRun,int attemptNumber,
                          AttemptStatus status,String failureReason){
        this.payment = payment;
        this.batchRun = batchRun;
        this.attemptNumber = attemptNumber;
        this.status = status;
        this.failureReason = failureReason;
        this.attemptedAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ScheduledPayment getPayment() {
        return payment;
    }

    public void setPayment(ScheduledPayment payment) {
        this.payment = payment;
    }

    public BatchRun getBatchRun() {
        return batchRun;
    }

    public void setBatchRun(BatchRun batchRun) {
        this.batchRun = batchRun;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(int attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public AttemptStatus getStatus() {
        return status;
    }

    public void setStatus(AttemptStatus status) {
        this.status = status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(LocalDateTime attemptedAt) {
        this.attemptedAt = attemptedAt;
    }

    @Override
    public String toString() {
        return "PaymentAttempt{" +
                "id=" + id +
                ", payment=" + payment +
                ", batchRun=" + batchRun +
                ", attemptNumber=" + attemptNumber +
                ", status=" + status +
                ", failureReason='" + failureReason + '\'' +
                ", attemptedAt=" + attemptedAt +
                '}';
    }
}
