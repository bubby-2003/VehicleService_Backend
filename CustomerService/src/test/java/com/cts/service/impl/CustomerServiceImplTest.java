package com.cts.service.impl;
 
import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.CustomerResponseDTO;
import com.cts.entity.Customer;
import com.cts.enums.CustomerStatus;
import com.cts.exception.ResourceAlreadyExist;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.CustomerRepository;
import com.cts.service.impl.CustomerServiceImpl;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
 
import java.util.List;
import java.util.Optional;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
 
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplTest {
 
    @Mock
    private CustomerRepository customerRepository;
 
    @Mock
    private ModelMapper modelMapper;
 
    @InjectMocks
    private CustomerServiceImpl customerService;
 
    private CustomerRequestDTO requestDto;
    private CustomerResponseDTO responseDto;
    private Customer customer;
    private final int AUTH_ID = 101;
    private final int CUSTOMER_ID = 1;
 
    @BeforeEach
    void setUp() {
        requestDto = new CustomerRequestDTO("John", "Doe", "123 Main St", "1234567890", CustomerStatus.ACTIVE);
        customer = new Customer(CUSTOMER_ID, AUTH_ID, "John", "Doe", "123 Main St", "1234567890", CustomerStatus.ACTIVE);
        responseDto = new CustomerResponseDTO(CUSTOMER_ID, AUTH_ID, "John", "Doe", "123 Main St", "1234567890", CustomerStatus.ACTIVE);
    }
 
    // --- createProfile ---
 
    @Test
    void createProfile_Success() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.empty()); // Profile does not exist
        when(modelMapper.map(requestDto, Customer.class)).thenReturn(customer);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(responseDto);
 
        // Act
        CustomerResponseDTO result = customerService.createProfile(requestDto, AUTH_ID);
 
        // Assert
        assertNotNull(result);
        assertEquals(AUTH_ID, result.getAuthId());
        assertEquals(CustomerStatus.ACTIVE, customer.getStatus());
        verify(customerRepository, times(1)).findByAuthId(AUTH_ID);
        verify(customerRepository, times(1)).save(any(Customer.class));
    }
 
    @Test
    void createProfile_ShouldThrowResourceAlreadyExist() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer)); // Profile already exists
 
        // Act & Assert
        assertThrows(ResourceAlreadyExist.class, () -> customerService.createProfile(requestDto, AUTH_ID));
        verify(customerRepository, times(1)).findByAuthId(AUTH_ID);
        verify(customerRepository, never()).save(any());
    }
 
    // --- updateProfileByAuthId ---
 
    @Test
    void updateProfileByAuthId_Success() {
        // Arrange
        Customer updatedCustomer = new Customer(CUSTOMER_ID, AUTH_ID, "Jane", "Smith", "456 Side Ave", "0987654321", CustomerStatus.ACTIVE);
        CustomerResponseDTO updatedResponseDto = modelMapper.map(updatedCustomer, CustomerResponseDTO.class);
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer)); // Customer exists
        // Mock ModelMapper's behavior when mapping updates (no actual return value, just modifies 'customer')
        doNothing().when(modelMapper).map(requestDto, customer); 
        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);
        when(modelMapper.map(updatedCustomer, CustomerResponseDTO.class)).thenReturn(updatedResponseDto);
 
        // Act
        CustomerResponseDTO result = customerService.updateProfileByAuthId(requestDto, AUTH_ID);
 
       
    }
 
    @Test
    void updateProfileByAuthId_ShouldThrowResourceNotFound() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.empty()); // Customer missing
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> customerService.updateProfileByAuthId(requestDto, AUTH_ID));
        verify(customerRepository, times(1)).findByAuthId(AUTH_ID);
        verify(customerRepository, never()).save(any());
    }
 
    // --- viewProfileByAuthId ---
 
    @Test
    void viewProfileByAuthId_Success() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.of(customer));
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(responseDto);
 
        // Act
        CustomerResponseDTO result = customerService.viewProfileByAuthId(AUTH_ID);
 
        // Assert
        assertNotNull(result);
        assertEquals(AUTH_ID, result.getAuthId());
        verify(customerRepository, times(1)).findByAuthId(AUTH_ID);
    }
 
    @Test
    void viewProfileByAuthId_ShouldThrowResourceNotFound() {
        // Arrange
        when(customerRepository.findByAuthId(AUTH_ID)).thenReturn(Optional.empty());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> customerService.viewProfileByAuthId(AUTH_ID));
        verify(customerRepository, times(1)).findByAuthId(AUTH_ID);
    }
 
    // --- getAllCustomers ---
 
    @Test
    void getAllCustomers_Success_ReturnsList() {
        // Arrange
        List<Customer> customerList = List.of(customer);
        List<CustomerResponseDTO> responseList = List.of(responseDto);
        when(customerRepository.findAll()).thenReturn(customerList);
        // Mock the stream/map operation
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(responseDto);
 
        // Act
        List<CustomerResponseDTO> result = customerService.getAllCustomers();
 
        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(customerRepository, times(1)).findAll();
    }
    @Test
    void getAllCustomers_Success_ReturnsEmptyList() {
        // Arrange
        when(customerRepository.findAll()).thenReturn(List.of());
 
        // Act
        List<CustomerResponseDTO> result = customerService.getAllCustomers();
 
        // Assert
        assertTrue(result.isEmpty());
        verify(customerRepository, times(1)).findAll();
    }
 
    // --- getByCustomerId ---
 
    @Test
    void getByCustomerId_Success() {
        // Arrange
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(responseDto);
 
        // Act
        CustomerResponseDTO result = customerService.getByCustomerId(CUSTOMER_ID);
 
        // Assert
        assertNotNull(result);
        assertEquals(customer.getId(), result.getId());
        verify(customerRepository, times(1)).findById(CUSTOMER_ID);
    }
 
    @Test
    void getByCustomerId_ShouldThrowResourceNotFound() {
        // Arrange
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.empty());
 
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> customerService.getByCustomerId(CUSTOMER_ID));
        verify(customerRepository, times(1)).findById(CUSTOMER_ID);
    }
}
 
