package com.cts.client;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.cts.pojos.ServiceCenter;

@FeignClient(name = "com.cts.client")
public interface ServiceCenterClient {

	@GetMapping("/{id}")
    public Optional<ServiceCenter> getCenterById(@PathVariable int id);
}
