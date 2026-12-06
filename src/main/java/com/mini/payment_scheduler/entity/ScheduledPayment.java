package com.mini.payment_scheduler.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "scheduled_payment")
public class ScheduledPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;
    @NotNull
    @Positive
    @Column(name = "amount")
    private BigDecimal amount;
    @Column(name = "late_fee")
    private BigDecimal lateFee = BigDecimal.ZERO;
    @NotBlank
    @Pattern(regexp = "\\d{4}",message = "must be exactly 4 digits")
    @Column(name = "card_last4")
    private String cardLast4;
    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(name = "channel")
    private Channel channel;
    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(name = "created_by")
    private CreatedBy createdBy;
    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(name = "frequency")
    private Frequency frequency;
    @NotNull
    @Column(name = "due_date")
    private LocalDate dueDate;
    @Column(name = "scheduled_date")
    @NotNull
    private LocalDate scheduledDate;
    @Column(name = "next_run_date")
    private LocalDate nextRunDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private PaymentStatus paymentStatus = PaymentStatus.ACTIVE;
    @Column(name = "failed_attempts")
    private int failedAttempts;

    public ScheduledPayment() {
    }

    public ScheduledPayment(Customer customer, BigDecimal amount, String cardLast4, Channel channel, CreatedBy createdBy, Frequency frequency, LocalDate dueDate, LocalDate scheduledDate) {
        this.customer = customer;
        this.amount = amount;
        this.cardLast4 = cardLast4;
        this.channel = channel;
        this.createdBy = createdBy;
        this.frequency = frequency;
        this.dueDate = dueDate;
        this.scheduledDate = scheduledDate;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getLateFee() {
        return lateFee;
    }

    public void setLateFee(BigDecimal lateFee) {
        this.lateFee = lateFee;
    }

    public String getCardLast4() {
        return cardLast4;
    }

    public void setCardLast4(String cardLast4) {
        this.cardLast4 = cardLast4;
    }

    public Channel getChannel() {
        return channel;
    }

    public void setChannel(Channel channel) {
        this.channel = channel;
    }

    public CreatedBy getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(CreatedBy createdBy) {
        this.createdBy = createdBy;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public LocalDate getNextRunDate() {
        return nextRunDate;
    }

    public void setNextRunDate(LocalDate nextRunDate) {
        this.nextRunDate = nextRunDate;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    @Override
    public String toString() {
        return "ScheduledPayment{" +
                "id=" + id +
                ", customer=" + customer +
                ", amount=" + amount +
                ", lateFee=" + lateFee +
                ", cardLast4='" + cardLast4 + '\'' +
                ", channel=" + channel +
                ", createdBy=" + createdBy +
                ", frequency=" + frequency +
                ", dueDate=" + dueDate +
                ", scheduledDate=" + scheduledDate +
                ", nextRunDate=" + nextRunDate +
                ", paymentStatus=" + paymentStatus +
                '}';
    }
}
