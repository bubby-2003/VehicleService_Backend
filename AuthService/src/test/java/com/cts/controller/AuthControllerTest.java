package com.cts.controller;
 
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
 
import java.util.List;
 
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.context.annotation.Import;

import org.springframework.http.MediaType;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.test.web.servlet.MockMvc;
 
import com.cts.dto.AuthRequestDTO;

import com.cts.dto.AuthResponseDTO;

import com.cts.dto.LoginDTO;

import com.cts.dto.LoginResponseDTO;

import com.cts.enums.AuthRole;
import com.cts.enums.Status;
import com.cts.exception.GlobalExceptionHandler;

import com.cts.exception.InvalidCredentialsException;

import com.cts.exception.RegistrationFailedException;

import com.cts.service.AuthService;

import com.fasterxml.jackson.databind.ObjectMapper;
 
@Import(GlobalExceptionHandler.class)

@AutoConfigureMockMvc(addFilters = false)

@WebMvcTest(AuthController.class)

public class AuthControllerTest {
 
    @Autowired

    private MockMvc mockMvc;
 
    @MockitoBean

    private AuthService authService;
 
    @Autowired

    private ObjectMapper objectMapper;
 
    @Test

    void testGetAllUsers() throws Exception {

        List<AuthResponseDTO> mockList = List.of(new AuthResponseDTO(1, "user@example.com", AuthRole.USER,Status.ACTIVE));

        Mockito.when(authService.getAll()).thenReturn(mockList);
 
        mockMvc.perform(get("/api/v1/auth/all"))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$[0].email").value("user@example.com"));

    }
 
    @Test

    void testGetUserById() throws Exception {

        AuthResponseDTO mockUser = new AuthResponseDTO(1, "user@example.com", AuthRole.USER,Status.ACTIVE);

        Mockito.when(authService.getById(1)).thenReturn(mockUser);
 
        mockMvc.perform(get("/api/v1/auth/1"))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.email").value("user@example.com"));

    }
 
    @Test

    void testRegisterUser_Success() throws Exception {

        AuthRequestDTO request = new AuthRequestDTO("user@example.com", "pass123", AuthRole.USER);

        Mockito.when(authService.create(Mockito.any())).thenReturn("User registered successfully");
 
        mockMvc.perform(post("/api/v1/auth/register")

                .contentType(MediaType.APPLICATION_JSON)

                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isCreated())

                .andExpect(content().string("User registered successfully"));

    }
 
    @Test

    void testRegisterUser_Failure() throws Exception {

        AuthRequestDTO request = new AuthRequestDTO("user@example.com", "pass123", AuthRole.USER);
 
        Mockito.when(authService.create(Mockito.any()))

               .thenThrow(new RegistrationFailedException("Registration failed"));
 
        mockMvc.perform(post("/api/v1/auth/register")

                .contentType(MediaType.APPLICATION_JSON)

                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isBadRequest())

                .andExpect(content().string("Registration failed"));

    }
 
    @Test

    void testRegisterUser_InvalidEmail() throws Exception {

        AuthRequestDTO request = new AuthRequestDTO("invalid-email", "pass123", AuthRole.USER);
 
        mockMvc.perform(post("/api/v1/auth/register")

                .contentType(MediaType.APPLICATION_JSON)

                .content(objectMapper.writeValueAsString(request)))

                .andDo(result -> {

                    System.out.println("Status: " + result.getResponse().getStatus());

                    System.out.println("Body: " + result.getResponse().getContentAsString());

                })

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.email").value("Email must be valid"));

    }
 
 
    @Test

    void testUpdateUser() throws Exception {

        AuthRequestDTO request = new AuthRequestDTO("updated@example.com", "newpass", AuthRole.ADMIN);

        AuthResponseDTO response = new AuthResponseDTO(1, "updated@example.com", AuthRole.ADMIN,Status.ACTIVE);
 
        Mockito.when(authService.update(Mockito.eq(1), Mockito.any())).thenReturn(response);
 
        mockMvc.perform(put("/api/v1/auth/1")

                .contentType(MediaType.APPLICATION_JSON)

                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.email").value("updated@example.com"));

    }
 
    @Test

    void testDeleteUser() throws Exception {

        Mockito.doNothing().when(authService).delete(1);
 
        mockMvc.perform(delete("/api/v1/auth/1"))

                .andExpect(status().isOk())

                .andExpect(content().string("Deleted successfully"));

    }
 
    @Test

    void testLoginUser() throws Exception {

        LoginDTO loginDTO = new LoginDTO("user@example.com", "pass123");

        LoginResponseDTO responseDTO = new LoginResponseDTO("token123", "USER");
 
        Mockito.when(authService.login(Mockito.any())).thenReturn(responseDTO);
 
        mockMvc.perform(post("/api/v1/auth/login")

                .contentType(MediaType.APPLICATION_JSON)

                .content(objectMapper.writeValueAsString(loginDTO)))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.accessToken").value("token123"))

                .andExpect(jsonPath("$.role").value("USER"));

    }
 
    @Test

    void testLoginUser_InvalidCredentials() throws Exception {

        LoginDTO loginDTO = new LoginDTO("wrong@example.com", "wrongpass");
 
        Mockito.when(authService.login(Mockito.any()))

               .thenThrow(new InvalidCredentialsException("Invalid credentials"));
 
        mockMvc.perform(post("/api/v1/auth/login")

                .contentType(MediaType.APPLICATION_JSON)

                .content(objectMapper.writeValueAsString(loginDTO)))

                .andExpect(status().isUnauthorized())

                .andExpect(content().string("Invalid credentials"));

    }

    @Test

    void testUpdateUserStatus() throws Exception {

        AuthResponseDTO response = new AuthResponseDTO(1, "user@example.com", AuthRole.USER, Status.INACTIVE);
 
        Mockito.when(authService.updateUserStatus(Mockito.eq(1), Mockito.eq(Status.INACTIVE)))

               .thenReturn(response);
 
        mockMvc.perform(patch("/api/v1/auth/1")

                .contentType(MediaType.APPLICATION_JSON)

                .content(objectMapper.writeValueAsString(Status.INACTIVE)))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.status").value("INACTIVE"));

    }

 
}

// this is auth controller test full 100 percent push kar dey issey
 