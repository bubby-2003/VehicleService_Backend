package com.cts.client;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.cts.pojos.Customer;
import com.cts.pojos.Vehicles;



@FeignClient(name = "CustomerService")
public interface CustomerClient {

    @GetMapping("/api/v1/customer")
    Optional<Customer> viewProfile(@RequestHeader("X-Role") String role,
                                   @RequestHeader("X-User-Id") int id);

    @GetMapping("/api/v1/customer/{customerId}")
    Optional<Customer> getByCustomerId(@RequestHeader("X-Role") String role,
                                         @PathVariable int customerId);
    
    @GetMapping("/api/v1/customer/vehicle/{vehicleId}")
    Optional<Vehicles> getVehicleById(@PathVariable int vehicleId,
							    		@RequestHeader("X-User-Id") int id,
							            @RequestHeader("X-Role") String role);
}

                        
