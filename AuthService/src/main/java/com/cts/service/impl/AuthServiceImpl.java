package com.cts.service.impl;
 
import java.util.List;
import java.util.stream.Collectors;
 
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.dto.AuthRequestDTO;
import com.cts.dto.AuthResponseDTO;
import com.cts.dto.LoginDTO;
import com.cts.dto.LoginResponseDTO;
import com.cts.entity.Auth;
import com.cts.enums.AuthRole;
import com.cts.exception.MissingFieldException;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.AuthRepository;
import com.cts.service.AuthService;
import lombok.AllArgsConstructor;
 
@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
	
    private AuthRepository authRepository;
    private ModelMapper modelMapper;
    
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
    public String create(AuthRequestDTO authDto) {
        AuthRole role = authDto.getRole();
 
        if (role == AuthRole.ADMIN) {
            throw new MissingFieldException("Registration failed: Admin role is not allowed to self-register");
        }
        if (authRepository.findByEmail(authDto.getEmail()).isPresent()) {
            throw new ResourceNotFoundException("Registration failed: Email already exists");
        }
 
        Auth auth = modelMapper.map(authDto, Auth.class);
        auth.setPassword(authDto.getPassword());
        auth.setRole(role);
 
        authRepository.save(auth);
        return "Registered successfully";
    }
 
    @Override
    public AuthResponseDTO update(int id, AuthRequestDTO authDto) {
    	Auth existing = authRepository.findById(id)
    			.orElseThrow(() -> new ResourceNotFoundException("Auth not found with Id: " + id));
    	
    	if (authDto.getPassword() != null && !authDto.getPassword().trim().isEmpty()) {
    		existing.setPassword(authDto.getPassword());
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
 
//        String jwt = jwtUtil.generateToken(auth.getId(), auth.getEmail(), auth.getRole().name());
 
        LoginResponseDTO loginResponse = new LoginResponseDTO();
        loginResponse.setAccessToken("jwt-token");
        loginResponse.setRole(auth.getRole().name());
 
 
        return loginResponse;
    }


	@Override
	public AuthResponseDTO getByEmail(String email) {
		// TODO Auto-generated method stub
		Auth auth= authRepository.findByEmail(email).orElseThrow(
				()->new ResourceNotFoundException("Auth not found with Email: " + email)
				);
		return modelMapper.map(auth, AuthResponseDTO.class);
				
	}
	
}
 
 