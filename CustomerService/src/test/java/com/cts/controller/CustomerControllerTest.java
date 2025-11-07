package com.cts.controller;
 
import com.cts.dto.*;
import com.cts.entity.Vehicles.VehicleType;
import com.cts.enums.CustomerStatus;
import com.cts.exception.AccessDeniedException;
import com.cts.exception.ResourceAlreadyExist;
import com.cts.exception.ResourceNotFoundException;
import com.cts.service.CustomerService;
import com.cts.service.VehicleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
 
import java.util.List;
 
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
 
@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {
 
    @Autowired
    private MockMvc mockMvc;
 
    // Mock the dependencies
    @MockBean
    private CustomerService customerService;
 
    @MockBean
    private VehicleService vehicleService;
 
    @Autowired
    private ObjectMapper objectMapper;
 
    // Common Test Data
    private final int AUTH_ID = 101;
    private final int CUSTOMER_ID = 1;
    private final int VEHICLE_ID = 5;
 
    private CustomerRequestDTO customerRequestDto;
    private CustomerResponseDTO customerResponseDto;
    private VehicleRequestDTO vehicleRequestDto;
    private VehicleResponseDTO vehicleResponseDto;
    // Dummy roles
    private final String ADMIN_ROLE = "ADMIN";
    private final String USER_ROLE = "USER";
 
    @BeforeEach
    void setUp() {
        customerRequestDto = new CustomerRequestDTO("John", "Doe", "123 Main St", "1234567890", CustomerStatus.ACTIVE);
        customerResponseDto = new CustomerResponseDTO(CUSTOMER_ID, AUTH_ID, "John", "Doe", "123 Main St", "1234567890", CustomerStatus.ACTIVE);
 
        vehicleRequestDto = new VehicleRequestDTO();
        vehicleRequestDto.setMake("Toyota");
        vehicleRequestDto.setModel("Corolla");
        vehicleRequestDto.setYear(2020);
        vehicleRequestDto.setRegistrationNumber("AP12A1234");
        vehicleRequestDto.setVehicleType(VehicleType.CAR);
        vehicleRequestDto.setEngine("Petrol");
        vehicleRequestDto.setAbs("Yes");
        vehicleRequestDto.setDoors("4");
        vehicleRequestDto.setAc("Yes");
        vehicleRequestDto.setTransmission("Automatic");
        vehicleRequestDto.setFuel("Petrol");
        vehicleResponseDto = new VehicleResponseDTO();
        vehicleResponseDto.setVehicleId(VEHICLE_ID);
        vehicleResponseDto.setMake("Toyota");
    }
 
    // --- createProfile (POST /api/v1/customer) ---
    @Test
    void createProfile_UserRole_ShouldReturnOk() throws Exception {
        when(customerService.createProfile(any(CustomerRequestDTO.class), eq(AUTH_ID))).thenReturn(customerResponseDto);
        mockMvc.perform(post("/api/v1/customer")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(customerRequestDto)))
                .andExpect(status().isOk());
        verify(customerService, times(1)).createProfile(any(), eq(AUTH_ID));
    }
    @Test
    void createProfile_AdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/customer")
                .header("X-Role", ADMIN_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(customerRequestDto)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied."));
        verify(customerService, never()).createProfile(any(), anyInt());
    }
 
    @Test
    void createProfile_ShouldReturnConflict_IfAlreadyExists() throws Exception {
        // Test ResourceAlreadyExist exception (expected HTTP 409 Conflict)
        doThrow(new ResourceAlreadyExist("Profile exists")).when(customerService).createProfile(any(), eq(AUTH_ID));
        mockMvc.perform(post("/api/v1/customer")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(customerRequestDto)))
                .andExpect(status().isConflict()) 
                .andExpect(content().string(containsString("Profile exists")));
    }
 
 
    // --- updateProfile (PUT /api/v1/customer) ---
    @Test
    void updateProfile_UserRole_ShouldReturnOk() throws Exception {
        CustomerResponseDTO updatedDto = new CustomerResponseDTO(CUSTOMER_ID, AUTH_ID, "Jane", "Doe", "456 Side St", "0987654321", CustomerStatus.ACTIVE);
        when(customerService.updateProfileByAuthId(any(CustomerRequestDTO.class), eq(AUTH_ID))).thenReturn(updatedDto);
        mockMvc.perform(put("/api/v1/customer")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(customerRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"));
        verify(customerService, times(1)).updateProfileByAuthId(any(), eq(AUTH_ID));
    }
 
 
@Test
    void updateProfile_AdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(put("/api/v1/customer")
                .header("X-Role", ADMIN_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(customerRequestDto)))
                .andExpect(status().isForbidden());
        verify(customerService, never()).updateProfileByAuthId(any(), anyInt());
    }
 
    @Test
    void updateProfile_ShouldReturnNotFound_WhenCustomerMissing() throws Exception {
        // Test ResourceNotFoundException (expected HTTP 404 Not Found)
        doThrow(new ResourceNotFoundException("Customer not found")).when(customerService).updateProfileByAuthId(any(), eq(AUTH_ID));
        mockMvc.perform(put("/api/v1/customer")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(customerRequestDto)))
                .andExpect(status().isNotFound());
    }
 
    // --- viewProfile (GET /api/v1/customer) ---
    @Test
    void viewProfile_UserRole_ShouldReturnOk() throws Exception {
        when(customerService.viewProfileByAuthId(eq(AUTH_ID))).thenReturn(customerResponseDto);
        mockMvc.perform(get("/api/v1/customer")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
        verify(customerService, times(1)).viewProfileByAuthId(eq(AUTH_ID));
    }
 
    @Test
    void viewProfile_AdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/customer")
                .header("X-Role", ADMIN_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isForbidden());
        verify(customerService, never()).viewProfileByAuthId(anyInt());
    }
 
    @Test
    void viewProfile_ShouldReturnNotFound_WhenCustomerMissing() throws Exception {
        // Test ResourceNotFoundException (expected HTTP 404 Not Found)
        doThrow(new ResourceNotFoundException("Customer not found")).when(customerService).viewProfileByAuthId(eq(AUTH_ID));
        mockMvc.perform(get("/api/v1/customer")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isNotFound());
    }
 
    // =================================================================
    // 🚗 Vehicle Endpoints
    // =================================================================
 
    // --- registerVehicle (POST /api/v1/customer/vehicle) ---
    @Test
    void registerVehicle_UserRole_ShouldReturnOk() throws Exception {
        when(vehicleService.registerVehicle(any(VehicleRequestDTO.class), eq(AUTH_ID))).thenReturn(vehicleResponseDto);
        mockMvc.perform(post("/api/v1/customer/vehicle")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(vehicleRequestDto)))
                .andExpect(status().isOk());
        verify(vehicleService, times(1)).registerVehicle(any(), eq(AUTH_ID));
    }
 
    @Test
    void registerVehicle_AdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/customer/vehicle")
                .header("X-Role", ADMIN_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(vehicleRequestDto)))
                .andExpect(status().isForbidden());
        verify(vehicleService, never()).registerVehicle(any(), anyInt());
    }
 
