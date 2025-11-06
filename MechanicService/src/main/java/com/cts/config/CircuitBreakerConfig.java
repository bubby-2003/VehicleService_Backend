package com.cts.config;

import org.springframework.stereotype.Service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;

import com.cts.client.ServiceCenterClient;
import com.cts.pojos.ServiceCenter;

@Service
@AllArgsConstructor
public class CircuitBreakerConfig {

    private final ServiceCenterClient centerClient;

    @CircuitBreaker(name = "ServiceCenterService", fallbackMethod = "fallbackMechanicCenter")
    public ServiceCenter getMechanicCenterById(int centerId, String role) {
        return centerClient.getCenterById(centerId, role);
    }

    public ServiceCenter fallbackMechanicCenter(int centerId, String role, Throwable t) {
        ServiceCenter fallback = new ServiceCenter();
        fallback.setName("Unknown");
        return fallback;
    }
}