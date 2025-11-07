package com.cts.controller;
 
import com.cts.dto.ServiceTypeInfoDTO;
 
import com.cts.dto.ServiceTypeRequestDTO;
 
import com.cts.dto.ServiceTypeResponseDTO;
 
import com.cts.entity.ServiceCenter;
 
import com.cts.entity.ServiceCenter.Rating;
 
import com.cts.entity.ServiceType;
 
import com.cts.entity.ServiceType.Status;
 
import com.cts.exception.ResourceNotFoundException;
 
import com.cts.repository.ServiceCenterRepository;
 
import com.cts.repository.ServiceTypeRepository;
 
import com.cts.service.impl.ServiceTypeServiceImpl;
 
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
 
import static org.mockito.Mockito.*;
 
@ExtendWith(MockitoExtension.class)
 
public class ServiceTypeServiceImplTest {
 
    @Mock
 
    private ServiceTypeRepository typeRepository;
 
    @Mock
 
    private ServiceCenterRepository centerRepository;
 
    @Mock
 
    private ModelMapper mapper;
 
    @InjectMocks
 
    private ServiceTypeServiceImpl typeService;
 
    private final int CENTER_ID = 1;
 
    private final int TYPE_ID = 101;
 
    private ServiceCenter centerEntity;
 
    private ServiceType typeEntity;
 
    private ServiceTypeRequestDTO requestDto;
 
    private ServiceTypeResponseDTO responseDto;
 
    private ServiceTypeInfoDTO infoDto;
 
    @BeforeEach
 
    void setUp() {
 
        centerEntity = new ServiceCenter(CENTER_ID, "Center", "Loc", "111", Rating.GOOD);
 
        typeEntity = new ServiceType(TYPE_ID, "Oil Change", 500.0, Status.ACTIVE,"Regular Oil Change", centerEntity);
 
        requestDto = new ServiceTypeRequestDTO("Oil Change","Regular Oil Change", 500.0, Status.ACTIVE);
 
        responseDto = new ServiceTypeResponseDTO(TYPE_ID, "Oil Change","Regular Oil Change", 500.0, Status.ACTIVE, CENTER_ID);
 
        infoDto = new ServiceTypeInfoDTO("Oil Change", 500.0);
 
    }
 
    // --- 1. addServiceType Tests ---
 
    @Test
 
    void addServiceType_Success() {
 
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.of(centerEntity));
 
        when(mapper.map(requestDto, ServiceType.class)).thenReturn(typeEntity);
 
        when(typeRepository.save(any(ServiceType.class))).thenReturn(typeEntity);
 
        when(mapper.map(typeEntity, ServiceTypeResponseDTO.class)).thenReturn(responseDto);
 
        ServiceTypeResponseDTO result = typeService.addServiceType(requestDto, CENTER_ID);
 
        assertNotNull(result);
 
        assertEquals(CENTER_ID, typeEntity.getServiceCenter().getServicecenterId());
 
