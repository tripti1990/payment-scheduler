package com.mini.payment_scheduler.service;

import com.mini.payment_scheduler.entity.Customer;
import com.mini.payment_scheduler.exception.NotFoundException;
import com.mini.payment_scheduler.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository =customerRepository;
    }
    public List<Customer> findAll(){
        return customerRepository.findAll();
    }
    public Customer findById(int id){
                return customerRepository.findById(id).
                orElseThrow(()-> new NotFoundException("Customer Id " + id + " not found"));
    }
    @Transactional
    public Customer create(Customer customer){
        customer.setId(0);
        return customerRepository.save(customer);
    }
}
