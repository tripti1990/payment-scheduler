package com.mini.payment_scheduler.service;

import com.mini.payment_scheduler.entity.*;
import com.mini.payment_scheduler.repository.ScheduledPaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.mini.payment_scheduler.exception.BusinessException;
import com.mini.payment_scheduler.exception.NotFoundException;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {
    @Mock
    private ScheduledPaymentRepository paymentRepository; // fake
    @Mock
    private CustomerService customerService; //fake
    @InjectMocks
    private PaymentService paymentService; //The real class gives the fakes
    private Customer activeCustomer;

    @BeforeEach
    void setUp(){
        activeCustomer = new Customer("Tripti","Sharma","sharma@test.com","65444132122");
    }
    //helper payment with these two dates
    private ScheduledPayment payment(LocalDate dueDate,LocalDate scheduledDate){
        return new ScheduledPayment(null, new BigDecimal("100.00"),"4242", Channel.ONLINE, CreatedBy.SELF, Frequency.MONTHLY,dueDate,scheduledDate);
    }
    @Test
    void create_scheduledBeforeDueDate_notLateFee(){
        //Arrange
        when(customerService.findById(1)).thenReturn(activeCustomer);
        when(paymentRepository.save(any(ScheduledPayment.class)))
                .thenAnswer(invocation->invocation.getArgument(0));
        ScheduledPayment p = payment(LocalDate.of(2026,12,15),LocalDate.of(2026,12,10));
        //Act
        ScheduledPayment saved = paymentService.create(1,p);
        //Assert
        assertEquals(0,saved.getLateFee().compareTo(BigDecimal.ZERO));
        assertEquals(PaymentStatus.ACTIVE,saved.getPaymentStatus());
        assertEquals(LocalDate.of(2026,12,10),saved.getNextRunDate());
    }
    @Test
    void create_scheduledAfterDueDate_chargesLateFee(){
        //Arrange
        when(customerService.findById(1)).thenReturn(activeCustomer);
        when(paymentRepository.save(any(ScheduledPayment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        ScheduledPayment p = payment(LocalDate.of(2026,12,15),LocalDate.of(2026,12,18));
        // Act
        ScheduledPayment saved = paymentService.create(1,p);
        //Assert
        assertEquals(new BigDecimal("25.00"),saved.getLateFee());

    }
    @Test
    void create_scheduledOnDueDate_noLateFee() {
        // the boundary: paying ON the due date is still on time
        when(customerService.findById(1)).thenReturn(activeCustomer);
        when(paymentRepository.save(any(ScheduledPayment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        ScheduledPayment p = payment(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 15));

        ScheduledPayment saved = paymentService.create(1, p);

        assertEquals(0, saved.getLateFee().compareTo(BigDecimal.ZERO));
    }

    @Test
    void create_inactiveCustomer_throwsAndSavesNothing() {
        activeCustomer.setActive(false);
        when(customerService.findById(1)).thenReturn(activeCustomer);
        ScheduledPayment p = payment(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 10));

        assertThrows(BusinessException.class, () -> paymentService.create(1, p));
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void create_unknownCustomer_throwsNotFound() {
        when(customerService.findById(99))
                .thenThrow(new NotFoundException("Customer Id 99 not found"));
        ScheduledPayment p = payment(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 10));

        assertThrows(NotFoundException.class, () -> paymentService.create(99, p));
    }

    @Test
    void cancel_activePayment_setsCancelledAndClearsNextRun() {
        ScheduledPayment p = payment(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 10));
        p.setNextRunDate(LocalDate.of(2026, 12, 10));
        when(paymentRepository.findById(5)).thenReturn(Optional.of(p));
        when(paymentRepository.save(any(ScheduledPayment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ScheduledPayment cancelled = paymentService.cancel(5);

        assertEquals(PaymentStatus.CANCELLED, cancelled.getPaymentStatus());
        assertNull(cancelled.getNextRunDate());
        verify(paymentRepository, never()).delete(any());   // soft delete: nothing removed
    }

    @Test
    void cancel_alreadyCancelled_throws() {
        ScheduledPayment p = payment(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 10));
        p.setPaymentStatus(PaymentStatus.CANCELLED);
        when(paymentRepository.findById(5)).thenReturn(Optional.of(p));

        assertThrows(BusinessException.class, () -> paymentService.cancel(5));
    }

    @Test
    void findById_missing_throwsNotFoundWithMessage() {
        when(paymentRepository.findById(999)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> paymentService.findById(999));
        assertEquals("Payment id 999 not found", ex.getMessage());
    }
}