        verify(typeRepository, times(1)).save(any(ServiceType.class));
 
    }
 
    @Test
 
    void addServiceType_ShouldThrowResourceNotFound_WhenCenterNotFound() {
 
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () -> {
 
            typeService.addServiceType(requestDto, CENTER_ID);
 
        });
 
        verify(typeRepository, never()).save(any());
 
    }
 
    // --- 2. updateServiceType Tests (NEW) ---
 
    @Test
 
    void updateServiceType_Success() {
 
        ServiceTypeRequestDTO updateDto = new ServiceTypeRequestDTO("Full Service", "Detailed Service", 1500.0, Status.ACTIVE);
 
        ServiceType updatedEntity = new ServiceType(TYPE_ID, "Full Service", 1500.0, Status.ACTIVE, "Detailed Service", centerEntity);
 
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.of(typeEntity));
 
        when(typeRepository.save(any(ServiceType.class))).thenReturn(updatedEntity);
 
        when(mapper.map(updatedEntity, ServiceTypeResponseDTO.class)).thenReturn(responseDto); // Mocking updated DTO
 
        ServiceTypeResponseDTO result = typeService.updateServiceType(TYPE_ID, CENTER_ID, updateDto);
 
        assertNotNull(result);
 
        // Verification of update logic (checking that the setters were called on the entity)
 
        assertEquals("Full Service", typeEntity.getName());
 
        assertEquals(1500.0, typeEntity.getPrice());
 
        verify(typeRepository, times(1)).save(typeEntity);
 
    }
 
    @Test
 
    void updateServiceType_ShouldThrowResourceNotFound() {
 
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () ->
 
            typeService.updateServiceType(TYPE_ID, CENTER_ID, requestDto)
 
        );
 
        verify(typeRepository, never()).save(any());
 
    }
 
    // --- 3. getServiceTypeById Tests (NEW) ---
 
    @Test
 
    void getServiceTypeById_Success() {
 
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.of(typeEntity));
 
        when(mapper.map(typeEntity, ServiceTypeResponseDTO.class)).thenReturn(responseDto);
 
        ServiceTypeResponseDTO result = typeService.getServiceTypeById(TYPE_ID, CENTER_ID);
 
        assertNotNull(result);
 
        assertEquals(TYPE_ID, result.getServiceTypeId());
 
        verify(typeRepository, times(1)).findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID);
 
    }
 
    @Test
 
    void getServiceTypeById_ShouldThrowResourceNotFound() {
 
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () ->
 
            typeService.getServiceTypeById(TYPE_ID, CENTER_ID)
 
        );
 
    }
 
    // --- 4. getAllServiceTypes Tests (NEW) ---
 
    @Test
 
    void getAllServiceTypes_Success_ReturnsList() {
 
        List<ServiceType> entityList = List.of(typeEntity);
 
        List<ServiceTypeResponseDTO> dtoList = List.of(responseDto);
 
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.of(centerEntity));
 
        when(typeRepository.findAllByServiceCenterId(CENTER_ID)).thenReturn(entityList);
 
        when(mapper.map(any(ServiceType.class), eq(ServiceTypeResponseDTO.class))).thenReturn(responseDto);
 
        List<ServiceTypeResponseDTO> result = typeService.getAllServiceTypes(CENTER_ID);
 
        assertFalse(result.isEmpty());
 
        assertEquals(1, result.size());
 
        verify(typeRepository, times(1)).findAllByServiceCenterId(CENTER_ID);
 
    }
 
    @Test
 
    void getAllServiceTypes_ShouldThrowResourceNotFound_IfCenterMissing() {
 
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () ->
 
            typeService.getAllServiceTypes(CENTER_ID)
 
        );
 
        verify(typeRepository, never()).findAllByServiceCenterId(anyInt());
 
    }
 
    @Test
 
    void getAllServiceTypes_Success_ReturnsEmptyList() {
 
        when(centerRepository.findById(CENTER_ID)).thenReturn(Optional.of(centerEntity));
 
        when(typeRepository.findAllByServiceCenterId(CENTER_ID)).thenReturn(Collections.emptyList());
 
        List<ServiceTypeResponseDTO> result = typeService.getAllServiceTypes(CENTER_ID);
 
        assertTrue(result.isEmpty());
 
    }
 
    // --- 5. deleteServiceTypeById Tests (NEW) ---
 
    @Test
 
    void deleteServiceTypeById_Success() {
 
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.of(typeEntity));
 
        doNothing().when(typeRepository).delete(typeEntity);
 
        boolean result = typeService.deleteServiceTypeById(TYPE_ID, CENTER_ID);
 
        assertTrue(result);
 
        verify(typeRepository, times(1)).delete(typeEntity);
 
    }
 
    @Test
 
    void deleteServiceTypeById_ShouldThrowResourceNotFound() {
 
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () ->
 
            typeService.deleteServiceTypeById(TYPE_ID, CENTER_ID)
 
        );
 
        verify(typeRepository, never()).delete(any());
 
    }
// --- 6. updateServiceTypeStatus Tests (Existing, kept for completeness) ---
    @Test
    void updateServiceTypeStatus_ShouldUpdateAndReturnDTO() {
        ServiceType updatedType = new ServiceType(TYPE_ID, "Oil Change", 500.0, Status.INACTIVE,"Regular Oil Change", centerEntity);
 
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.of(typeEntity));
        when(typeRepository.save(any(ServiceType.class))).thenReturn(updatedType);
        when(mapper.map(updatedType, ServiceTypeResponseDTO.class)).thenReturn(responseDto);
        
        ServiceTypeResponseDTO result = typeService.updateServiceTypeStatus(CENTER_ID, TYPE_ID, Status.INACTIVE);
 
        assertNotNull(result);
        assertEquals(TYPE_ID, result.getServiceTypeId());
        // Use ArgThat to verify the change happened on the entity before save
        verify(typeRepository, times(1)).save(argThat(type -> type.getStatus() == Status.INACTIVE));
    }
    
    // Test for ResourceNotFound in updateServiceTypeStatus (NEW)
    @Test
    void updateServiceTypeStatus_ShouldThrowResourceNotFound() {
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () ->
            typeService.updateServiceTypeStatus(CENTER_ID, TYPE_ID, Status.INACTIVE)
        );
        verify(typeRepository, never()).save(any());
    }
 
    // --- 7. getServiceTypeInfo Tests (Existing, kept for completeness) ---
    @Test
    void getServiceTypeInfo_ShouldReturnInfoDTO() {
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.of(typeEntity));
 
        ServiceTypeInfoDTO result = typeService.getServiceTypeInfo(CENTER_ID, TYPE_ID);
 
        assertEquals("Regular Oil Change", result.getName());
        assertEquals(500.0, result.getPrice());
        verify(typeRepository, times(1)).findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID);
    }
    
    // Test for ResourceNotFound in getServiceTypeInfo (NEW)
    @Test
    void getServiceTypeInfo_ShouldThrowResourceNotFound() {
        when(typeRepository.findByServiceTypeIdAndServiceCenterId(TYPE_ID, CENTER_ID)).thenReturn(Optional.empty());
 
        assertThrows(ResourceNotFoundException.class, () ->
            typeService.getServiceTypeInfo(CENTER_ID, TYPE_ID)
        );
    }
}
 
 
 