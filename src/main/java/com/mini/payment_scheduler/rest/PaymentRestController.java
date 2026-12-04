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

    public PaymentRestController(PaymentService paymentService){
        this.paymentService = paymentService;
    }
    // POST /api/customers/2/payments  (JSON body)
    @PostMapping("/customers/{customerId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@PathVariable int customerId,@Valid @RequestBody ScheduledPayment payment){
        ScheduledPayment saved = paymentService.create(customerId, payment);
        String warning = null;
        if (saved.getLateFee().compareTo(BigDecimal.ZERO) > 0) {
            warning = "This payment is past your due date (" + saved.getDueDate()
                    + "). A late fee of $" + saved.getLateFee() + " applies.";

        }
        return new PaymentResponse(saved,warning);
    }
    // GET /api/customers/2/payments
    @GetMapping("/customers/{customerId}/payments")
    public List<ScheduledPayment> findByCustomer(@PathVariable int customerId){
        return  paymentService.findByCustomer(customerId);
    }
    // GET /api/payments/5
    @GetMapping("/payments/{id}")
    public ScheduledPayment findById(@PathVariable int id ){
        return paymentService.findById(id);
    }
    // DELETE /api/payments/5  → soft cancel, the row stays
    @DeleteMapping("/payments/{id}")
    public  ScheduledPayment cancel(@PathVariable int id){
        return paymentService.cancel(id);
    }
}
