package com.cts.circuitbreaker;

import org.springframework.stereotype.Service;

import com.cts.entity.Auth;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.AuthRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CircuitBreakerConfig {
	
	private final AuthRepository authRepository;
	
	@CircuitBreaker(name = "AuthService", fallbackMethod = "getByIdFallback")
    public Auth getAuthById(int id) {
        return authRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auth not found with Id: " + id));
    }

    @CircuitBreaker(name = "AuthService", fallbackMethod = "getByEmailFallback")
    public Auth getAuthByEmail(String email) {
        return authRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Auth not found with Email: " + email));
    }

    public Auth getByIdFallback(int id, Throwable t) {
        throw new ResourceNotFoundException("Auth service temporarily unavailable for Id: " + id);
    }

    public Auth getByEmailFallback(String email, Throwable t) {
        throw new ResourceNotFoundException("Auth service temporarily unavailable for Email: " + email);
    }

}
