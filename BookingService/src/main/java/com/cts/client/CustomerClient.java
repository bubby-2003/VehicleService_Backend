package com.cts.client;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.cts.pojos.Customer;
import com.cts.pojos.Vehicles;


@FeignClient(name = "CustomerService")
public interface CustomerClient {
	
	@GetMapping("/app2/api/users/{id}")
    public Optional<Customer> getById(@PathVariable int id);

	@GetMapping("/{customerId}/vehicle/{id}")
    public Optional<Vehicles> getVehicleById(@PathVariable int customerId, @PathVariable int id);
}
