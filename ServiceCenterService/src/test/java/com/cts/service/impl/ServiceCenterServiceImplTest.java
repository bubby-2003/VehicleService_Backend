package com.cts.service.impl;
 
import com.cts.dto.ServiceCenterRequestDTO;
import com.cts.dto.ServiceCenterResponseDTO;
import com.cts.entity.ServiceCenter;
import com.cts.entity.ServiceCenter.Rating;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.ServiceCenterRepository;
import com.cts.service.impl.ServiceCenterServiceImpl;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
 
import java.util.Collections;
import java.util.List;
import java.util.Optional;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
 
@ExtendWith(MockitoExtension.class)
public class ServiceCenterServiceImplTest {
 
    @Mock
    private ServiceCenterRepository centerRepository;
    @Mock
    private ModelMapper mapper;
 
    @InjectMocks
    private ServiceCenterServiceImpl centerService;
    private final int CENTER_ID = 1;
    private ServiceCenterRequestDTO requestDto;
    private ServiceCenter centerEntity;
    private ServiceCenterResponseDTO responseDto;
 
    @BeforeEach
    void setUp() {
        requestDto = new ServiceCenterRequestDTO("Hyundai", "Pune", "1234567890",Rating.GOOD);
        centerEntity = new ServiceCenter(CENTER_ID, "Hyundai", "Pune", "1234567890", Rating.GOOD);
        responseDto = new ServiceCenterResponseDTO(CENTER_ID, "Hyundai", "Pune", 1234567890L, Rating.GOOD);
    }
 
    // --- 1. createServiceCenter ---
    @Test
    void createServiceCenter_ShouldReturnResponseDTO() {
        when(mapper.map(requestDto, ServiceCenter.class)).thenReturn(centerEntity);
        when(centerRepository.save(any(ServiceCenter.class))).thenReturn(centerEntity);
        when(mapper.map(centerEntity, ServiceCenterResponseDTO.class)).thenReturn(responseDto);
 
        ServiceCenterResponseDTO result = centerService.createServiceCenter(requestDto);
 
        assertNotNull(result);
        assertEquals(CENTER_ID, result.getServicecenterId());
        verify(centerRepository, times(1)).save(any(ServiceCenter.class));
    }
    // --- 2. updateServiceCenterById ---
    @Test
    void updateServiceCenterById_ShouldReturnUpdatedDTO() {
        // ARRANGE
        ServiceCenterRequestDTO updateRequestDto = new ServiceCenterRequestDTO("Updated Name", "Updated Loc", "9999999999",Rating.GOOD);
        // Use the existing centerEntity for both findById and save return
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.of(centerEntity));
        when(centerRepository.save(centerEntity)).thenReturn(centerEntity); 
        // Crucial: Stub the mapping of the *saved* entity to the response DTO.
        // The service will save the 'centerEntity', so we map that one.
        ServiceCenterResponseDTO updatedResponse = new ServiceCenterResponseDTO(CENTER_ID, "Updated Name", "Updated Loc", 9999999999L, Rating.GOOD);
        when(mapper.map(centerEntity, ServiceCenterResponseDTO.class)).thenReturn(updatedResponse);
 
        // ACT
        ServiceCenterResponseDTO result = centerService.updateServiceCenterById(updateRequestDto, CENTER_ID);
 
        // ASSERT
        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        // We verify the in-place update happened before save (even though save is mocked)
        assertEquals("Updated Name", centerEntity.getName());
 
        verify(centerRepository, times(1)).findById(CENTER_ID);
        verify(centerRepository, times(1)).save(centerEntity);
        // We don't verify the mapper.map because we stubbed it, but we know it executed.
    }
 
    @Test
    void updateServiceCenterById_ShouldThrowResourceNotFound() {
        // ARRANGE
        // 1. Stub the repository to return an empty Optional
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.empty());
 
        // ACT & ASSERT
        // 2. The Service Method call must be placed here, inside the lambda
        assertThrows(ResourceNotFoundException.class, () -> 
            centerService.updateServiceCenterById(requestDto, CENTER_ID) // <--- PLACE THE CALL HERE
        );
 
        // 3. Verification: Ensure no save operation was attempted
        verify(centerRepository, never()).save(any());
    }
    // --- 3. getServiceCenterById ---
    @Test
    void getServiceCenterById_ShouldReturnResponseDTO() {
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.of(centerEntity));
        when(mapper.map(centerEntity, ServiceCenterResponseDTO.class)).thenReturn(responseDto);
 
        ServiceCenterResponseDTO result = centerService.getServiceCenterById(CENTER_ID);
 
        assertNotNull(result);
        assertEquals(CENTER_ID, result.getServicecenterId());
        verify(centerRepository, times(1)).findById(CENTER_ID);
    }
 
    @Test
    void getServiceCenterById_ShouldThrowResourceNotFound() {
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () -> 
            centerService.getServiceCenterById(CENTER_ID)
        );
    }
 
    // --- 4. getAllServiceCenters ---
    @Test
    void getAllServiceCenters_ShouldReturnListOfDTOs() {
        List<ServiceCenter> entityList = List.of(centerEntity);
        List<ServiceCenterResponseDTO> dtoList = List.of(responseDto);
 
        when(centerRepository.findAll()).thenReturn(entityList);
        when(mapper.map(centerEntity, ServiceCenterResponseDTO.class)).thenReturn(responseDto);
 
        List<ServiceCenterResponseDTO> result = centerService.getAllServiceCenters();
 
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(centerRepository, times(1)).findAll();
    }
    @Test
    void getAllServiceCenters_ShouldReturnEmptyList() {
        when(centerRepository.findAll()).thenReturn(Collections.emptyList());
 
        List<ServiceCenterResponseDTO> result = centerService.getAllServiceCenters();
 
        assertTrue(result.isEmpty());
        verify(centerRepository, times(1)).findAll();
    }
 
    // --- 5. deleteServiceCenterById ---
    @Test
    void deleteServiceCenterById_ShouldCallRepositoryDelete() {
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.of(centerEntity));
        doNothing().when(centerRepository).delete(centerEntity);
 
        centerService.deleteServiceCenterById(CENTER_ID);
 
        verify(centerRepository, times(1)).findById(CENTER_ID);
        verify(centerRepository, times(1)).delete(centerEntity);
    }
    @Test
    void deleteServiceCenterById_ShouldThrowResourceNotFound() {
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () -> {
            centerService.deleteServiceCenterById(CENTER_ID);
        });
        verify(centerRepository, never()).delete(any());
    }
}
