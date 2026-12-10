package com.mini.payment_scheduler.rest;

import com.mini.payment_scheduler.entity.ScheduledPayment;
import com.mini.payment_scheduler.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PaymentRestController {
    private final PaymentService paymentService;

    public PaymentRestController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST /api/customers/2/payments  (JSON body)
    @PostMapping("/customers/{customerId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@PathVariable int customerId, @Valid @RequestBody ScheduledPayment payment) {
        ScheduledPayment saved = paymentService.create(customerId, payment);
        String warning = null;
        if (saved.getLateFee().compareTo(BigDecimal.ZERO) > 0) {
            warning = "This payment is past your due date (" + saved.getDueDate()
                    + "). A late fee of $" + saved.getLateFee() + " applies.";

        }
        return PaymentResponse.from(saved, warning);
    }

    // GET /api/customers/2/payments
    @GetMapping("/customers/{customerId}/payments")
    public List<PaymentResponse> findByCustomer(@PathVariable int customerId) {
        return paymentService.findByCustomer(customerId).stream()
                .map(p -> PaymentResponse.from(p, null))
                .toList();

    }

    // GET /api/payments/5
    @GetMapping("/payments/{id}")
    public PaymentResponse findById(@PathVariable int id) {
        return PaymentResponse.from(paymentService.findById(id), null);
    }

    // DELETE /api/payments/5  → soft cancel, the row stays
    @DeleteMapping("/payments/{id}")
    public PaymentResponse cancel(@PathVariable int id) {
      return PaymentResponse.from(paymentService.cancel(id), null);

    }
}