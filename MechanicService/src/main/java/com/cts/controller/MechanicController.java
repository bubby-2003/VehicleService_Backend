package com.cts.controller;

import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.service.MechanicService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/mechanic")
@Tag(name = "Mechanic Management", description = "Create Web APIs for Mechanic Operations")
@AllArgsConstructor
public class MechanicController {

    private final MechanicService mechanicService;

    @PostMapping
    public ResponseEntity<?> createMechanic(@RequestBody @Valid MechanicRequestDTO mechanicDto,
                                            @RequestHeader("X-User-Id") int authId,
                                            @RequestHeader("X-Role") String role) {
        if ("MECHANIC".equals(role)) {
            return ResponseEntity.ok(mechanicService.createMechanic(mechanicDto, authId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }

    @PutMapping
    public ResponseEntity<?> updateMechanic(@RequestBody @Valid MechanicRequestDTO mechanicDto,
                                            @RequestHeader("X-User-Id") int authId,
                                            @RequestHeader("X-Role") String role) {
        if ("MECHANIC".equals(role)) {
            return ResponseEntity.ok(mechanicService.updateMechanicByAuthId(authId, mechanicDto));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }

    @GetMapping
    public ResponseEntity<?> getMechanic(@RequestHeader("X-User-Id") int authId,
                                         @RequestHeader("X-Role") String role) {
        if ("MECHANIC".equals(role)) {
            return ResponseEntity.ok(mechanicService.getMechanicByAuthId(authId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
    @PatchMapping("/center")
    public ResponseEntity<?> updateCenterId(@RequestParam int centerId,
                                            @RequestHeader("X-User-Id") int authId,
                                            @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(mechanicService.updateCenterIdByAuthId(authId, centerId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }




}

