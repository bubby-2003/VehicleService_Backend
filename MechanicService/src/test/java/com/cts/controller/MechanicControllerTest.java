	package com.cts.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cts.dto.MechanicCenterUpdateDTO;
import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.dto.MechanicVerificationUpdateDTO;
import com.cts.entity.Mechanic.Availability;
import com.cts.entity.Mechanic.Rating;
import com.cts.entity.Mechanic.Status;
import com.cts.entity.Mechanic.VerificationStatus;
import com.cts.service.MechanicService;
import com.fasterxml.jackson.databind.ObjectMapper;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(MechanicController.class)
public class MechanicControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private MechanicService mechanicService;

    private MechanicRequestDTO getValidMechanicRequestDTO() {
        MechanicRequestDTO dto = new MechanicRequestDTO();
        dto.setCenterId(101);
        dto.setName("John Doe");
        dto.setExpertise("Engine Repair");
        dto.setSkills("Oil change, Brake repair");
        dto.setAvailability(Availability.AVAILABLE);
        dto.setRating(Rating.EXCELLENT);
        dto.setAddress("123 Main Street");
        dto.setPhone("9876543210");
        return dto;
    }

    
    @Test
    void testCreateMechanicSuccess() throws Exception {
        MechanicRequestDTO dto = getValidMechanicRequestDTO();
        MechanicResponseDTO response = new MechanicResponseDTO();
        response.setResponseStatus("SUCCESS");
        response.setResponseMessage("Mechanic created");

        Mockito.when(mechanicService.createMechanic(Mockito.any(), Mockito.eq(1))).thenReturn(response);

        mockMvc.perform(post("/api/v1/mechanic")
                .header("X-User-Id", 1)
                .header("X-Role", "MECHANIC")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

   
    @Test
    void testCreateMechanicAccessDenied() throws Exception {
        MechanicRequestDTO dto = getValidMechanicRequestDTO();

        mockMvc.perform(post("/api/v1/mechanic")
                .header("X-User-Id", 1)
                .header("X-Role", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied."));
    }


    @Test
    void testUpdateMechanicSuccess() throws Exception {
        MechanicRequestDTO dto = getValidMechanicRequestDTO();
        MechanicResponseDTO response = new MechanicResponseDTO();
        response.setResponseStatus("SUCCESS");
        response.setResponseMessage("Mechanic updated");

        Mockito.when(mechanicService.updateMechanicByAuthId(Mockito.eq(1), Mockito.any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/mechanic")
                .header("X-User-Id", 1)
                .header("X-Role", "MECHANIC")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

   
    @Test
    void testUpdateMechanicAccessDenied() throws Exception {
        MechanicRequestDTO dto = getValidMechanicRequestDTO();

        mockMvc.perform(put("/api/v1/mechanic")
                .header("X-User-Id", 1)
                .header("X-Role", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied."));
    }

   
    @Test
    void testGetMechanicSuccess() throws Exception {
        MechanicResponseDTO response = new MechanicResponseDTO();
        response.setResponseStatus("SUCCESS");
        response.setResponseMessage("Mechanic details");

        Mockito.when(mechanicService.getMechanicByAuthId(1)).thenReturn(response);

        mockMvc.perform(get("/api/v1/mechanic")
                .header("X-User-Id", 1)
                .header("X-Role", "MECHANIC"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    
    @Test
    void testGetMechanicAccessDenied() throws Exception {
        mockMvc.perform(get("/api/v1/mechanic")
                .header("X-User-Id", 1)
                .header("X-Role", "USER"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied."));
    }

    
    @Test
    void testUpdateMechanicCenterSuccess() throws Exception {
        MechanicCenterUpdateDTO dto = new MechanicCenterUpdateDTO();
        dto.setMechanicAuthId(1);
        dto.setCenterId(100);
        dto.setStatus(Status.ACTIVE);

        MechanicResponseDTO response = new MechanicResponseDTO();
        response.setResponseStatus("SUCCESS");
        response.setResponseMessage("Center updated");

        Mockito.when(mechanicService.updateCenterIdByAuthId(1, 100, Status.ACTIVE)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/mechanic/center")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    
    @Test
    void testUpdateMechanicCenterAccessDenied() throws Exception {
        MechanicCenterUpdateDTO dto = new MechanicCenterUpdateDTO();
        dto.setMechanicAuthId(1);
        dto.setCenterId(100);
        dto.setStatus(Status.ACTIVE);

        mockMvc.perform(patch("/api/v1/mechanic/center")
                .header("X-Role", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied."));
    }

   
    @Test
    void testUpdateVerificationStatusSuccess() throws Exception {
        MechanicVerificationUpdateDTO dto = new MechanicVerificationUpdateDTO();
        dto.setMechanicAuthId(1);
        dto.setIsVerified(VerificationStatus.YES);

        MechanicResponseDTO response = new MechanicResponseDTO();
        response.setResponseStatus("SUCCESS");
        response.setResponseMessage("Verification updated");

        Mockito.when(mechanicService.updateVerificationStatus(1, VerificationStatus.YES)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/mechanic/verify")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    
    @Test
    void testUpdateVerificationStatusAccessDenied() throws Exception {
        MechanicVerificationUpdateDTO dto = new MechanicVerificationUpdateDTO();
        dto.setMechanicAuthId(1);
        dto.setIsVerified(VerificationStatus.YES);

        mockMvc.perform(patch("/api/v1/mechanic/verify")
                .header("X-Role", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied."));
    }

    
    @Test
    void testGetAllMechanicsSuccess() throws Exception {
        List<MechanicResponseDTO> mechanics = List.of(new MechanicResponseDTO(), new MechanicResponseDTO());
        Mockito.when(mechanicService.getAllMechanic()).thenReturn(mechanics);

        mockMvc.perform(get("/api/v1/mechanic/all")
                .header("X-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mechanics)));
    }

 
    @Test
    void testGetAllMechanicsAccessDenied() throws Exception {
        mockMvc.perform(get("/api/v1/mechanic/all")
                .header("X-Role", "USER"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied."));
    }
}