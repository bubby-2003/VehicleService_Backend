package com.cts.circuitbreaker;

import org.springframework.stereotype.Service;

import com.cts.client.CustomerClient;
import com.cts.client.ServiceCenterClient;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.Customer;
import com.cts.pojos.ServiceCenter;
import com.cts.pojos.ServiceTypeInfoDTO;
import com.cts.pojos.Vehicles;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CircuitBreakerConfig {
	
	private final CustomerClient customerClient;
    private final ServiceCenterClient centerClient;
	
    @CircuitBreaker(name = "CustomerService", fallbackMethod = "fallbackCustomer")
    public Customer getCustomerProfile(String role, int authId) {
        return customerClient.viewProfile(role, authId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + authId));
    }

    @CircuitBreaker(name = "CustomerService", fallbackMethod = "fallbackVehicle")
    public Vehicles getVehicleById(int vehicleId, String role, int authId) {
        return customerClient.getVehicleById(vehicleId, authId, role)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));
    }

    @CircuitBreaker(name = "ServiceCenterService", fallbackMethod = "fallbackServiceCenter")
    public ServiceCenter getServiceCenterById(int centerId, String role) {
        return centerClient.getCenterById(centerId, role)
                .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with ID: " + centerId));
    }
    
    
    public Customer fallbackCustomer(String role, int authId, Throwable t) {
        throw new ResourceNotFoundException("Customer service unavailable for ID: " + authId);
    }

    public Vehicles fallbackVehicle(int vehicleId, String role, int authId, Throwable t) {
        throw new ResourceNotFoundException("Vehicle service unavailable for ID: " + vehicleId);
    }

    public ServiceCenter fallbackServiceCenter(int centerId, String role, Throwable t) {
        throw new ResourceNotFoundException("Service center service unavailable for ID: " + centerId);
    }
    
    @CircuitBreaker(name = "ServiceCenterService", fallbackMethod = "fallbackServiceTypeInfo")
    public ServiceTypeInfoDTO getServiceTypeInfo(int centerId, int typeId, String role) {
        return centerClient.getServiceTypeInfo(centerId, typeId, role)
            .orElseThrow(() -> new ResourceNotFoundException("Service Type not found with ID: " + typeId + " for Center ID: " + centerId));
    }

    public ServiceTypeInfoDTO fallbackServiceTypeInfo(int centerId, int typeId, String role, Throwable t) {
        throw new ResourceNotFoundException("Service Type service unavailable for Center ID: " + centerId + ", Type ID: " + typeId);
    }

}
