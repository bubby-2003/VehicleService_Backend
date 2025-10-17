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

    @Operation(
        summary = "Create a new mechanic",
        description = "Registers a new mechanic with details such as name, email, specialization, and availability"
    )
    @PostMapping
    public ResponseEntity<MechanicResponseDTO> createMechanic(@RequestBody @Valid MechanicRequestDTO mechanicDto) {
        MechanicResponseDTO response = mechanicService.createMechanic(mechanicDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(
        summary = "Update mechanic details",
        description = "Updates an existing mechanic’s information using their ID as the identifier"
    )
    @PutMapping("/{id}")
    public ResponseEntity<MechanicResponseDTO> updateMechanic(@PathVariable int id, @RequestBody @Valid MechanicRequestDTO mechanicDto) {
        MechanicResponseDTO response = mechanicService.updateMechanic(id, mechanicDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Operation(
        summary = "Get mechanic by ID",
        description = "Fetches mechanic details using their ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<MechanicResponseDTO> getMechanic(@PathVariable int id) {
        MechanicResponseDTO response = mechanicService.getMechanicById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
