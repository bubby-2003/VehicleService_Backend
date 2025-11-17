package com.cts.service.impl;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
 
import java.util.List;
import java.util.Optional;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
 
import com.cts.config.JwtUtil;
import com.cts.dto.AuthRequestDTO;
import com.cts.dto.AuthResponseDTO;
import com.cts.dto.LoginDTO;
import com.cts.dto.LoginResponseDTO;
import com.cts.entity.Auth;
import com.cts.enums.AuthRole;
import com.cts.enums.Status;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.AuthRepository;
 
import com.cts.exception.InvalidCredentialsException;
import com.cts.exception.RegistrationFailedException;
import com.cts.exception.ResourceNotFoundException;
 
class AuthServiceImplTest {
 
    @Mock
    private AuthRepository authRepository;
 
    @Mock
    private ModelMapper modelMapper;
 
    @Mock
    private JwtUtil jwtUtil;
 
    @Mock
    private PasswordEncoder passwordEncoder;
 
    @InjectMocks
    private AuthServiceImpl authService;
 
    private Auth auth;
    private AuthResponseDTO authResponseDTO;
 
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        auth = new Auth();
        auth.setId(1);
        auth.setEmail("user@example.com");
        auth.setPassword("encodedPass");
        auth.setRole(AuthRole.USER);
        auth.setStatus(Status.ACTIVE);
 
        authResponseDTO = new AuthResponseDTO
        		(1, "user@example.com", AuthRole.USER, Status.ACTIVE);
    }
 
  
    @Test
    void testGetAll() {
        when(authRepository.findAll()).thenReturn(List.of(auth));
        when(modelMapper.map(auth, AuthResponseDTO.class)).thenReturn(authResponseDTO);
 
        List<AuthResponseDTO> result = authService.getAll();
        assertEquals(1, result.size());
        assertEquals("user@example.com", result.get(0).getEmail());
    }
 

    @Test
    void testGetById_Success() {
        when(authRepository.findById(1)).thenReturn(Optional.of(auth));
        when(modelMapper.map(auth, AuthResponseDTO.class)).thenReturn(authResponseDTO);
 
        AuthResponseDTO result = authService.getById(1);
        assertEquals("user@example.com", result.getEmail());
    }
 
    
    @Test
    void testGetById_NotFound() {
        when(authRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> authService.getById(1));
    }
 

    @Test
    void testCreate_Success() {
        AuthRequestDTO request = new AuthRequestDTO("new@example.com", "pass123", AuthRole.USER);
        when(authRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(modelMapper.map(request, Auth.class)).thenReturn(auth);
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");
 
        String result = authService.create(request);
        assertEquals("Registered successfully", result);
        verify(authRepository).save(auth);
    }
 

    @Test
    void testCreate_AdminRole() {
        AuthRequestDTO request = new AuthRequestDTO("admin@example.com", "pass123", AuthRole.ADMIN);
        assertThrows(RegistrationFailedException.class, () -> authService.create(request));
    }
 
  
    @Test
    void testCreate_DuplicateEmail() {
        AuthRequestDTO request = new AuthRequestDTO("user@example.com", "pass123", AuthRole.USER);
        when(authRepository.findByEmail("user@example.com")).thenReturn(Optional.of(auth));
        assertThrows(RegistrationFailedException.class, () -> authService.create(request));
    }
 
    
    @Test
    void testUpdate_WithPassword() {
        AuthRequestDTO request = new AuthRequestDTO("updated@example.com", "newpass", AuthRole.USER);
        when(authRepository.findById(1)).thenReturn(Optional.of(auth));
        when(passwordEncoder.encode("newpass")).thenReturn("encodedNewPass");
        when(authRepository.save(auth)).thenReturn(auth);
        when(modelMapper.map(auth, AuthResponseDTO.class)).thenReturn(authResponseDTO);
 
        AuthResponseDTO result = authService.update(1, request);
        assertEquals("user@example.com", result.getEmail());
        verify(authRepository).save(auth);
    }
 
  
    @Test
    void testUpdate_WithoutPassword() {
        AuthRequestDTO request = new AuthRequestDTO("updated@example.com", "", AuthRole.USER);
        when(authRepository.findById(1)).thenReturn(Optional.of(auth));
        when(authRepository.save(auth)).thenReturn(auth);
        when(modelMapper.map(auth, AuthResponseDTO.class)).thenReturn(authResponseDTO);
 
        AuthResponseDTO result = authService.update(1, request);
        assertEquals("user@example.com", result.getEmail());
    }
 
  
    @Test
    void testUpdate_NotFound() {
        when(authRepository.findById(1)).thenReturn(Optional.empty());
        AuthRequestDTO request = new AuthRequestDTO("updated@example.com", "pass", AuthRole.USER);
        assertThrows(ResourceNotFoundException.class, () -> authService.update(1, request));
    }
 
    
    @Test
    void testDelete_Success() {
        when(authRepository.findById(1)).thenReturn(Optional.of(auth));
        doNothing().when(authRepository).delete(auth);
 
        authService.delete(1);
        verify(authRepository).delete(auth);
    }
 

    @Test
    void testDelete_NotFound() {
        when(authRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> authService.delete(1));
    }
 

    @Test
    void testLogin_Success() {
        LoginDTO loginDTO = new LoginDTO("user@example.com", "pass123");
        when(authRepository.findByEmail("user@example.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches("pass123", "encodedPass")).thenReturn(true);
        when(jwtUtil.generateToken(auth)).thenReturn("token123");
 
        LoginResponseDTO result = authService.login(loginDTO);
        assertEquals("token123", result.getAccessToken());
    }
 

    @Test
    void testLogin_EmailNotFound() {
        LoginDTO loginDTO = new LoginDTO("wrong@example.com", "pass123");
        when(authRepository.findByEmail("wrong@example.com")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> authService.login(loginDTO));
    }
 
    
    @Test
    void testLogin_WrongPassword() {
        LoginDTO loginDTO = new LoginDTO("user@example.com", "wrongpass");
        when(authRepository.findByEmail("user@example.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches("wrongpass", "encodedPass")).thenReturn(false);
        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginDTO));
    }
 

    @Test
    void testLogin_InactiveUser() {
        LoginDTO loginDTO = new LoginDTO("user@example.com", "pass123");
        auth.setStatus(Status.INACTIVE);
        when(authRepository.findByEmail("user@example.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches("pass123", "encodedPass")).thenReturn(true);
        assertThrows(ResourceNotFoundException.class, () -> authService.login(loginDTO));
    }
 
  
    @Test
    void testUpdateUserStatus_Success() {
        when(authRepository.findById(1)).thenReturn(Optional.of(auth));
        when(authRepository.save(auth)).thenReturn(auth);
        when(modelMapper.map(auth, AuthResponseDTO.class)).thenReturn(authResponseDTO);
 
        AuthResponseDTO result = authService.updateUserStatus(1, Status.INACTIVE);
        assertEquals(Status.ACTIVE, result.getStatus()); 
        verify(authRepository).save(auth);
    }
 
   
    @Test
    void testUpdateUserStatus_NotFound() {
        when(authRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> authService.updateUserStatus(1, Status.INACTIVE));
    }
}
 