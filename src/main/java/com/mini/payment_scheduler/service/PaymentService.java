package com.mini.payment_scheduler.service;

import com.mini.payment_scheduler.entity.Customer;
import com.mini.payment_scheduler.entity.PaymentStatus;
import com.mini.payment_scheduler.entity.ScheduledPayment;
import com.mini.payment_scheduler.exception.BusinessException;
import com.mini.payment_scheduler.exception.NotFoundException;
import com.mini.payment_scheduler.repository.ScheduledPaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class PaymentService {
    private static final BigDecimal LATE_FEE = new BigDecimal("25.00");
    private final ScheduledPaymentRepository paymentRepository;
    private final CustomerService customerService;

    public PaymentService(ScheduledPaymentRepository paymentRepository, CustomerService customerService) {
        this.paymentRepository = paymentRepository;
        this.customerService = customerService;

    }

    public ScheduledPayment findById(int id) {
        return paymentRepository.findById(id).orElseThrow(() -> new NotFoundException("Payment id " + id + " not found"));


    }

    public List<ScheduledPayment> findByCustomer(int customerId) {
        customerService.findById(customerId);
        // 404 if the customer does not exist
        return paymentRepository.findByCustomerId(customerId);


    }

    @Transactional
    public ScheduledPayment create(int customerId, ScheduledPayment payment) {
        // rule 2 customer must exist and be active
        Customer customer = customerService.findById(customerId);
        if (!customer.isActive()) {
            throw new BusinessException("Customer Id " + customerId + " is inactive and cannot schedule a payment");
        }
        // Rule 1: late fee if customer scheduler after the due date
        payment.setLateFee(calculateLateFee(payment.getDueDate(), payment.getScheduledDate()));
        // // Rule 3: new payments start ACTIVE and run on the scheduled date
        payment.setId(0);
        payment.setCustomer(customer);
        payment.setPaymentStatus(PaymentStatus.ACTIVE);
        payment.setNextRunDate(payment.getScheduledDate());
        return paymentRepository.save(payment);
    }

    @Transactional
    public ScheduledPayment cancel(int id) {
        // Rule 4: cancel = soft delete (status change),never a real delete
        ScheduledPayment payment = findById(id);
        if (payment.getPaymentStatus() == PaymentStatus.CANCELLED) {
            throw new BusinessException("Payment id " + id + " is already cancelled");
        }
        payment.setPaymentStatus(PaymentStatus.CANCELLED);
        payment.setNextRunDate(null);
        return paymentRepository.save(payment);
    }

    private BigDecimal calculateLateFee(LocalDate dueDate, LocalDate scheduleDate) {
        if (scheduleDate.isAfter(dueDate)) {
            return LATE_FEE;
        }
        return BigDecimal.ZERO;
    }
}
