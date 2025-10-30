package com.cts.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.service.BookingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/bookings")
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
        public ResponseEntity<List<BookingResponseDTO>> viewAllBookings(@RequestHeader("X-User-Id") int authId,
                @RequestHeader("X-Role") String role) {
        	if ("USER".equals(role)) {
            List<BookingResponseDTO> responseDto = sbook.getAllBookingByAuthId(authId);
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
    public ResponseEntity<BookingResponseDTO> viewBook(@PathVariable int id,@RequestHeader("X-User-Id") int authId,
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
        summary = "Cancel a booking",
        description = "Cancels a booking by booking ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBook(@PathVariable int id,@RequestHeader("X-User-Id") int authId,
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
    @PatchMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> verifyBooking(@PathVariable int id,@RequestHeader("X-User-Id") int authId,
            @RequestHeader("X-Role") String role){
    	if ("ADMIN".equals(role)) {
            BookingResponseDTO responseDto = sbook.verifyBookingById(id);
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        	}
        	else {
        		return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        	}
    }
}
