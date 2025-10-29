package com.cts.service.impl;

import com.cts.config.JwtUtil;
import com.cts.dto.*;
import com.cts.entity.Auth;
import com.cts.enums.AuthRole;
import com.cts.exception.MissingFieldException;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.AuthRepository;
import com.cts.service.AuthService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthRepository authRepository;
    private final ModelMapper modelMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<AuthResponseDTO> getAll() {
        return authRepository.findAll().stream()
                .map(auth -> modelMapper.map(auth, AuthResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public AuthResponseDTO getById(int id) {
        Auth auth = authRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auth not found with Id: " + id));
        return modelMapper.map(auth, AuthResponseDTO.class);
    }

    @Override
    public AuthResponseDTO getByEmail(String email) {
        Auth auth = authRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Auth not found with Email: " + email));
        return modelMapper.map(auth, AuthResponseDTO.class);
    }

    @Override
    public String create(AuthRequestDTO authDto) {
        if (authDto.getRole() == AuthRole.ADMIN) {
            throw new MissingFieldException("Admin role is not allowed to self-register");
        }
        if (authRepository.findByEmail(authDto.getEmail()).isPresent()) {
            throw new ResourceNotFoundException("Email already exists");
        }

        Auth auth = modelMapper.map(authDto, Auth.class);
        auth.setPassword(passwordEncoder.encode(authDto.getPassword()));
        auth.setRole(authDto.getRole());

        authRepository.save(auth);
        return "Registered successfully";
    }

    @Override
    public AuthResponseDTO update(int id, AuthRequestDTO authDto) {
        Auth existing = authRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auth not found with Id: " + id));

        if (authDto.getPassword() != null && !authDto.getPassword().trim().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(authDto.getPassword()));
        }

        Auth updated = authRepository.save(existing);
        return modelMapper.map(updated, AuthResponseDTO.class);
    }

    @Override
    public void delete(int id) {
        Auth existing = authRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auth not found with Id: " + id));
        authRepository.delete(existing);
    }

    @Override
    public LoginResponseDTO login(LoginDTO loginDTO) {
        Auth auth = authRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(loginDTO.getPassword(), auth.getPassword())) {
            throw new MissingFieldException("Invalid password");
        }

        String token = jwtUtil.generateToken(auth);
        return new LoginResponseDTO(token, auth.getRole().name());
    }
}