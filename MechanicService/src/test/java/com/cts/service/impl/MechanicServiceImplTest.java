package com.cts.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import com.cts.config.CircuitBreakerConfig;
import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.entity.Mechanic;
import com.cts.entity.Mechanic.Status;
import com.cts.entity.Mechanic.VerificationStatus;
import com.cts.exception.ResourceAlreadyExist;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.ServiceCenter;
import com.cts.repository.MechanicRepository;

class MechanicServiceImplTest {

    @Mock private MechanicRepository mechrepo;
    @Mock private ModelMapper modelMapper;
    @Mock private CircuitBreakerConfig circuitBreakerConfig;

    @InjectMocks private MechanicServiceImpl mechanicService;

    private Mechanic mechanic;
    private MechanicRequestDTO requestDTO;
    private MechanicResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mechanic = new Mechanic();
        mechanic.setId(1);
        mechanic.setAuthId(101);
        mechanic.setCenterId(100);
        mechanic.setStatus(Status.ACTIVE);
        mechanic.setIsVerified(VerificationStatus.NO);

        requestDTO = new MechanicRequestDTO();
        requestDTO.setCenterId(100);

        responseDTO = new MechanicResponseDTO();
        responseDTO.setResponseStatus("SUCCESS");
    }

   
    @Test
    void testCreateMechanicSuccess() {
        when(mechrepo.findByAuthId(101)).thenReturn(Optional.empty());
        when(modelMapper.map(requestDTO, Mechanic.class)).thenReturn(mechanic);
        when(mechrepo.save(mechanic)).thenReturn(mechanic);
        when(modelMapper.map(mechanic, MechanicResponseDTO.class)).thenReturn(responseDTO);

        MechanicResponseDTO result = mechanicService.createMechanic(requestDTO, 101);

        assertEquals("SUCCESS", result.getResponseStatus());
        verify(mechrepo).save(mechanic);
    }

   
    @Test
    void testCreateMechanicAlreadyExists() {
        when(mechrepo.findByAuthId(101)).thenReturn(Optional.of(mechanic));

        assertThrows(ResourceAlreadyExist.class, () -> mechanicService.createMechanic(requestDTO, 101));
    }

    
    @Test
    void testUpdateMechanicSuccess() {
        when(mechrepo.findByAuthId(101)).thenReturn(Optional.of(mechanic));
        when(mechrepo.save(mechanic)).thenReturn(mechanic);
        when(modelMapper.map(mechanic, MechanicResponseDTO.class)).thenReturn(responseDTO);

        MechanicResponseDTO result = mechanicService.updateMechanicByAuthId(101, requestDTO);

        assertEquals("SUCCESS", result.getResponseStatus());
        verify(mechrepo).save(mechanic);
    }

   
    @Test
    void testUpdateMechanicNotFound() {
        when(mechrepo.findByAuthId(101)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mechanicService.updateMechanicByAuthId(101, requestDTO));
    }

  
    @Test
    void testGetMechanicByAuthIdFound() {
        when(mechrepo.findByAuthId(101)).thenReturn(Optional.of(mechanic));
        when(modelMapper.map(mechanic, MechanicResponseDTO.class)).thenReturn(responseDTO);

        MechanicResponseDTO result = mechanicService.getMechanicByAuthId(101);

        assertEquals("SUCCESS", result.getResponseStatus());
    }

    @Test
    void testGetMechanicByAuthIdNotFound() {
        when(mechrepo.findByAuthId(101)).thenReturn(Optional.empty());

        MechanicResponseDTO result = mechanicService.getMechanicByAuthId(101);

        assertEquals("NOT_FOUND", result.getResponseStatus());
    }

   
    @Test
    void testUpdateCenterIdSuccess() {
        when(mechrepo.findById(1)).thenReturn(Optional.of(mechanic));
        when(mechrepo.save(mechanic)).thenReturn(mechanic);
        when(modelMapper.map(mechanic, MechanicResponseDTO.class)).thenReturn(responseDTO);

        MechanicResponseDTO result = mechanicService.updateCenterIdByAuthId(1, 200, Status.INACTIVE);

        assertEquals("SUCCESS", result.getResponseStatus());
        verify(mechrepo).save(mechanic);
    }


    @Test
    void testUpdateCenterIdNotFound() {
        when(mechrepo.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mechanicService.updateCenterIdByAuthId(1, 200, Status.INACTIVE));
    }

    
    @Test
    void testUpdateVerificationStatusSuccess() {
        when(mechrepo.findById(1)).thenReturn(Optional.of(mechanic));
        when(mechrepo.save(mechanic)).thenReturn(mechanic);
        when(modelMapper.map(mechanic, MechanicResponseDTO.class)).thenReturn(responseDTO);

        MechanicResponseDTO result = mechanicService.updateVerificationStatus(1, VerificationStatus.YES);

        assertEquals("SUCCESS", result.getResponseStatus());
    }

    @Test
    void testUpdateVerificationStatusNotFound() {
        when(mechrepo.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mechanicService.updateVerificationStatus(1, VerificationStatus.YES));
    }

   
    @Test
    void testGetAllMechanicSuccess() {
        Mechanic mechanic2 = new Mechanic();
        mechanic2.setId(2);
        mechanic2.setCenterId(300);

        List<Mechanic> mechanics = List.of(mechanic, mechanic2);
        when(mechrepo.findAll()).thenReturn(mechanics);
        when(modelMapper.map(any(Mechanic.class), eq(MechanicResponseDTO.class))).thenReturn(new MechanicResponseDTO());
        when(circuitBreakerConfig.getMechanicCenterById(anyInt(), anyString()))
        .thenReturn(new ServiceCenter(1, "CenterName", "Location", "Contact", ServiceCenter.Rating.GOOD));

        List<MechanicResponseDTO> result = mechanicService.getAllMechanic();

        assertEquals(2, result.size());
        verify(circuitBreakerConfig, times(2)).getMechanicCenterById(anyInt(), anyString());
    }
    
    @Test
    void testGetAllMechanicUnassignedCenter() {
        Mechanic mechanicWithoutCenter = new Mechanic();
        mechanicWithoutCenter.setId(3);
        mechanicWithoutCenter.setCenterId(0);

        when(mechrepo.findAll()).thenReturn(List.of(mechanicWithoutCenter));
        when(modelMapper.map(any(Mechanic.class), eq(MechanicResponseDTO.class))).thenReturn(new MechanicResponseDTO());

        List<MechanicResponseDTO> result = mechanicService.getAllMechanic();

        assertEquals("Unassigned", result.get(0).getCenterName());
    }
}