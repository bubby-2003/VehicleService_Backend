package com.cts.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.cts.config.JwtUtil;
import com.cts.dto.AuthRequestDTO;
import com.cts.dto.AuthResponseDTO;
import com.cts.dto.LoginDTO;
import com.cts.dto.LoginResponseDTO;
import com.cts.entity.Auth;
import com.cts.enums.Status;
import com.cts.exception.InvalidCredentialsException;
import com.cts.exception.RegistrationFailedException;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.AuthRepository;
import com.cts.service.AuthService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final AuthRepository authRepository;
	private final ModelMapper modelMapper;
	private final JwtUtil jwtUtil;
	private final PasswordEncoder passwordEncoder;

	@Override
	public List<AuthResponseDTO> getAll() {
		return authRepository.findAll().stream().map(auth -> modelMapper.map(auth, AuthResponseDTO.class))
				.collect(Collectors.toList());
	}

	@Override
	public AuthResponseDTO getById(int id) {
		Auth auth = authRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Auth not found with Id: " + id));
		return modelMapper.map(auth, AuthResponseDTO.class);
	}

	@Override
	public String create(AuthRequestDTO authDto) {

	    if (authDto.getRole().name().equalsIgnoreCase("ADMIN")) {
	        throw new RegistrationFailedException("Admin registration is not allowed.");
	    }

	    if (authRepository.findByEmail(authDto.getEmail()).isPresent()) {
	        throw new RegistrationFailedException("Email already exists.");
	    }

	    Auth auth = modelMapper.map(authDto, Auth.class);
	    auth.setPassword(passwordEncoder.encode(authDto.getPassword()));
	    auth.setRole(authDto.getRole());
	    auth.setStatus(Status.ACTIVE);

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
	            .orElseThrow(() -> new ResourceNotFoundException("Auth not found with Email: " + loginDTO.getEmail()));

	    if (!passwordEncoder.matches(loginDTO.getPassword(), auth.getPassword())) {
	        throw new InvalidCredentialsException("Invalid credentials");
	    }
	    if(auth.getStatus().equals(Status.INACTIVE)) {
	    	throw new ResourceNotFoundException("Member is in InActive Mode Cannot able to Login");
	    }
	    String token = jwtUtil.generateToken(auth);
	    return new LoginResponseDTO(token, auth.getRole().name());
	}

	@Override
	public AuthResponseDTO updateUserStatus(int id, Status status) {
		Auth existing = authRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Auth not found with Id: " + id));

		existing.setStatus(status);
		Auth updated = authRepository.save(existing);
		return modelMapper.map(updated, AuthResponseDTO.class);
	}
}