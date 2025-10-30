package com.cts.service;

import java.util.List;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;

public interface BookingService {
    BookingResponseDTO createBooking(int authId,BookingRequestDTO bookingDto);
    BookingResponseDTO getBookingDetailsById(int id);
    boolean cancelBooking(int id);
	BookingResponseDTO verifyBookingById(int id);
	List<BookingResponseDTO> getAllBookingByAuthId(int authId);
}
