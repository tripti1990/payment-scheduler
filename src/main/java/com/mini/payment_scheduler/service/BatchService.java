package com.mini.payment_scheduler.service;

import com.mini.payment_scheduler.entity.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.mini.payment_scheduler.repository.BatchRunRepository;
import com.mini.payment_scheduler.repository.PaymentAttemptRepository;
import com.mini.payment_scheduler.repository.ScheduledPaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BatchService {

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final Logger log = LoggerFactory.getLogger(BatchService.class);

    private final ScheduledPaymentRepository paymentRepository;
    private final PaymentAttemptRepository attemptRepository;
    private final BatchRunRepository batchRunRepository;

    public BatchService(ScheduledPaymentRepository paymentRepository,
                        PaymentAttemptRepository attemptRepository,
                        BatchRunRepository batchRunRepository) {
        this.paymentRepository = paymentRepository;
        this.attemptRepository = attemptRepository;
        this.batchRunRepository = batchRunRepository;
    }

    @Transactional
    public BatchRun runBatch(LocalDate runDate) {
        BatchRun batchRun = batchRunRepository.save(new BatchRun(runDate));


        // 1. EXTRACT: active payments due on this date
        List<ScheduledPayment> duePayments =
                paymentRepository.findByNextRunDateAndPaymentStatus(runDate, PaymentStatus.ACTIVE);

        int success = 0;
        int failed = 0;

        for (ScheduledPayment payment : duePayments) {
            // 2. PROCESS
            int attemptNumber = payment.getFailedAttempts() + 1;

            if (chargeCard(payment)) {
                attemptRepository.save(new PaymentAttempt(payment, batchRun, attemptNumber,
                        AttemptStatus.SUCCESS, null));
                payment.setFailedAttempts(0);
                payment.setNextRunDate(nextDate(runDate, payment.getFrequency()));
                success++;
            } else {
                attemptRepository.save(new PaymentAttempt(payment, batchRun, attemptNumber,
                        AttemptStatus.FAILED, "Card declined"));
                payment.setFailedAttempts(attemptNumber);
                if (attemptNumber >= MAX_FAILED_ATTEMPTS) {
                    payment.setPaymentStatus(PaymentStatus.PAUSED);   // stop retrying
                    payment.setNextRunDate(null);
                } else {
                    payment.setNextRunDate(runDate.plusDays(1));     // retry tomorrow
                }
                failed++;
            }
            paymentRepository.save(payment);
        }

        // 3. RECORD the totals
        batchRun.setTotalCount(duePayments.size());
        batchRun.setSuccessCount(success);
        batchRun.setFailedCount(failed);
        batchRun.setFinishedAt(LocalDateTime.now());

        log.info("Batch for {}: {} processed, {} succeeded, {} failed",
                runDate, duePayments.size(), success, failed);

        return batchRunRepository.save(batchRun);
    }
    public List<PaymentAttempt> findAttempts(int paymentId){
        return attemptRepository.findByPaymentId(paymentId);
    }

    // Fake card network: a card ending in 0000 is always declined
    private boolean chargeCard(ScheduledPayment payment) {
        return !"0000".equals(payment.getCardLast4());
    }

    // When does a successful payment run next?
    private LocalDate nextDate(LocalDate from, Frequency frequency) {
        return switch (frequency) {
            case ONE_TIME -> null;                    // done, never again
            case WEEKLY -> from.plusWeeks(1);
            case TWICE_A_MONTH -> from.plusDays(15);
            case MONTHLY -> from.plusMonths(1);
        };
    }
}
