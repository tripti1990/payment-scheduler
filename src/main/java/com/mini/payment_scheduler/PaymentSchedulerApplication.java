package com.mini.payment_scheduler;

import com.mini.payment_scheduler.entity.*;
import com.mini.payment_scheduler.repository.CustomerRepository;
import com.mini.payment_scheduler.repository.ScheduledPaymentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootApplication
public class PaymentSchedulerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentSchedulerApplication.class, args);
	}
 //TEMPORARY  test data: remove after one run
//	@Bean
//	public CommandLineRunner testData(CustomerRepository customerRepository, ScheduledPaymentRepository scheduledPaymentRepository){
//		return runner->{
//			Customer mini = new Customer("Tripti", "Sharma","sharma@test.com","8546591234");
//			customerRepository.save(mini);
//			ScheduledPayment payment = new ScheduledPayment(mini,new BigDecimal("150.00"),"6548", Channel.ONLINE, CreatedBy.SELF, Frequency.MONTHLY, LocalDate.of(2026,12,16),
//					LocalDate.of(2026,12,20));
//		scheduledPaymentRepository.save(payment);
//			System.out.println("Saved: " + payment);
//
//		};
//	}
}


