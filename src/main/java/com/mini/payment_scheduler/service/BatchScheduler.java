package com.mini.payment_scheduler.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class BatchScheduler {
    private final BatchService batchService;

    public BatchScheduler(BatchService batchService) {
        this.batchService = batchService;
    }
    @Scheduled(cron = "0 0 2 * * *") //every night at 2 am
    public void nightlyRun(){
        batchService.runBatch(LocalDate.now());
    }
}
