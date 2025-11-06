	package com.cts.controller;
	
	import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.VehicleRequestDTO;
import com.cts.service.CustomerService;
import com.cts.service.VehicleService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
	
	@RestController
	@RequestMapping("/api/v1/customer")
	@Tag(name = "User Management", description = "APIs for managing user profiles and their vehicles")
	@AllArgsConstructor
	public class CustomerController {
	
	    private final CustomerService customerService;
	    private final VehicleService vehicleService;
	
	    @PostMapping
	    public ResponseEntity<?> createProfile(@RequestBody @Valid CustomerRequestDTO userDto,
	                                           @RequestHeader("X-Role") String role,
	                                           @RequestHeader("X-User-Id") int id){
	        if ("USER".equals(role)) {
	        	return ResponseEntity.ok(customerService.createProfile(userDto, id));
	        } else  {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	
	        
	    }
	
	    @PutMapping
	    public ResponseEntity<?> updateProfile(
	                                           @RequestBody @Valid CustomerRequestDTO userDto,
	                                           @RequestHeader("X-Role") String role,
	                                           @RequestHeader("X-User-Id") int id) {
	        if ("USER".equals(role)) {
	        	return ResponseEntity.ok(customerService.updateProfileByAuthId(userDto,id));
	        } else {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	
	    }
	
	    @GetMapping
	    public ResponseEntity<?> viewProfile(@Valid
	                                         @RequestHeader("X-Role") String role,
	                                         @RequestHeader("X-User-Id") int id){
	         if ("USER".equals(role)) {
	        	 return ResponseEntity.ok(customerService.viewProfileByAuthId(id));

	        } else  {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	
	        	    }
	
	    @PostMapping("/vehicle")
	    public ResponseEntity<?> registerVehicle(@RequestBody @Valid VehicleRequestDTO vehicleDto,
	    										 @RequestHeader("X-User-Id") int id,
	                                             @RequestHeader("X-Role") String role) {
	        if ("USER".equals(role)) {
	        	return ResponseEntity.ok(vehicleService.registerVehicle(vehicleDto, id));
	        } else {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	
	    }
	
	    @PutMapping("/vehicle/{vehicleId}")
	    public ResponseEntity<?> updateVehicle(
	                                           @PathVariable int vehicleId,
	                                           @RequestBody @Valid VehicleRequestDTO vehicleDto,
	                                           @RequestHeader("X-User-Id") int id,
	                                           @RequestHeader("X-Role") String role) {
	        if ("USER".equals(role)) {
	        	return ResponseEntity.ok(vehicleService.updateVehicle(id, vehicleId, vehicleDto));
	        } else {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	
	    }
	
	    @GetMapping("/vehicle/{vehicleId}")
	    public ResponseEntity<?> getByVehicleId(@Valid
	                                         @PathVariable int vehicleId,
	                                         @RequestHeader("X-User-Id") int id,
	                                         @RequestHeader("X-Role") String role) {
	        if ("USER".equals(role)) {
	        	return ResponseEntity.ok(vehicleService.viewVehicle(id, vehicleId));
	        } else {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	
	    }
	
	    @GetMapping("/vehicle")
	    public ResponseEntity<?> getAllVehicles(@Valid @RequestHeader("X-User-Id") int id,
	                                            @RequestHeader("X-Role") String role) {
	        if ("USER".equals(role)) {
	        	return ResponseEntity.ok(vehicleService.getAllVehiclesByAuthId(id));
	        	
	        } else{
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	
	    }
	    @GetMapping("/all")
	    public ResponseEntity<?> getAllCustomers(@RequestHeader("X-Role") String role) {
	        if ("ADMIN".equals(role)) {
	            return ResponseEntity.ok(customerService.getAllCustomers());
	        } else {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	    }
	    
		//for booking for getting user auth id
	    @GetMapping("/{customerId}")
	    public ResponseEntity<?> getByCustomerId(@Valid
	                                         @RequestHeader("X-Role") String role,
	                                         @PathVariable int customerId){
	         if ("USER".equals(role)) {
	        	 return ResponseEntity.ok(customerService.getByCustomerId(customerId));
 
	        } else  {
	            return ResponseEntity.status(403).body("Access denied.");
	        }
	     }
	}
