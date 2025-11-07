package com.cts.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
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
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.dto.BookingStatusRequest;
import com.cts.dto.BookingVehicleResponseDTO;
import com.cts.dto.BookingVerificationUpdateDTO;
import com.cts.entity.Booking.Status;
import com.cts.entity.Booking.VerificationStatus;
import com.cts.exception.GlobalExceptionHandler;
import com.cts.service.BookingService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(BookingController.class)
public class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean   // ✅ Correct annotation
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateBooking_Positive() throws Exception {
        BookingRequestDTO requestDTO = new BookingRequestDTO();
        requestDTO.setVehicleId(301);
        requestDTO.setCenterId(201);
        requestDTO.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        requestDTO.setTimeslot("2:30 PM - 3:30 PM");

        BookingResponseDTO responseDTO = new BookingResponseDTO(
            1001, 501, 301, 201,
            LocalDateTime.of(2025, 11, 10, 14, 30),
            "2:30 PM - 3:30 PM",
            "Oil Change", 799.0,
            LocalDateTime.now(),
            "Yes", Status.COMPLETED,
            "AutoCare Center - Hyderabad", "Hyundai i20"
        );

        Mockito.when(bookingService.createBooking(eq(501), any(BookingRequestDTO.class)))
               .thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/bookings")   // ✅Correct endpoint
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO))
                .header("X-User-Id", "501")
                .header("X-Role", "USER"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.bookingId").value(1001))
            .andExpect(jsonPath("$.status").value("COMPLETED"));
    }


    @Test
    void testCreateBooking_UnauthorizedRole() throws Exception {
         BookingRequestDTO requestDTO = new BookingRequestDTO();

         mockMvc.perform(post("/api/v1/bookings")
                 .contentType(MediaType.APPLICATION_JSON)
                 .content(objectMapper.writeValueAsString(requestDTO))
                 .header("X-User-Id", "501")
                 .header("X-Role", "ADMIN"))
             .andExpect(status().isUnauthorized());
     }
    
    @Test
    void testViewAllBookings_Positive() throws Exception {
        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(1001);
        dto.setCustomerId(501);
        dto.setVehicleId(301);
        dto.setCenterId(201);
        dto.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        dto.setTimeslot("2:30 PM - 3:30 PM");
        dto.setServiceTypeName("Oil Change");
        dto.setServiceTypePrice(799.0);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setIsVerified("Yes");
        dto.setStatus(Status.COMPLETED);
        dto.setCenterName("AutoCare Center - Hyderabad");
        dto.setVehicleName("Hyundai i20");
        dto.setRegistrationNumber("TS09AB1234");
        dto.setVehicleType(BookingVehicleResponseDTO.VehicleType.CAR);

        List<BookingVehicleResponseDTO> responseList = List.of(dto);

        Mockito.when(bookingService.getAllBookingByAuthId(501))
               .thenReturn(responseList);

        mockMvc.perform(get("/api/v1/bookings")
                .header("X-User-Id", "501")
                .header("X-Role", "USER"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].bookingId").value(1001))
            .andExpect(jsonPath("$[0].status").value("COMPLETED"))
            .andExpect(jsonPath("$[0].vehicleName").value("Hyundai i20"));
    }

    @Test
    void testViewAllBookings_Negative_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/bookings")
                .header("X-User-Id", "501")
                .header("X-Role", "ADMIN"))   // not "USER"
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isUnauthorized());
    }

    @Test
    void testViewAllBookingsByAdmin_Positive() throws Exception {
        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(2001);
        dto.setCustomerId(501);
        dto.setVehicleId(301);
        dto.setCenterId(201);
        dto.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        dto.setTimeslot("2:30 PM - 3:30 PM");
        dto.setServiceTypeName("Tyre Replacement");
        dto.setServiceTypePrice(2500.0);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setIsVerified("Yes");
        dto.setStatus(Status.UPCOMING);
        dto.setCenterName("AutoCare Center - Chennai");
        dto.setVehicleName("Honda City");
        dto.setRegistrationNumber("TN09XY1234");
        dto.setVehicleType(BookingVehicleResponseDTO.VehicleType.CAR);

        List<BookingVehicleResponseDTO> responseList = List.of(dto);

        Mockito.when(bookingService.getAllBookingsByAdmin())
               .thenReturn(responseList);

        mockMvc.perform(get("/api/v1/bookings/all")
                .header("X-Role", "ADMIN"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].bookingId").value(2001))
            .andExpect(jsonPath("$[0].status").value("UPCOMING"))
            .andExpect(jsonPath("$[0].vehicleName").value("Honda City"));
    }

    @Test
    void testViewAllBookingsByAdmin_Negative_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/all")
                .header("X-Role", "USER"))   // not ADMIN
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    void testViewBooking_Positive() throws Exception {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setBookingId(1001);
        dto.setCustomerId(501);
        dto.setVehicleId(301);
        dto.setCenterId(201);
        dto.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        dto.setTimeslot("2:30 PM - 3:30 PM");
        dto.setServiceTypeName("Oil Change");
        dto.setServiceTypePrice(799.0);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setIsVerified("Yes");
        dto.setStatus(Status.COMPLETED);
        dto.setServiceCenterName("AutoCare Center - Hyderabad");
        dto.setVehicleName("Hyundai i20");

        Mockito.when(bookingService.getBookingDetailsById(1001))
               .thenReturn(dto);

        mockMvc.perform(get("/api/v1/bookings/{id}", 1001)
                .header("X-User-Id", "501")
                .header("X-Role", "USER"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.bookingId").value(1001))
            .andExpect(jsonPath("$.status").value("COMPLETED"))
            .andExpect(jsonPath("$.vehicleName").value("Hyundai i20"));
    }

    
    @Test
    void testViewBooking_Negative_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/{id}", 1001)
                .header("X-User-Id", "501")
                .header("X-Role", "ADMIN"))   // not USER
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isUnauthorized());
    }



    @Test
    void testGetBookingByCenterId_Positive() throws Exception {
        BookingVehicleResponseDTO dto = new BookingVehicleResponseDTO();
        dto.setBookingId(2001);
        dto.setCustomerId(501);
        dto.setVehicleId(301);
        dto.setCenterId(201);
        dto.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        dto.setTimeslot("2:30 PM - 3:30 PM");
        dto.setServiceTypeName("Tyre Replacement");
        dto.setServiceTypePrice(2500.0);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setIsVerified("Yes");
        dto.setStatus(Status.COMPLETED);
        dto.setCenterName("AutoCare Center - Chennai");
        dto.setVehicleName("Honda City");
        dto.setRegistrationNumber("TN09XY1234");
        dto.setVehicleType(BookingVehicleResponseDTO.VehicleType.CAR);

        List<BookingVehicleResponseDTO> responseList = List.of(dto);

        Mockito.when(bookingService.findAllBookingByCenterId(201))
               .thenReturn(responseList);

        mockMvc.perform(get("/api/v1/bookings/center/{centerId}", 201)
                .header("X-User-Id", "501")
                .header("X-Role", "MECHANIC"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].bookingId").value(2001))
            .andExpect(jsonPath("$[0].status").value("COMPLETED"));
    }

    @Test
    void testGetBookingByCenterId_Negative_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/center/{centerId}", 201)
                .header("X-User-Id", "501")
                .header("X-Role", "USER"))   // not MECHANIC
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isUnauthorized());
    }

    
    @Test
    void testCancelBooking_Positive() throws Exception {
        Mockito.when(bookingService.cancelBooking(1001)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/bookings/{id}", 1001)
                .header("X-User-Id", "501")
                .header("X-Role", "USER"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(content().string("Booking with ID 1001 has been successfully canceled."));
    }

    @Test
    void testCancelBooking_Negative_Unauthorized() throws Exception {
        mockMvc.perform(delete("/api/v1/bookings/{id}", 1001)
                .header("X-User-Id", "501")
                .header("X-Role", "ADMIN"))   // not USER
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("UNAUTHORIZED"));
    }

    
    @Test
    void testUpdateBookingVerification_Positive() throws Exception {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setBookingId(1001);
        dto.setCustomerId(501);
        dto.setVehicleId(301);
        dto.setCenterId(201);
        dto.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        dto.setTimeslot("2:30 PM - 3:30 PM");
        dto.setServiceTypeName("Oil Change");
        dto.setServiceTypePrice(799.0);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setIsVerified("Yes");
        dto.setStatus(Status.COMPLETED);
        dto.setServiceCenterName("AutoCare Center - Hyderabad");
        dto.setVehicleName("Hyundai i20");

        BookingVerificationUpdateDTO request = new BookingVerificationUpdateDTO();
        request.setIsVerified(VerificationStatus.YES);

        Mockito.when(bookingService.updateVerificationStatus(1001, VerificationStatus.YES))
               .thenReturn(dto);

        mockMvc.perform(patch("/api/v1/bookings/{id}/verify", 1001)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-Role", "ADMIN"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isVerified").value("Yes"))
            .andExpect(jsonPath("$.status").value("COMPLETED"));
    }
    
    @Test
    void testUpdateBookingVerification_Negative_Unauthorized() throws Exception {
        BookingVerificationUpdateDTO request = new BookingVerificationUpdateDTO();
        request.setIsVerified(VerificationStatus.YES);

        mockMvc.perform(patch("/api/v1/bookings/{id}/verify", 1001)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-Role", "USER"))   // not ADMIN
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("Access denied."));
    }

    @Test
    void testUpdateBookingStatus_Positive() throws Exception {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setBookingId(1001);
        dto.setCustomerId(501);
        dto.setVehicleId(301);
        dto.setCenterId(201);
        dto.setBookingDate(LocalDateTime.of(2025, 11, 10, 14, 30));
        dto.setTimeslot("2:30 PM - 3:30 PM");
        dto.setServiceTypeName("Oil Change");
        dto.setServiceTypePrice(799.0);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setIsVerified("Yes");
        dto.setStatus(Status.COMPLETED);
        dto.setServiceCenterName("AutoCare Center - Hyderabad");
        dto.setVehicleName("Hyundai i20");

        BookingStatusRequest request = new BookingStatusRequest();
        request.setStatus(Status.COMPLETED);

        Mockito.when(bookingService.updateBookingStatus(1001, Status.COMPLETED))
               .thenReturn(dto);

        mockMvc.perform(patch("/api/v1/bookings/{id}/status", 1001)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-Role", "MECHANIC"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void testUpdateBookingStatus_Negative_Unauthorized() throws Exception {
        BookingStatusRequest request = new BookingStatusRequest();
        request.setStatus(Status.COMPLETED);

        mockMvc.perform(patch("/api/v1/bookings/{id}/status", 1001)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-Role", "USER"))   // not MECHANIC
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("Access denied."));
    }

    @Test
    void testCancelBooking_InternalServerError() throws Exception {
        // Arrange: mock service to return false (cancellation failed)
        Mockito.when(bookingService.cancelBooking(1001)).thenReturn(false);

        // Act & Assert
        mockMvc.perform(delete("/api/v1/bookings/{id}", 1001)
                .header("X-User-Id", "501")
                .header("X-Role", "USER"))
            .andDo(MockMvcResultHandlers.print())
            .andExpect(status().isInternalServerError())
            .andExpect(content().string("Could not cancel booking with ID 1001"));
    }


    

}
