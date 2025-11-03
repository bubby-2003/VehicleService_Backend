package com.cts.circuitbreaker;

import org.springframework.stereotype.Service;

import com.cts.entity.Customer;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.CustomerRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CircuitBreakerConfig {
	
	private final CustomerRepository customerRepository;
	
	@CircuitBreaker(name = "CustomerService", fallbackMethod = "fallbackCustomerByAuthId")
    public Customer getCustomerByAuthId(int authId) {
        return customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Auth ID: " + authId));
    }

    public Customer fallbackCustomerByAuthId(int authId, Throwable t) {
        throw new ResourceNotFoundException("Customer service temporarily unavailable for Auth ID: " + authId);
    }

    public boolean customerExistsByAuthId(int authId) {
        return customerRepository.findByAuthId(authId).isPresent();
    }

}
