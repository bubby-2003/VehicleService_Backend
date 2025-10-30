package com.cts.client;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.cts.pojos.Mechanic;

@FeignClient(name = "MechanicService")
public interface MechanicClient {
	
	@GetMapping("/{id}")
	public Optional<Mechanic> getMechanic(@PathVariable int id);

}
