package com.mithun.customer.controller;

import com.mithun.customer.entity.CustomerDto;
import com.mithun.customer.entity.CustomerEntity;
import com.mithun.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("customer")
public class CustomerController {

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    CustomerService customerService;

    @PostMapping("register")
    public ResponseEntity<String> registerCustomer(@RequestBody @Valid CustomerDto customer){
        return customerService.registerCustomer(customer);
    }

    @GetMapping("getAllCustomers")
    public ResponseEntity<List<CustomerDto>> getAllCustomerDetails(){
        return customerService.getAllCustomerDetails();
    }

    @PutMapping("updateCustomer/{customerId}")
    public ResponseEntity<CustomerDto> updateCustomer(@PathVariable int customerId, @RequestBody CustomerDto customer){
        return customerService.updateCustomerDetails(customerId,customer);
    }

    @DeleteMapping("delete/{customerId}")
    public ResponseEntity<String> deleteCustomer(@PathVariable long customerId){
        return customerService.deleteCustomer(customerId);
    }

    @GetMapping("getCustomer/{customerId}")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable Long customerId){
        return customerService.getCustomerById(customerId);
    }

    @PostMapping("createAccount")
    public ResponseEntity<String> createBankAccount(@RequestBody @Valid CustomerDto customer){
        return customerService.createBankAccount(customer);
    }

}
