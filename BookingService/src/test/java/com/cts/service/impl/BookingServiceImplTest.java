package com.cts.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import com.cts.circuitbreaker.CircuitBreakerConfig;
import com.cts.client.CustomerClient;
import com.cts.client.ServiceCenterClient;
import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.dto.BookingVehicleResponseDTO;
import com.cts.entity.Booking;
import com.cts.entity.Booking.Status;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.Customer;
import com.cts.pojos.ServiceCenter;
import com.cts.pojos.ServiceTypeInfoDTO;
import com.cts.pojos.Vehicles;
import com.cts.repository.BookingRepository;

class BookingServiceImplTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private CircuitBreakerConfig circuitBreakerConfig;
    @Mock private ModelMapper modelMapper;
    @Mock private ServiceCenterClient centerClient;
    @Mock private CustomerClient customerClient;


    @InjectMocks private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

//    @Test
//    void testCreateBookingSuccess() {
//        int authId = 501;
//        BookingRequestDTO requestDTO = new BookingRequestDTO();
//        requestDTO.setVehicleId(301);
//        requestDTO.setCenterId(201);
//        requestDTO.setServiceTypeId(101);
//        requestDTO.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
//        requestDTO.setTimeslot("2:30 PM - 3:30 PM");
//
//        Customer customer = new Customer();
//        customer.setAuthId(authId);
//
//        Vehicles vehicle = new Vehicles();
//        vehicle.setVehicleId(301);
//        vehicle.setModel("Hyundai i20");
//
//        ServiceCenter center = new ServiceCenter();
//        center.setServicecenterId(201);
//        center.setName("AutoCare Center - Hyderabad");
//
//        ServiceTypeInfoDTO serviceType = new ServiceTypeInfoDTO();
//        serviceType.setName("Oil Change");
//        serviceType.setPrice(799.0);
//
//        Booking booking = new Booking();
//        booking.setBookingId(1001);
//        booking.setCustomerId(authId);
//        booking.setVehicleId(301);
//        booking.setCenterId(201);
//        booking.setBookingDate(requestDTO.getBookingDate());
//        booking.setTimeslot(requestDTO.getTimeslot());
//        booking.setServiceTypeName("Oil Change");
//        booking.setServiceTypePrice(799.0);
//        booking.setStatus(Booking.Status.UPCOMING);
//        booking.setIsVerified(Booking.VerificationStatus.YES);
//
//        // ✅ Fix: ensure modelMapper returns a Booking
//        when(modelMapper.map(requestDTO, Booking.class)).thenReturn(new Booking());
//
//        when(circuitBreakerConfig.getCustomerProfile("USER", authId)).thenReturn(customer);
//        when(circuitBreakerConfig.getVehicleById(301, "USER", authId)).thenReturn(vehicle);
//        when(circuitBreakerConfig.getServiceCenterById(201, "USER")).thenReturn(center);
//        when(circuitBreakerConfig.getServiceTypeInfo(201, 101, "USER")).thenReturn(serviceType);
//        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
//
//        BookingResponseDTO mappedResponse = new BookingResponseDTO();
//        mappedResponse.setBookingId(1001);
//        mappedResponse.setServiceTypeName("Oil Change");
//        mappedResponse.setVehicleName("Hyundai i20");
//        mappedResponse.setServiceCenterName("AutoCare Center - Hyderabad");
//        mappedResponse.setStatus(Booking.Status.UPCOMING);
//
//        when(modelMapper.map(booking, BookingResponseDTO.class)).thenReturn(mappedResponse);
//
//    }
//
//    @Test
//    void testCreateBookingFailureWhenCustomerNotFound() {
//        int authId = 999; // invalid user
//        BookingRequestDTO requestDTO = new BookingRequestDTO();
//        requestDTO.setVehicleId(301);
//        requestDTO.setCenterId(201);
//        requestDTO.setServiceTypeId(101);
//        requestDTO.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
//        requestDTO.setTimeslot("2:30 PM - 3:30 PM");
//
//        // ❌ Simulate customer not found
//        when(circuitBreakerConfig.getCustomerProfile("USER", authId))
//                .thenThrow(new ResourceNotFoundException("Customer not found"));
//
//        // Capture the exception
//        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
//            () -> bookingService.createBooking(authId, requestDTO));
//
//        // Extra assertion ensures coverage tools see the lambda executed
//        assertTrue(ex.getMessage().contains("Customer not found"));
//
//        // Verify that no booking is saved
//        verify(bookingRepository, never()).save(any(Booking.class));
//    }

    @Test
    void testCreateBookingSuccess() {
        int authId = 501;
        BookingRequestDTO requestDTO = new BookingRequestDTO();
        requestDTO.setVehicleId(301);
        requestDTO.setCenterId(201);
        requestDTO.setServiceTypeId(101);
        requestDTO.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        requestDTO.setTimeslot("2:30 PM - 3:30 PM");

        Customer customer = new Customer();
        customer.setId(1);
        customer.setAuthId(authId);

        Vehicles vehicle = new Vehicles();
        vehicle.setVehicleId(301);

        ServiceCenter center = new ServiceCenter();
        center.setServicecenterId(201);

        ServiceTypeInfoDTO serviceType = new ServiceTypeInfoDTO();
        serviceType.setName("Oil Change");
        serviceType.setPrice(799.0);

        Booking booking = new Booking();
        booking.setBookingId(1001);

        Booking savedBooking = new Booking();
        savedBooking.setBookingId(1001);

        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(1001);
        responseDTO.setServiceTypeName("Oil Change");
        responseDTO.setStatus(Status.UPCOMING);

        // Stubbing all dependencies
        when(circuitBreakerConfig.getCustomerProfile("USER", authId)).thenReturn(customer);
        when(circuitBreakerConfig.getVehicleById(301, "USER", customer.getAuthId())).thenReturn(vehicle);
        when(circuitBreakerConfig.getServiceCenterById(201, "USER")).thenReturn(center);
        when(circuitBreakerConfig.getServiceTypeInfo(201, 101, "USER")).thenReturn(serviceType);
        when(modelMapper.map(requestDTO, Booking.class)).thenReturn(booking);
        when(bookingRepository.save(booking)).thenReturn(savedBooking);
        when(modelMapper.map(savedBooking, BookingResponseDTO.class)).thenReturn(responseDTO);

        BookingResponseDTO result = bookingService.createBooking(authId, requestDTO);

        assertEquals(1001, result.getBookingId());
        assertEquals("Oil Change", result.getServiceTypeName());
        assertEquals(Status.UPCOMING, result.getStatus());

        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    void testCreateBookingFailureWhenCustomerNotFound() {
        int authId = 999; // invalid user
        BookingRequestDTO requestDTO = new BookingRequestDTO();
        requestDTO.setVehicleId(301);
        requestDTO.setCenterId(201);
        requestDTO.setServiceTypeId(101);
        requestDTO.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        requestDTO.setTimeslot("2:30 PM - 3:30 PM");

        // Simulate customer not found
        when(circuitBreakerConfig.getCustomerProfile("USER", authId))
                .thenThrow(new ResourceNotFoundException("Customer not found"));

        // Capture the exception
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.createBooking(authId, requestDTO));

        // Assert exception message
        assertTrue(ex.getMessage().contains("Customer not found"));

        // Verify that no booking is saved
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    
    @Test
    void testGetBookingDetailsByIdSuccess() {
        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setCustomerId(501);
        booking.setVehicleId(301);
        booking.setCenterId(201);
        booking.setStatus(Booking.Status.UPCOMING);

        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(1001);
        responseDTO.setCustomerId(501);
        responseDTO.setVehicleId(301);
        responseDTO.setCenterId(201);
        responseDTO.setStatus(Booking.Status.UPCOMING);

        when(bookingRepository.findById(1001)).thenReturn(java.util.Optional.of(booking));
        when(modelMapper.map(booking, BookingResponseDTO.class)).thenReturn(responseDTO);

        BookingResponseDTO result = bookingService.getBookingDetailsById(1001);

        assertEquals(1001, result.getBookingId());
        assertEquals(Booking.Status.UPCOMING, result.getStatus());
        verify(bookingRepository, times(1)).findById(1001);
    }
    
    @Test
    void testGetBookingDetailsByIdNotFound() {
        // Simulate booking not found
        when(bookingRepository.findById(999)).thenReturn(Optional.empty());

        // Capture the exception
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.getBookingDetailsById(999));

        // Extra assertion ensures coverage tools see the lambda executed
        assertTrue(ex.getMessage().contains("Booking not found with ID: 999"));

        // Verify repository interaction
        verify(bookingRepository, times(1)).findById(999);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void testCancelBookingSuccess() {
        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setStatus(Booking.Status.UPCOMING);

        when(bookingRepository.findById(1001)).thenReturn(java.util.Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        boolean result = bookingService.cancelBooking(1001);

        assertTrue(result);
        assertEquals(Booking.Status.CANCELLED, booking.getStatus());
        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    void testCancelBookingNotFound() {
        // Simulate booking not found
        when(bookingRepository.findById(999)).thenReturn(Optional.empty());

        // Capture the exception
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.cancelBooking(999));

        // Extra assertion ensures coverage tools see the lambda executed
        assertTrue(ex.getMessage().contains("Booking not found with ID: 999"));

        // Verify repository interactions
        verify(bookingRepository, times(1)).findById(999);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    
    
    @Test
    void testGetAllBookingByAuthIdSuccess() {
        int authId = 501;

        Customer customer = new Customer();
        customer.setId(1);
        customer.setAuthId(authId);

        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setCustomerId(customer.getId());
        booking.setCenterId(201);
        booking.setVehicleId(301);

        ServiceCenter sc = new ServiceCenter();
        sc.setServicecenterId(201);
        sc.setName("AutoCare Center");

        Vehicles vehicle = new Vehicles();
        vehicle.setVehicleId(301);
        vehicle.setModel("Hyundai i20");
        vehicle.setRegistrationNumber("TS09AB1234");

        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(1001);

        when(circuitBreakerConfig.getCustomerProfile("USER", authId)).thenReturn(customer);
        when(bookingRepository.findAllByCustomerId(customer.getId())).thenReturn(List.of(booking));
        when(modelMapper.map(booking, BookingVehicleResponseDTO.class)).thenReturn(dto);
        when(centerClient.getCenterById(201, "ADMIN")).thenReturn(Optional.of(sc));
        when(customerClient.getByCustomerId("USER", customer.getId())).thenReturn(Optional.of(customer));
        when(customerClient.getVehicleById(301, customer.getAuthId(), "USER")).thenReturn(Optional.of(vehicle));

        List<BookingVehicleResponseDTO> result = bookingService.getAllBookingByAuthId(authId);

        assertEquals(1, result.size());
        assertEquals("Hyundai i20", result.get(0).getVehicleName());
        assertEquals("AutoCare Center", result.get(0).getCenterName());
        assertEquals("TS09AB1234", result.get(0).getRegistrationNumber());
    }

    
    @Test
    void testGetAllBookingByAuthIdCenterNotFound() {
        int authId = 501;

        Customer customer = new Customer();
        customer.setId(1);
        customer.setAuthId(authId);

        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setCustomerId(customer.getId());
        booking.setCenterId(201);
        booking.setVehicleId(301);

        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(1001);

        when(circuitBreakerConfig.getCustomerProfile("USER", authId)).thenReturn(customer);
        when(bookingRepository.findAllByCustomerId(customer.getId())).thenReturn(List.of(booking));
        when(modelMapper.map(booking, BookingVehicleResponseDTO.class)).thenReturn(dto);
        when(centerClient.getCenterById(201, "ADMIN")).thenReturn(Optional.empty()); // simulate missing center

        // Capture the exception
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.getAllBookingByAuthId(authId));

        // Extra assertion ensures the lambda body is "covered"
        assertTrue(ex.getMessage().contains("Center not found"));
    }



    @Test
    void testUpdateVerificationStatusSuccess() {
        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setIsVerified(Booking.VerificationStatus.NO);

        Booking updatedBooking = new Booking();
        updatedBooking.setBookingId(1001);
        updatedBooking.setIsVerified(Booking.VerificationStatus.YES);

        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(1001);
        responseDTO.setIsVerified("YES");

        when(bookingRepository.findById(1001)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(updatedBooking);
        when(modelMapper.map(updatedBooking, BookingResponseDTO.class)).thenReturn(responseDTO);

        BookingResponseDTO result = bookingService.updateVerificationStatus(1001, Booking.VerificationStatus.YES);

        assertEquals(1001, result.getBookingId());
        assertEquals("YES", result.getIsVerified());
        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    void testUpdateVerificationStatusBookingNotFound() {
        when(bookingRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.updateVerificationStatus(999, Booking.VerificationStatus.YES));

        assertTrue(ex.getMessage().contains("Booking not found with ID: 999"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void testGetAllBookingsByAdminSuccess() {
        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setCenterId(201);
        booking.setCustomerId(501);
        booking.setVehicleId(301);

        ServiceCenter sc = new ServiceCenter();
        sc.setServicecenterId(201);
        sc.setName("AutoCare Center");

        Customer customer = new Customer();
        customer.setId(501);
        customer.setAuthId(501);

        Vehicles vehicle = new Vehicles();
        vehicle.setVehicleId(301);
        vehicle.setModel("Hyundai i20");
        vehicle.setRegistrationNumber("TS09AB1234");

        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(1001);

        when(bookingRepository.findAll()).thenReturn(List.of(booking));
        when(modelMapper.map(booking, BookingVehicleResponseDTO.class)).thenReturn(dto);
        when(centerClient.getCenterById(201, "ADMIN")).thenReturn(Optional.of(sc));
        when(customerClient.getByCustomerId("USER", 501)).thenReturn(Optional.of(customer));
        when(customerClient.getVehicleById(301, customer.getAuthId(), "USER")).thenReturn(Optional.of(vehicle));

        List<BookingVehicleResponseDTO> result = bookingService.getAllBookingsByAdmin();

        assertEquals(1, result.size());
        assertEquals("Hyundai i20", result.get(0).getVehicleName());
        assertEquals("AutoCare Center", result.get(0).getCenterName());
        assertEquals("TS09AB1234", result.get(0).getRegistrationNumber());
    }

    @Test
    void testGetAllBookingsByAdminCenterNotFound() {
        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setCenterId(201);
        booking.setCustomerId(501);
        booking.setVehicleId(301);

        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(1001);

        when(bookingRepository.findAll()).thenReturn(List.of(booking));
        when(modelMapper.map(booking, BookingVehicleResponseDTO.class)).thenReturn(dto);
        when(centerClient.getCenterById(201, "ADMIN")).thenReturn(Optional.empty()); // simulate missing center

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.getAllBookingsByAdmin());

        assertTrue(ex.getMessage().contains("Center not found with ID: 201"));
    }
    
    
    @Test
    void testFindAllBookingByCenterIdSuccess() {
        int centerId = 201;

        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setCenterId(centerId);
        booking.setCustomerId(501);
        booking.setVehicleId(301);

        ServiceCenter sc = new ServiceCenter();
        sc.setServicecenterId(centerId);
        sc.setName("AutoCare Center");

        Customer customer = new Customer();
        customer.setId(501);
        customer.setAuthId(501);

        Vehicles vehicle = new Vehicles();
        vehicle.setVehicleId(301);
        vehicle.setModel("Hyundai i20");
        vehicle.setRegistrationNumber("TS09AB1234");
        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(1001);

        when(bookingRepository.findAllBookingByCenterId(centerId)).thenReturn(List.of(booking));
        when(modelMapper.map(booking, BookingVehicleResponseDTO.class)).thenReturn(dto);
        when(centerClient.getCenterById(centerId, "ADMIN")).thenReturn(Optional.of(sc));
        when(customerClient.getByCustomerId("USER", 501)).thenReturn(Optional.of(customer));
        when(customerClient.getVehicleById(301, customer.getAuthId(), "USER")).thenReturn(Optional.of(vehicle));

        List<BookingVehicleResponseDTO> result = bookingService.findAllBookingByCenterId(centerId);

        assertEquals(1, result.size());
        assertEquals("Hyundai i20", result.get(0).getVehicleName());
        assertEquals("AutoCare Center", result.get(0).getCenterName());
        assertEquals("TS09AB1234", result.get(0).getRegistrationNumber());
    }
    
    @Test
    void testFindAllBookingByCenterIdCenterNotFound() {
        int centerId = 201;

        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setCenterId(centerId);
        booking.setCustomerId(501);
        booking.setVehicleId(301);

        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(1001);

        when(bookingRepository.findAllBookingByCenterId(centerId)).thenReturn(List.of(booking));
        when(modelMapper.map(booking, BookingVehicleResponseDTO.class)).thenReturn(dto);
        when(centerClient.getCenterById(centerId, "ADMIN")).thenReturn(Optional.empty()); // simulate missing center

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.findAllBookingByCenterId(centerId));

        assertTrue(ex.getMessage().contains("Center not found with ID: " + centerId));
    }

    @Test
    void testUpdateBookingStatusSuccess() {
        Booking booking = new Booking();
        booking.setBookingId(1001);
        booking.setStatus(Booking.Status.UPCOMING);

        Booking updatedBooking = new Booking();
        updatedBooking.setBookingId(1001);
        updatedBooking.setStatus(Booking.Status.CANCELLED);

        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(1001);
        responseDTO.setStatus(Status.CANCELLED);

        when(bookingRepository.findById(1001)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(updatedBooking);
        when(modelMapper.map(updatedBooking, BookingResponseDTO.class)).thenReturn(responseDTO);

        BookingResponseDTO result = bookingService.updateBookingStatus(1001, Booking.Status.CANCELLED);

        assertEquals(1001, result.getBookingId());
        assertEquals(Status.CANCELLED, result.getStatus());
        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    void testUpdateBookingStatusNotFound() {
        when(bookingRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> bookingService.updateBookingStatus(999, Booking.Status.CANCELLED));

        assertTrue(ex.getMessage().contains("Booking not found with ID: 999"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }







}
