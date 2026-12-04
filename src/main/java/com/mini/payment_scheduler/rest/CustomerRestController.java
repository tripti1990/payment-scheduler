package com.mini.payment_scheduler.rest;

import com.mini.payment_scheduler.entity.Customer;
import com.mini.payment_scheduler.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {
    private final CustomerService customerService;
    public CustomerRestController(CustomerService customerService){
        this.customerService = customerService;
    }
    // GET /api/customers
    @GetMapping
    public List<Customer> findAll(){
        return customerService.findAll();
    }
    // GET /api/customers/2

    @GetMapping("/{id}")
    public Customer findById(@PathVariable int id){
        return customerService.findById(id);
    }
    // POST /api/customers  (JSON body)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@Valid @RequestBody Customer customer){
        return customerService.create(customer);

    }
}
