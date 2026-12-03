package com.mini.payment_scheduler.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mini.payment_scheduler.entity.ScheduledPayment;
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentResponse(ScheduledPayment payment,String warning) {
}
