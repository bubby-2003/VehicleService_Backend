package com.cts.circuitbreaker;

import org.springframework.stereotype.Service;

import com.cts.entity.Mechanic;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.MechanicRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CircuitBreakerConfig {
	
	private final MechanicRepository mechanicRepository;
	
	@CircuitBreaker(name = "MechanicService", fallbackMethod = "fallbackMechanicByAuthId")
    public Mechanic getMechanicByAuthId(int authId) {
        return mechanicRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found for authId: " + authId));
    }

    public Mechanic fallbackMechanicByAuthId(int authId, Throwable t) {
        throw new ResourceNotFoundException("Mechanic service temporarily unavailable for authId: " + authId);
    }

    public boolean mechanicExistsByAuthId(int authId) {
        return mechanicRepository.findByAuthId(authId).isPresent();
    }

}
