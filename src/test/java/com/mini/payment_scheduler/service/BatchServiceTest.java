package com.mini.payment_scheduler.service;

import com.mini.payment_scheduler.entity.*;
import com.mini.payment_scheduler.repository.BatchRunRepository;
import com.mini.payment_scheduler.repository.PaymentAttemptRepository;
import com.mini.payment_scheduler.repository.ScheduledPaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class BatchServiceTest {
    private static final LocalDate RUN_DATE = LocalDate.of(2026,12,10);

    @Mock ScheduledPaymentRepository paymentRepository;
    @Mock
    PaymentAttemptRepository attemptRepository;
    @Mock
    BatchRunRepository batchRunRepository;
    @InjectMocks BatchService batchService;
    @BeforeEach
    void setUp(){
        // runBatch always saves the BatchRun, so every test needs this
        when(batchRunRepository.save(any())).thenAnswer(inv-> inv.getArgument(0));
    }
    //helper a payment that is due on RUN_DATE
    private ScheduledPayment duePayment(String card, Frequency frequency,int failedAttempts){
        ScheduledPayment p = new ScheduledPayment(null,new BigDecimal("100.00"),card, Channel.ONLINE, CreatedBy.SELF,frequency,RUN_DATE,RUN_DATE);
        p.setNextRunDate(RUN_DATE);
        p.setFailedAttempts(failedAttempts);
        return p;
    }
    @Test
    void runBatch_cardApproved_saveSuccessAndMovesToNextMonth(){
        //Arrange : one Monthly payment with a good card is  due
        ScheduledPayment p = duePayment("4242",Frequency.MONTHLY,0);
        when(paymentRepository.findByNextRunDateAndPaymentStatus(RUN_DATE, PaymentStatus.ACTIVE))
                .thenReturn(List.of(p));
        //Act
        BatchRun result = batchService.runBatch(RUN_DATE);
        //Assert : catch the attempt that was saved
        ArgumentCaptor<PaymentAttempt> captor = ArgumentCaptor.forClass(PaymentAttempt.class);
        verify(attemptRepository).save(captor.capture());
        assertEquals(AttemptStatus.SUCCESS,captor.getValue().getStatus());
        // the payment itself: we already hold it
        assertEquals(LocalDate.of(2027,1,10),p.getNextRunDate());
        assertEquals(0,p.getFailedAttempts());
        assertEquals(1,result.getSuccessCount());
    }
    @Test
    void runBatch_cardDeclined_saveFailedAndRetriesTomorrow(){
        ScheduledPayment p = duePayment("0000",Frequency.MONTHLY,0);
        when(paymentRepository.findByNextRunDateAndPaymentStatus(RUN_DATE,PaymentStatus.ACTIVE))
                .thenReturn(List.of(p));
        BatchRun result = batchService.runBatch(RUN_DATE);
        ArgumentCaptor<PaymentAttempt> captor = ArgumentCaptor.forClass(PaymentAttempt.class);
        verify(attemptRepository).save(captor.capture());
        assertEquals(AttemptStatus.FAILED,captor.getValue().getStatus());
        assertEquals("Card declined",captor.getValue().getFailureReason());
        assertEquals(RUN_DATE.plusDays(1),p.getNextRunDate()); // retry tomorrow
        assertEquals(1,p.getFailedAttempts());
        assertEquals(PaymentStatus.ACTIVE,p.getPaymentStatus());//not paused yet
        assertEquals(1,result.getFailedCount());
    }
    @Test
    void runBatch_thirdFailure_pausesPayment() {
        ScheduledPayment p = duePayment("0000", Frequency.MONTHLY, 2);  // already failed twice
        when(paymentRepository.findByNextRunDateAndPaymentStatus(RUN_DATE, PaymentStatus.ACTIVE))
                .thenReturn(List.of(p));

        batchService.runBatch(RUN_DATE);

        assertEquals(PaymentStatus.PAUSED, p.getPaymentStatus());
        assertNull(p.getNextRunDate());
        assertEquals(3, p.getFailedAttempts());
    }
    @Test
    void runBatch_weeklyPayment_moveOneWeek(){
        ScheduledPayment p = duePayment("4242",Frequency.WEEKLY,0);
        when(paymentRepository.findByNextRunDateAndPaymentStatus(RUN_DATE,PaymentStatus.ACTIVE))
                .thenReturn(List.of(p));
        batchService.runBatch(RUN_DATE);
        assertEquals(LocalDate.of(2026,12,17),p.getNextRunDate());
    }
    @Test
    void runBatch_oneTimePayment_hasNoNextRun() {
        ScheduledPayment p = duePayment("4242", Frequency.ONE_TIME, 0);
        when(paymentRepository.findByNextRunDateAndPaymentStatus(RUN_DATE, PaymentStatus.ACTIVE))
                .thenReturn(List.of(p));

        batchService.runBatch(RUN_DATE);

        assertNull(p.getNextRunDate());   // paid once, never picked up again
    }
    @Test
    void runBatch_nothingDue_saveNoAttempts(){
        when(paymentRepository.findByNextRunDateAndPaymentStatus(RUN_DATE,PaymentStatus.ACTIVE))
                .thenReturn(List.of()); // empty list
        BatchRun result = batchService.runBatch(RUN_DATE);
        assertEquals(0, result.getTotalCount());
        verify(attemptRepository, never()).save(any());
        verify(paymentRepository, never()).save(any());
    }

}
