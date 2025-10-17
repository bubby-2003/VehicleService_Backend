package com.cts.controller;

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
    public ResponseEntity<BookingResponseDTO> createBook(@RequestBody @Valid BookingRequestDTO bookingDto) {
        BookingResponseDTO responseDto = sbook.createBooking(bookingDto);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @Operation(
        summary = "View booking details",
        description = "Fetches booking details by booking ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> viewBook(@PathVariable Integer id) {
        BookingResponseDTO responseDto = sbook.getBookingDetailsById(id);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @Operation(
        summary = "Cancel a booking",
        description = "Cancels a booking by booking ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletBook(@PathVariable Integer id) {
        boolean isCanceled = sbook.cancelBooking(id);

        if (isCanceled) {
            return new ResponseEntity<>("Booking with ID " + id + " has been successfully canceled.", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Could not cancel booking with ID " + id, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
