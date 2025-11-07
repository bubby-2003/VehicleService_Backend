package com.cts.service.impl;

import com.cts.config.JwtUtil;
import com.cts.dto.*;
import com.cts.entity.Auth;
import com.cts.enums.AuthRole;
import com.cts.enums.Status;
import com.cts.exception.*;
import com.cts.repository.AuthRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

    @Mock private AuthRepository authRepository;
    @Mock private ModelMapper modelMapper;
    @Mock private JwtUtil jwtUtil;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAll() {
        Auth auth = new Auth();
        AuthResponseDTO dto = new AuthResponseDTO();

        when(authRepository.findAll()).thenReturn(List.of(auth));
        when(modelMapper.map(auth, AuthResponseDTO.class)).thenReturn(dto);

        List<AuthResponseDTO> result = authService.getAll();

        assertEquals(1, result.size());
        verify(authRepository).findAll();
    }

    @Test
    void testGetByIdSuccess() {
        Auth auth = new Auth();
        AuthResponseDTO dto = new AuthResponseDTO();

        when(authRepository.findById(1)).thenReturn(Optional.of(auth));
        when(modelMapper.map(auth, AuthResponseDTO.class)).thenReturn(dto);

        AuthResponseDTO result = authService.getById(1);

        assertNotNull(result);
    }

    @Test
    void testGetByIdNotFound() {
        when(authRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.getById(1));
    }

    @Test
    void testCreateSuccess() {
        AuthRequestDTO dto = new AuthRequestDTO();
        dto.setEmail("test@example.com");
        dto.setPassword("pass");
        dto.setRole(AuthRole.USER);

        Auth auth = new Auth();

        when(authRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(modelMapper.map(dto, Auth.class)).thenReturn(auth);
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPass");

        String result = authService.create(dto);

        assertEquals("Registered successfully", result);
        verify(authRepository).save(auth);
    }

    @Test
    void testCreateAdminRoleThrowsException() {
        AuthRequestDTO dto = new AuthRequestDTO();
        dto.setRole(AuthRole.ADMIN);

        assertThrows(RegistrationFailedException.class, () -> authService.create(dto));
    }

    @Test
    void testCreateEmailExistsThrowsException() {
        AuthRequestDTO dto = new AuthRequestDTO();
        dto.setEmail("test@example.com");
        dto.setRole(AuthRole.USER);

        when(authRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(new Auth()));

        assertThrows(RegistrationFailedException.class, () -> authService.create(dto));
    }

    @Test
    void testUpdateSuccess() {
        AuthRequestDTO dto = new AuthRequestDTO();
        dto.setPassword("newpass");

        Auth existing = new Auth();
        Auth updated = new Auth();
        AuthResponseDTO responseDTO = new AuthResponseDTO();

        when(authRepository.findById(1)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPass");
        when(authRepository.save(existing)).thenReturn(updated);
        when(modelMapper.map(updated, AuthResponseDTO.class)).thenReturn(responseDTO);

        AuthResponseDTO result = authService.update(1, dto);

        assertNotNull(result);
    }

    @Test
    void testUpdateNotFound() {
        AuthRequestDTO dto = new AuthRequestDTO();
        when(authRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.update(1, dto));
    }

    @Test
    void testDeleteSuccess() {
        Auth auth = new Auth();
        when(authRepository.findById(1)).thenReturn(Optional.of(auth));

        authService.delete(1);

        verify(authRepository).delete(auth);
    }

    @Test
    void testDeleteNotFound() {
        when(authRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.delete(1));
    }

    @Test
    void testLoginSuccess() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("test@example.com");
        dto.setPassword("pass");

        Auth auth = new Auth();
        auth.setPassword("encodedPass");
        auth.setRole(AuthRole.USER);
        auth.setStatus(Status.ACTIVE);

        when(authRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches(dto.getPassword(), auth.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(auth)).thenReturn("mocked-token");

        LoginResponseDTO response = authService.login(dto);

        assertEquals("mocked-token", response.getAccessToken());
        assertEquals("USER", response.getRole());
    }

    @Test
    void testLoginEmailNotFound() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("unknown@example.com");

        when(authRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.login(dto));
    }

    @Test
    void testLoginInvalidPassword() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("test@example.com");
        dto.setPassword("wrongpass");

        Auth auth = new Auth();
        auth.setPassword("encodedPass");

        when(authRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches(dto.getPassword(), auth.getPassword())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(dto));
    }
}