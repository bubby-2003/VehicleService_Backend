package com.cts.circuitbreaker;

import org.springframework.stereotype.Service;

import com.cts.entity.ServiceCenter;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.ServiceCenterRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CircuitBreakerConfig {
	
	private final ServiceCenterRepository centerRepository;

    @CircuitBreaker(name = "ServiceCenterService", fallbackMethod = "fallbackServiceCenterById")
    public ServiceCenter getServiceCenterById(int id) {
        return centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with Id: " + id));
    }

    public ServiceCenter fallbackServiceCenterById(int id, Throwable t) {
        throw new ResourceNotFoundException("Service Center service temporarily unavailable for Id: " + id);
    }

}
