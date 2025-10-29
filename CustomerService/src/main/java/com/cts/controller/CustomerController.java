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

import com.cts.client.AuthClient;
import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.VehicleRequestDTO;
import com.cts.pojos.Auth;
import com.cts.service.CustomerService;
import com.cts.service.VehicleService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "APIs for managing user profiles and their vehicles")
@AllArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final AuthClient authClient;

    @PostMapping
    public ResponseEntity<?> createProfile(@RequestBody @Valid CustomerRequestDTO userDto,
                                           @RequestHeader(value = "X-Role", defaultValue = "") String role,
                                           @RequestHeader(value = "X-Email", defaultValue = "") String email) {
        if ("USER".equals(role)) {
            if (!userDto.getEmail().equalsIgnoreCase(email)) {
                return ResponseEntity.status(403).body("Users can only create their own profile.");
            }
        } else if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Access denied.");
        }

        return ResponseEntity.ok(customerService.createProfile(userDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfile(@PathVariable int id,
                                           @RequestBody @Valid CustomerRequestDTO userDto,
                                           @RequestHeader(value = "X-Role", defaultValue = "") String role,
                                           @RequestHeader(value = "X-Email", defaultValue = "") String email) {
        if ("USER".equals(role)) {
            Auth auth = authClient.getByUserEmail(email);
            if (auth == null || auth.getId() != id) {
                return ResponseEntity.status(403).body("Users can only update their own profile.");
            }
        } else if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Access denied.");
        }

        return ResponseEntity.ok(customerService.updateProfile(id, userDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> viewProfile(@PathVariable int id,
                                         @RequestHeader(value = "X-Role", defaultValue = "") String role,
                                         @RequestHeader(value = "X-Email", defaultValue = "") String email) {
        if ("USER".equals(role)) {
            Auth auth = authClient.getByUserEmail(email);
            if (auth == null || auth.getId() != id) {
                return ResponseEntity.status(403).body("Users can only view their own profile.");
            }
        } else if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Access denied.");
        }

        return ResponseEntity.ok(customerService.viewProfile(id));
    }

    @PostMapping("/{id}/vehicle")
    public ResponseEntity<?> registerVehicle(@RequestBody @Valid VehicleRequestDTO vehicleDto,
                                             @PathVariable int id,
                                             @RequestHeader(value = "X-Role", defaultValue = "") String role,
                                             @RequestHeader(value = "X-Email", defaultValue = "") String email) {
        if ("USER".equals(role)) {
            if (!vehicleDto.getEmail().equalsIgnoreCase(email)) {
                return ResponseEntity.status(403).body("Users can only register vehicles under their own profile.");
            }
        } else if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Access denied.");
        }

        return ResponseEntity.ok(vehicleService.registerVehicle(vehicleDto, id));
    }

    @PutMapping("/{customerId}/vehicle/{id}")
    public ResponseEntity<?> updateVehicle(@PathVariable int customerId,
                                           @PathVariable Integer id,
                                           @RequestBody @Valid VehicleRequestDTO vehicleDto,
                                           @RequestHeader(value = "X-Role", defaultValue = "") String role,
                                           @RequestHeader(value = "X-Email", defaultValue = "") String email) {
        if ("USER".equals(role)) {
            if (!vehicleDto.getEmail().equalsIgnoreCase(email)) {
                return ResponseEntity.status(403).body("Users can only update their own vehicle.");
            }
        } else if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Access denied.");
        }

        return ResponseEntity.ok(vehicleService.updateVehicle(customerId, id, vehicleDto));
    }

    @GetMapping("/{customerId}/vehicle/{id}")
    public ResponseEntity<?> viewVehicle(@PathVariable int customerId,
                                         @PathVariable Integer id,
                                         @RequestHeader(value = "X-Role", defaultValue = "") String role,
                                         @RequestHeader(value = "X-Email", defaultValue = "") String email) {
        if ("USER".equals(role)) {
            Auth auth = authClient.getByUserEmail(email);
            if (auth == null || auth.getId() != customerId) {
                return ResponseEntity.status(403).body("Users can only view their own vehicle.");
            }
        } else if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Access denied.");
        }

        return ResponseEntity.ok(vehicleService.viewVehicle(customerId, id));
    }

    @GetMapping("/{id}/vehicle")
    public ResponseEntity<?> getAllVehicles(@PathVariable int id,
                                            @RequestHeader(value = "X-Role", defaultValue = "") String role,
                                            @RequestHeader(value = "X-Email", defaultValue = "") String email) {
        if ("USER".equals(role)) {
            Auth auth = authClient.getByUserEmail(email);
            if (auth == null || auth.getId() != id) {
                return ResponseEntity.status(403).body("Users can only view their own vehicles.");
            }
        } else if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Access denied.");
        }

        return ResponseEntity.ok(vehicleService.getAllVehiclesById(id));
    }
}


