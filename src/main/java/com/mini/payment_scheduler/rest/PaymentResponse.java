package com.mini.payment_scheduler.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mini.payment_scheduler.entity.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentResponse(int id,
                              int customerId,
                              String customerName, BigDecimal amount,BigDecimal lateFee,
                              String cardLast4,   Channel channel,
                              CreatedBy createdBy,
                              Frequency frequency,
                              LocalDate dueDate,
                              LocalDate scheduledDate,
                              LocalDate nextRunDate,
                              PaymentStatus status,
                              int failedAttempts,
                              String warning) {
    // turns an entity into the response: the only place that decides what's shown
    public static PaymentResponse from(ScheduledPayment p,String warning){
        Customer c =p.getCustomer();
        return new PaymentResponse(p.getId(), c.getId(), c.getFirstName() + " " + c.getLastName(),
                p.getAmount(), p.getLateFee(), p.getCardLast4(),
                p.getChannel(), p.getCreatedBy(), p.getFrequency(),
                p.getDueDate(), p.getScheduledDate(), p.getNextRunDate(),
                p.getPaymentStatus(), p.getFailedAttempts(), warning);
    }
}