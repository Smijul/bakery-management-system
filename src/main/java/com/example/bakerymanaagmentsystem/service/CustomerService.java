package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.dto.CustomerRequest;
import com.example.bakerymanaagmentsystem.dto.CustomerResponse;
import com.example.bakerymanaagmentsystem.model.Customer;
import com.example.bakerymanaagmentsystem.repo.CustomerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.security.PublicKey;
import java.util.List;

@Service
public class CustomerService {

    public final  CustomerRepository customerRepository;

    CustomerService(CustomerRepository customerRepository){
        this.customerRepository=customerRepository;
    }
    public CustomerResponse createCustomer(CustomerRequest request) {

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        Customer saved = customerRepository.save(customer);
        return  new CustomerResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getPhone(),
                saved.getAddress(),
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );

    }

    public List<CustomerResponse> getAllCustmers() {
        List<Customer> customers=customerRepository.findAll();
        return customers.stream()
                .map(c -> new CustomerResponse(
                        c.getId(),
                        c.getName(),
                        c.getEmail(),
                        c.getPhone(),
                        c.getAddress(),
                        c.getCreatedAt(),
                        c.getUpdatedAt()
                ))
                .toList();

    }

    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        Customer updated = customerRepository.save(customer);

        return new CustomerResponse(
                updated.getId(),
                updated.getName(),
                updated.getEmail(),
                updated.getPhone(),
                updated.getAddress(),
                updated.getCreatedAt(),
                updated.getUpdatedAt()
        );
    }

    public void deleteCustomer(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        customerRepository.delete(customer);
    }
}