// --- updateVehicle (PUT /api/v1/customer/vehicle/{vehicleId}) ---
    @Test
    void updateVehicle_UserRole_ShouldReturnOk() throws Exception {
        when(vehicleService.updateVehicle(eq(AUTH_ID), eq(VEHICLE_ID), any(VehicleRequestDTO.class))).thenReturn(vehicleResponseDto);
        mockMvc.perform(put("/api/v1/customer/vehicle/{vehicleId}", VEHICLE_ID)
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(vehicleRequestDto)))
                .andExpect(status().isOk());
        verify(vehicleService, times(1)).updateVehicle(eq(AUTH_ID), eq(VEHICLE_ID), any());
    }
 
    @Test
    void updateVehicle_AdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(put("/api/v1/customer/vehicle/{vehicleId}", VEHICLE_ID)
                .header("X-Role", ADMIN_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(vehicleRequestDto)))
                .andExpect(status().isForbidden());
        verify(vehicleService, never()).updateVehicle(anyInt(), anyInt(), any());
    }
 
    @Test
    void updateVehicle_ShouldReturnForbidden_WhenAccessDenied() throws Exception {
        // Test AccessDeniedException from service (expected HTTP 403 Forbidden)
        doThrow(new AccessDeniedException("Denied")).when(vehicleService).updateVehicle(eq(AUTH_ID), eq(VEHICLE_ID), any());
        mockMvc.perform(put("/api/v1/customer/vehicle/{vehicleId}", VEHICLE_ID)
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(vehicleRequestDto)))
                .andExpect(status().isForbidden());
    }
    
    // --- getByVehicleId (GET /api/v1/customer/vehicle/{vehicleId}) ---
    @Test
    void getByVehicleId_UserRole_ShouldReturnOk() throws Exception {
        when(vehicleService.viewVehicle(eq(AUTH_ID), eq(VEHICLE_ID))).thenReturn(vehicleResponseDto);
        mockMvc.perform(get("/api/v1/customer/vehicle/{vehicleId}", VEHICLE_ID)
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isOk());
        verify(vehicleService, times(1)).viewVehicle(eq(AUTH_ID), eq(VEHICLE_ID));
    }
 
    @Test
    void getByVehicleId_AdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/customer/vehicle/{vehicleId}", VEHICLE_ID)
                .header("X-Role", ADMIN_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isForbidden());
        verify(vehicleService, never()).viewVehicle(anyInt(), anyInt());
    }
    
    @Test
    void getByVehicleId_ShouldReturnNotFound_WhenVehicleMissing() throws Exception {
        // Test ResourceNotFoundException (expected HTTP 404 Not Found)
        doThrow(new ResourceNotFoundException("Vehicle not found")).when(vehicleService).viewVehicle(eq(AUTH_ID), eq(VEHICLE_ID));
        mockMvc.perform(get("/api/v1/customer/vehicle/{vehicleId}", VEHICLE_ID)
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isNotFound());
    }
 
    @Test
    void getByVehicleId_ShouldReturnForbidden_WhenAccessDenied() throws Exception {
        // Test AccessDeniedException from service (expected HTTP 403 Forbidden)
        doThrow(new AccessDeniedException("Denied")).when(vehicleService).viewVehicle(eq(AUTH_ID), eq(VEHICLE_ID));
        mockMvc.perform(get("/api/v1/customer/vehicle/{vehicleId}", VEHICLE_ID)
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isForbidden());
    }
 
    // --- getAllVehicles (GET /api/v1/customer/vehicle) ---
    @Test
    void getAllVehicles_UserRole_ShouldReturnOk() throws Exception {
        List<VehicleResponseDTO> mockList = List.of(vehicleResponseDto);
        when(vehicleService.getAllVehiclesByAuthId(eq(AUTH_ID))).thenReturn(mockList);
        mockMvc.perform(get("/api/v1/customer/vehicle")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        verify(vehicleService, times(1)).getAllVehiclesByAuthId(eq(AUTH_ID));
    }
 
    @Test
    void getAllVehicles_AdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/customer/vehicle")
                .header("X-Role", ADMIN_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isForbidden());
        verify(vehicleService, never()).getAllVehiclesByAuthId(anyInt());
    }
 
    @Test
    void getAllVehicles_ShouldReturnNotFound_WhenNoVehiclesFound() throws Exception {
        // Test ResourceNotFoundException (expected HTTP 404 Not Found)
        doThrow(new ResourceNotFoundException("No vehicles found")).when(vehicleService).getAllVehiclesByAuthId(eq(AUTH_ID));
        mockMvc.perform(get("/api/v1/customer/vehicle")
                .header("X-Role", USER_ROLE).header("X-User-Id", AUTH_ID))
                .andExpect(status().isNotFound());
    }
 
    // =================================================================
    // 👑 Admin/Specific ID Endpoints
    // =================================================================
 
    // --- getAllCustomers (GET /api/v1/customer/all) ---
    @Test
    void getAllCustomers_AdminRole_ShouldReturnOk() throws Exception {
        List<CustomerResponseDTO> mockList = List.of(customerResponseDto);
        when(customerService.getAllCustomers()).thenReturn(mockList);
        mockMvc.perform(get("/api/v1/customer/all")
                .header("X-Role", ADMIN_ROLE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        verify(customerService, times(1)).getAllCustomers();
    }
 
    @Test
    void getAllCustomers_UserRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/customer/all")
                .header("X-Role", USER_ROLE))
                .andExpect(status().isForbidden());
        verify(customerService, never()).getAllCustomers();
    }
 
 
