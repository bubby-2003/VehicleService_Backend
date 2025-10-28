package com.cts.client;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.cts.pojos.Auth;


@FeignClient(name = "AuthService")
public interface AuthClient {
	
	@GetMapping("/app1/api/auth/{id}")
    public Optional<Auth> getByUserId(@PathVariable int  id);
	
	@GetMapping("/app1/api/auth")
    public Optional<Auth> getByUserEmail(@RequestParam String  email);
	

}


