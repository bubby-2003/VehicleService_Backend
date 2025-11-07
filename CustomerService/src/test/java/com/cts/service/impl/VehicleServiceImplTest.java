package com.cts.service.impl;
import com.cts.dto.VehicleRequestDTO;
import com.cts.dto.VehicleResponseDTO;
import com.cts.entity.Customer;
import com.cts.entity.Vehicles;
import com.cts.entity.Vehicles.VehicleType;
import com.cts.exception.AccessDeniedException;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.CustomerRepository;
import com.cts.repository.VehicleRepository;
import com.cts.service.impl.VehicleServiceImpl;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
 
import java.util.List;
import java.util.Optional;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
 
@ExtendWith(MockitoExtension.class)
public class VehicleServiceImplTest {
 
    @Mock
    private VehicleRepository vehicleRepository;
 
    @Mock
    private CustomerRepository customerRepository;
 
    @Mock
    private ModelMapper modelMapper;
 
    @InjectMocks
    private VehicleServiceImpl vehicleService;
 
    private Customer customer;
    private Vehicles vehicle;
    private VehicleRequestDTO requestDto;
    private VehicleResponseDTO responseDto;
    private final int AUTH_ID = 101;
    private final int CUSTOMER_ID = 1;
    private final int VEHICLE_ID = 5;
    private final int OTHER_CUSTOMER_ID = 2; // For access denial tests
 
    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(CUSTOMER_ID);
        customer.setAuthId(AUTH_ID);
 
        // Vehicle Request DTO setup
        requestDto = new VehicleRequestDTO();
        requestDto.setMake("Toyota");
        requestDto.setVehicleType(VehicleType.CAR);
        // Fill other required fields for validation if necessary, but mocks handle service logic here
 
        // Vehicle Entity setup
        vehicle = new Vehicles();
        vehicle.setVehicleId(VEHICLE_ID);
        vehicle.setCustomer(customer);
        vehicle.setMake("Toyota");
 
        // Vehicle Response DTO setup
        responseDto = new VehicleResponseDTO();
        responseDto.setVehicleId(VEHICLE_ID);
        responseDto.setMake("Toyota");
    }
 
    // --- registerVehicle ---
 
    @Test
    void registerVehicle_Success() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(modelMapper.map(requestDto, Vehicles.class)).thenReturn(vehicle);
        when(vehicleRepository.save(any(Vehicles.class))).thenReturn(vehicle);
        when(modelMapper.map(vehicle, VehicleResponseDTO.class)).thenReturn(responseDto);
 
        // Act
        VehicleResponseDTO result = vehicleService.registerVehicle(requestDto, AUTH_ID);
 
        // Assert
        assertNotNull(result);
        verify(vehicleRepository, times(1)).save(any(Vehicles.class));
        assertEquals(customer, vehicle.getCustomer()); // Ensure customer is set
    }
 
    @Test
    void registerVehicle_ShouldThrowResourceNotFound_IfCustomerMissing() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.empty());

 
// Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.registerVehicle(requestDto, AUTH_ID));
        verify(vehicleRepository, never()).save(any());
    }
 
    // --- updateVehicle ---
 
    @Test
    void updateVehicle_Success() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(VEHICLE_ID)).thenReturn(Optional.of(vehicle));
        doNothing().when(modelMapper).map(requestDto, vehicle);
        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);
        when(modelMapper.map(vehicle, VehicleResponseDTO.class)).thenReturn(responseDto);
 
        // Act
        VehicleResponseDTO result = vehicleService.updateVehicle(AUTH_ID, VEHICLE_ID, requestDto);
 
        // Assert
        assertNotNull(result);
        verify(vehicleRepository, times(1)).save(vehicle);
    }
 
    @Test
    void updateVehicle_ShouldThrowResourceNotFound_IfCustomerMissing() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.empty());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.updateVehicle(AUTH_ID, VEHICLE_ID, requestDto));
        verify(vehicleRepository, never()).findById(anyInt());
    }
 
    @Test
    void updateVehicle_ShouldThrowResourceNotFound_IfVehicleMissing() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(VEHICLE_ID)).thenReturn(Optional.empty());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.updateVehicle(AUTH_ID, VEHICLE_ID, requestDto));
        verify(vehicleRepository, times(1)).findById(VEHICLE_ID);
        verify(vehicleRepository, never()).save(any());
    }
 
    @Test
    void updateVehicle_ShouldThrowAccessDenied_IfVehicleBelongsToAnotherCustomer() {
        // Arrange: Create a vehicle belonging to a different customer ID
        Customer otherCustomer = new Customer();
        otherCustomer.setId(OTHER_CUSTOMER_ID);
        Vehicles otherVehicle = new Vehicles();
        otherVehicle.setVehicleId(VEHICLE_ID);
        otherVehicle.setCustomer(otherCustomer);
 
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer)); // Current user (ID 1)
        when(vehicleRepository.findById(VEHICLE_ID)).thenReturn(Optional.of(otherVehicle)); // Vehicle belongs to ID 2
 
        // Act & Assert
        assertThrows(AccessDeniedException.class, () -> vehicleService.updateVehicle(AUTH_ID, VEHICLE_ID, requestDto));
        verify(vehicleRepository, times(1)).findById(VEHICLE_ID);
        verify(vehicleRepository, never()).save(any());
    }
 
    // --- viewVehicle ---
 
    @Test
    void viewVehicle_Success() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(VEHICLE_ID)).thenReturn(Optional.of(vehicle));
        when(modelMapper.map(vehicle, VehicleResponseDTO.class)).thenReturn(responseDto);
 
        // Act
        VehicleResponseDTO result = vehicleService.viewVehicle(AUTH_ID, VEHICLE_ID);
 
        // Assert
        assertNotNull(result);
        verify(vehicleRepository, times(1)).findById(VEHICLE_ID);
    }
    
    @Test
    void viewVehicle_ShouldThrowAccessDenied_IfVehicleBelongsToAnotherCustomer() {
        // Arrange: Vehicle exists but belongs to a different customer
        Customer otherCustomer = new Customer();
        otherCustomer.setId(OTHER_CUSTOMER_ID);
        Vehicles otherVehicle = new Vehicles();
        otherVehicle.setVehicleId(VEHICLE_ID);
        otherVehicle.setCustomer(otherCustomer); // Vehicle belongs to ID 2
 
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer)); // Current user (ID 1)
        when(vehicleRepository.findById(VEHICLE_ID)).thenReturn(Optional.of(otherVehicle));
 
        // Act & Assert
        assertThrows(AccessDeniedException.class, () -> vehicleService.viewVehicle(AUTH_ID, VEHICLE_ID));
        verify(vehicleRepository, times(1)).findById(VEHICLE_ID);
    }
    
    @Test
    void viewVehicle_ShouldThrowAccessDenied_IfVehicleHasNullCustomer() {
        // Arrange: Vehicle has no associated customer (to cover null check in service)
        Vehicles unownedVehicle = new Vehicles();
        unownedVehicle.setVehicleId(VEHICLE_ID);
        unownedVehicle.setCustomer(null);
 
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(VEHICLE_ID)).thenReturn(Optional.of(unownedVehicle));
 
        // Act & Assert
        assertThrows(AccessDeniedException.class, () -> vehicleService.viewVehicle(AUTH_ID, VEHICLE_ID));
        verify(vehicleRepository, times(1)).findById(VEHICLE_ID);
    }
 
 
    // --- getAllVehiclesByAuthId ---
 
    @Test
    void getAllVehiclesByAuthId_Success_ReturnsList() {
        // Arrange
        List<Vehicles> vehicleList = List.of(vehicle);
        List<VehicleResponseDTO> responseList = List.of(responseDto);
 
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(vehicleList);
        when(modelMapper.map(any(Vehicles.class), eq(VehicleResponseDTO.class))).thenReturn(responseDto);
 
        // Act
        List<VehicleResponseDTO> result = vehicleService.getAllVehiclesByAuthId(AUTH_ID);
 
        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(vehicleRepository, times(1)).findByCustomerId(CUSTOMER_ID);
    }
    
    @Test
    void getAllVehiclesByAuthId_ShouldThrowResourceNotFound_IfCustomerMissing() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.empty());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.getAllVehiclesByAuthId(AUTH_ID));
        verify(vehicleRepository, never()).findByCustomerId(anyInt());
    }
 
    @Test
    void getAllVehiclesByAuthId_ShouldThrowResourceNotFound_IfNoVehiclesFound() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(List.of());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.getAllVehiclesByAuthId(AUTH_ID));
        verify(vehicleRepository, times(1)).findByCustomerId(CUSTOMER_ID);
    }
    
    // NEW TEST CASE ADDED FOR EXPLICIT COVERAGE
    @Test
    void viewVehicle_ShouldThrowResourceNotFound_IfCustomerMissing() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.empty());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.viewVehicle(AUTH_ID, VEHICLE_ID));
        
        // Ensure we stop execution before trying to find the vehicle
        verify(vehicleRepository, never()).findById(anyInt());
    }
    
    // Test case that covers vehicle not found (already existed)
    @Test
    void viewVehicle_ShouldThrowResourceNotFound_IfVehicleMissing() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(VEHICLE_ID)).thenReturn(Optional.empty());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.viewVehicle(AUTH_ID, VEHICLE_ID));
        
        verify(vehicleRepository, times(1)).findById(VEHICLE_ID);
    }
    
}
 

 