// --- getByCustomerId (GET /api/v1/customer/{customerId}) ---
    
    // **CORRECTED TEST:** This test correctly verifies that the ADMIN role is Forbidden based on your controller's code.
    @Test
    void getByCustomerId_AdminRole_ShouldReturnForbidden() throws Exception {
        // The controller implementation currently only allows "USER" access to this endpoint.
        mockMvc.perform(get("/api/v1/customer/{customerId}", CUSTOMER_ID)
                .header("X-Role", ADMIN_ROLE))
                .andExpect(status().isForbidden());
        verify(customerService, never()).getByCustomerId(anyInt());
    }
 
    @Test
    void getByCustomerId_UserRole_ShouldReturnOk() throws Exception {
        when(customerService.getByCustomerId(eq(CUSTOMER_ID))).thenReturn(customerResponseDto);
        mockMvc.perform(get("/api/v1/customer/{customerId}", CUSTOMER_ID)
                .header("X-Role", USER_ROLE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(CUSTOMER_ID));
        verify(customerService, times(1)).getByCustomerId(eq(CUSTOMER_ID));
    }
    
    @Test
    void getByCustomerId_ShouldReturnNotFound_WhenCustomerMissing() throws Exception {
        // Test ResourceNotFoundException (expected HTTP 404 Not Found)
        doThrow(new ResourceNotFoundException("User Not found")).when(customerService).getByCustomerId(eq(CUSTOMER_ID));
        mockMvc.perform(get("/api/v1/customer/{customerId}", CUSTOMER_ID)
                .header("X-Role", USER_ROLE))
                .andExpect(status().isNotFound());
    }
}
 

 