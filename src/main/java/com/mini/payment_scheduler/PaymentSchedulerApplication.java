package com.mini.payment_scheduler;

import com.mini.payment_scheduler.entity.*;
import com.mini.payment_scheduler.exception.NotFoundException;
import com.mini.payment_scheduler.repository.CustomerRepository;
import com.mini.payment_scheduler.repository.ScheduledPaymentRepository;
import com.mini.payment_scheduler.service.PaymentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.converter.json.GsonBuilderUtils;
import org.springframework.scheduling.annotation.EnableScheduling;


import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootApplication
@EnableScheduling
public class PaymentSchedulerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentSchedulerApplication.class, args);
//	}
//
//
//	//TEMPORARY  test data: remove after one run
//	@Bean
//	//public CommandLineRunner testData(CustomerRepository customerRepository, ScheduledPaymentRepository scheduledPaymentRepository) {
//	public CommandLineRunner testService(PaymentService paymentService){
//		return runner -> {
//			Customer mini = new Customer("Tripti", "Sharma","sharma@test.com","8546591234");
//			customerRepository.save(mini);
//		ScheduledPayment payment = new ScheduledPayment(mini,new BigDecimal("150.00"),"6548", Channel.ONLINE, CreatedBy.SELF, Frequency.MONTHLY, LocalDate.of(2026,12,16),
//					LocalDate.of(2026,12,20));
//		scheduledPaymentRepository.save(payment);
//			System.out.println("Saved: " + payment);
//
//
//
//			// on time: scheduled dec 18, due date 15- fee 0
//
//			ScheduledPayment onTime = new ScheduledPayment(null, new BigDecimal("80.00"), "1111",
//					Channel.ONLINE, CreatedBy.SELF, Frequency.ONE_TIME,
//					LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 10));
//			//late: scheduled dec 18, due dec 15 - fee 25
//			ScheduledPayment late = new ScheduledPayment(null, new BigDecimal("80.00"), "2222", Channel.ONLINE, CreatedBy.SELF,
//					Frequency.ONE_TIME, LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 18));
//			ScheduledPayment saved1 = paymentService.create(2, onTime);
//			ScheduledPayment saved2 = paymentService.create(2, late);
//			System.out.println("---> ON TIME FEE: " + saved1.getLateFee());
//			System.out.println("----> LATE FEE: " + saved2.getLateFee());
//			ScheduledPayment cancelled = paymentService.cancel(saved1.getId());
//			System.out.println(">>>>> CANCELLED status: " + cancelled.getPaymentStatus());
//			try {
//				paymentService.findByCustomer(99);
//			} catch (NotFoundException e) {
//				System.out.println(">>>>>>> NOT FOUND works: " + e.getMessage());
//			}
//		};
//
//
	}
}