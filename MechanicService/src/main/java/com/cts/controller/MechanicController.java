package com.cts.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.dto.MechanicCenterUpdateDTO;
import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicVerificationUpdateDTO;
import com.cts.service.MechanicService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/mechanic")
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
    public ResponseEntity<?> getMechanic(@Valid @RequestHeader("X-User-Id") int authId,
                                         @RequestHeader("X-Role") String role) {
        if ("MECHANIC".equals(role)) {
            return ResponseEntity.ok(mechanicService.getMechanicByAuthId(authId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
    
    @PatchMapping("/center")
    public ResponseEntity<?> updateMechanicCenter(@Valid @RequestBody MechanicCenterUpdateDTO request,
                                                  @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(
                mechanicService.updateCenterIdByAuthId(request.getMechanicAuthId(), request.getCenterId(),request.getStatus())
            );
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
    
    @PatchMapping("/verify")
    public ResponseEntity<?> updateVerificationStatus(@Valid @RequestBody MechanicVerificationUpdateDTO request,
                                                      @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(
                mechanicService.updateVerificationStatus(request.getMechanicAuthId(), request.getIsVerified())
            );
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
    @GetMapping("/all")
    public ResponseEntity<?> getAllMechanics(@RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(mechanicService.getAllMechanic());
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
}

