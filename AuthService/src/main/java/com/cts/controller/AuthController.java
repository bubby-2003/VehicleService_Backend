package com.cts.controller;
 
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.dto.AuthRequestDTO;
import com.cts.dto.AuthResponseDTO;
import com.cts.dto.LoginDTO;
import com.cts.dto.LoginResponseDTO;
import com.cts.enums.Status;
import com.cts.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
 
@RestController
@Validated
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication Management", description = "Create Web APIs for Login and Register")
@AllArgsConstructor
public class AuthController {
 
    private AuthService authService;
 
    @Operation(summary = "Get all users", description = "Fetches a list of all registered Auth users")
    @GetMapping("/all")
    public ResponseEntity<List<AuthResponseDTO>> getAll() {
        List<AuthResponseDTO> authList = authService.getAll();
        return ResponseEntity.ok(authList);
    }
 
    @Operation(summary = "Get user by Id", description = "Fetches a single Auth user by their Id")
    @GetMapping("/{id}")
    public ResponseEntity<AuthResponseDTO> getByUserId(@PathVariable @Valid int  id) {
        AuthResponseDTO authDto = authService.getById(id);
        return ResponseEntity.ok(authDto);
    }
    
 
 
    @Operation(summary = "Register a new user", description = "Registers a new Auth user with email, password, and role")
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid AuthRequestDTO authDto) {
        String result = authService.create(authDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
 
    @Operation(summary = "Update user", description = "Updates an existing Auth user by email")
    @PutMapping("/{id}")
    public ResponseEntity<AuthResponseDTO> update(@PathVariable int id, @RequestBody @Valid AuthRequestDTO authDto) {
        AuthResponseDTO updatedDto = authService.update(id, authDto);
        return ResponseEntity.ok(updatedDto);
    }
 
    @Operation(summary = "Delete user", description = "Deletes an Auth user by email")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable @Valid int id) {
        authService.delete(id);
        return ResponseEntity.ok("Deleted successfully");
    }
 
    @Operation(summary = "Login user", description = "Authenticates a user with email and password")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginDTO loginDto) {
        LoginResponseDTO response = authService.login(loginDto);
        return ResponseEntity.ok(response);
    }
    @Operation(summary = "Update User Status", description = "Updates an existing Auth user status by email")
    @PatchMapping("/{id}")
    public ResponseEntity<AuthResponseDTO> updateUserStatus(@PathVariable int id, @RequestBody Status status) {
        AuthResponseDTO updatedDto = authService.updateUserStatus(id, status);
        return ResponseEntity.ok(updatedDto);
    }
    
}
 
 