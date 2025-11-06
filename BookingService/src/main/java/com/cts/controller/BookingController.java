package com.cts.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.dto.BookingStatusRequest;
import com.cts.dto.BookingVehicleResponseDTO;
import com.cts.dto.BookingVerificationUpdateDTO;
import com.cts.service.BookingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "Booking Management", description = "Create Web APIs for Making Appointments")
@AllArgsConstructor
public class BookingController {

    private final BookingService sbook;

    @Operation(
        summary = "Create a new booking",
        description = "Creates a new booking record with the provided booking details"
    )
    @PostMapping
    public ResponseEntity<BookingResponseDTO> createBook(@RequestBody @Valid BookingRequestDTO bookingDto, @RequestHeader("X-User-Id") int authId,
            @RequestHeader("X-Role") String role) {
    	
    	if ("USER".equals(role)) {
            
            BookingResponseDTO responseDto = sbook.createBooking(authId,bookingDto);
            return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }
    
    @Operation(
            summary = "View All booking details",
            description = "Fetches booking details By Auth id"
        )
        @GetMapping
        public ResponseEntity<List<BookingVehicleResponseDTO>> viewAllBookings(@Valid @RequestHeader("X-User-Id") int authId,
                @RequestHeader("X-Role") String role) {
        	if ("USER".equals(role)) {
            List<BookingVehicleResponseDTO> responseDto = sbook.getAllBookingByAuthId(authId);
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        	}
        	else {
        		return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        	}
        }

    @Operation(
            summary = "View All booking details By Admin",
            description = "Fetches booking details By Admin"
        )
        @GetMapping("/all")
        public ResponseEntity<List<BookingVehicleResponseDTO>> viewAllBookingsByAdmin(@RequestHeader("X-Role") String role) {
        	if ("ADMIN".equals(role)) {
            List<BookingVehicleResponseDTO> responseDto = sbook.getAllBookingsByAdmin();
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        	}
        	else {
        		return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        	}
        }

    @Operation(
        summary = "View booking details",
        description = "Fetches booking details by booking ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> viewBook(@Valid @PathVariable int id,@RequestHeader("X-User-Id") int authId,
            @RequestHeader("X-Role") String role) {
    	if ("USER".equals(role)) {
        BookingResponseDTO responseDto = sbook.getBookingDetailsById(id);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    	}
    	else {
    		return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    	}
    }
    
    @Operation(
            summary = "View booking details",
            description = "Fetches booking details by booking ID"
        )
        @GetMapping("/center/{centerId}")
        public ResponseEntity<List<BookingVehicleResponseDTO>> getBookingByCenterId(@Valid @PathVariable int centerId,@RequestHeader("X-User-Id") int authId,
                @RequestHeader("X-Role") String role) {
        	if ("MECHANIC".equals(role)) {
            List<BookingVehicleResponseDTO> responseDto = sbook.findAllBookingByCenterId(centerId);
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        	}
        	else {
        		return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        	}
        }
    

    @Operation(
        summary = "Cancel a booking",
        description = "Cancels a booking by booking ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBook(@Valid @PathVariable int id,@RequestHeader("X-User-Id") int authId,
            @RequestHeader("X-Role") String role) {
        boolean isCanceled = sbook.cancelBooking(id);

        if ("USER".equals(role)) {
	        if (isCanceled) {
	            return new ResponseEntity<>("Booking with ID " + id + " has been successfully canceled.", HttpStatus.OK);
	        } else {
	            return new ResponseEntity<>("Could not cancel booking with ID " + id, HttpStatus.INTERNAL_SERVER_ERROR);
	        }
        }
        
        else {
        	return new ResponseEntity<>("UNAUTHORIZED",HttpStatus.UNAUTHORIZED);
        }
    }
    
    @PatchMapping("/{id}/verify")
    public ResponseEntity<?> updateBookingVerification(@Valid @PathVariable int id,
                                                       @RequestBody BookingVerificationUpdateDTO request,
                                                       @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            BookingResponseDTO updated = sbook.updateVerificationStatus(id, request.getIsVerified());
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Access denied.");
        }
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateBookingStatus(@Valid @PathVariable int id,
                                                       @RequestBody BookingStatusRequest request,
                                                       @RequestHeader("X-Role") String role) {
        if ("MECHANIC".equals(role)) {
            BookingResponseDTO updated = sbook.updateBookingStatus(id, request.getStatus());
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Access denied.");
        }
    }
}
