package com.mini.payment_scheduler.rest;

import com.mini.payment_scheduler.entity.BatchRun;
import com.mini.payment_scheduler.entity.PaymentAttempt;
import com.mini.payment_scheduler.service.BatchService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BatchRestController {
    private final BatchService batchService;

    public BatchRestController(BatchService batchService) {
        this.batchService = batchService;
    }
    // POST /api/batch/run                    → runs for today
    // POST /api/batch/run?date=2026-12-10    → runs for a chosen date (testing)
    @PostMapping("batch/run")
    public BatchRun run(@RequestParam(required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate date){
        return batchService.runBatch(date !=null ? date:LocalDate.now());
    }
    // GET /api/payments/5/attempts   → every try for one payment
    @GetMapping("/payments/{id}/attempts")
    public List<AttemptResponse> attempts(@PathVariable int id){
        return batchService.findAttempts(id).stream()
                .map(a->AttemptResponse.from(a))
                .toList();
    }

}
