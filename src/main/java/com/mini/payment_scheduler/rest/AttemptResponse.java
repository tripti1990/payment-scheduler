package com.mini.payment_scheduler.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mini.payment_scheduler.entity.PaymentAttempt;
import com.mini.payment_scheduler.entity.AttemptStatus;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AttemptResponse(int id,int paymentId,
                              int batchRunId,   int attemptNumber,
                              AttemptStatus status,
                              String failureReason,
                              LocalDateTime attemptedAt) {
    public static AttemptResponse from(PaymentAttempt a){
        return new AttemptResponse(
                a.getId(), a.getPayment().getId(), a.getBatchRun().getId(),
                a.getAttemptNumber(), a.getStatus(), a.getFailureReason(), a.getAttemptedAt());
    }
    }

