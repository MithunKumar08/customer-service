package com.mithun.customer.service;

import com.mithun.customer.entity.CustomerDto;
import com.mithun.customer.entity.CustomerEntity;
import com.mithun.customer.repo.CustomerRepo;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {
    @Autowired
    CustomerRepo customerRepo;

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    ModelMapper modelMapper;

    public ResponseEntity<String> registerCustomer(@Valid CustomerDto customer) {
        try{
            CustomerEntity customerDetails = modelMapper.map(customer,CustomerEntity.class);
            customerRepo.save(customerDetails);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return new ResponseEntity<>("Registration done Successfully", HttpStatus.CREATED);
    }

    public ResponseEntity<List<CustomerDto>> getAllCustomerDetails() {
        List<CustomerEntity> customerDetails = customerRepo.findAll();
        List<CustomerDto> customerDtos = customerDetails.stream()
                .map(customer -> modelMapper.map(customer,CustomerDto.class))
                .collect(Collectors.toList());
        return new ResponseEntity<>(customerDtos,HttpStatus.OK);
    }

    public ResponseEntity<CustomerDto> updateCustomerDetails(long customerId, CustomerDto customer) {
        Optional<CustomerEntity> customerDetail = customerRepo.findById(customerId);
        if (customerDetail.isPresent()){
            CustomerEntity existingCustomer = customerDetail.get();
            existingCustomer.setCustomerName(customer.getCustomerName());
            existingCustomer.setEmail(customer.getEmail());
            existingCustomer.setPhoneNo(customer.getPhoneNo());
            existingCustomer.setDOB(customer.getDOB());
            existingCustomer.setAddress(customer.getAddress());

            customerRepo.save(existingCustomer);

            CustomerDto customerDto = modelMapper.map(existingCustomer,CustomerDto.class);
            return new ResponseEntity<>(customerDto,HttpStatus.OK);
        }else return new ResponseEntity<>(HttpStatus.NOT_FOUND);


    }

    public ResponseEntity<String> deleteCustomer(long customerId) {
        Optional<CustomerEntity> customer = customerRepo.findById(customerId);
        if(customer.isPresent()){
            CustomerEntity customerDetail = customer.get();
            customerRepo.delete(customerDetail);
            return new ResponseEntity<>("Customer Data Deleted Successfully",HttpStatus.OK);
        }else return new ResponseEntity<>("Customer Details Not Found for this Id: "+ customerId,HttpStatus.NOT_FOUND);
    }

    public ResponseEntity<String> createBankAccount(@Valid CustomerDto customer) {
        if (customer != null && customer.getCustomerId() != null) {
            Optional<CustomerEntity> customerDetails = customerRepo.findById(customer.getCustomerId());


            if (customerDetails.isPresent()) {
                try {
                    if (customerDetails != null) {
                        restTemplate.exchange("http://localhost:8081/bank/createAccount", HttpMethod.POST, new HttpEntity<>(customer), String.class);
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else return new ResponseEntity<>("Customer Details Not Found. Please Register", HttpStatus.NOT_FOUND);

            return new ResponseEntity<>("Account2 Created Successfully", HttpStatus.CREATED);
        }else {
            return new ResponseEntity<>("Please provide the valid Input", HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<CustomerDto> getCustomerById(Long customerId) {
        try{
        Optional<CustomerEntity> customer = customerRepo.findById(customerId);
            if(customer.isPresent()){
                CustomerEntity existingCustomer = customer.get();
                CustomerDto customerData = modelMapper.map(existingCustomer,CustomerDto.class);
                return new ResponseEntity<>(customerData,HttpStatus.OK);
            }else {return new ResponseEntity<>(HttpStatus.NOT_FOUND);}
        }catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
