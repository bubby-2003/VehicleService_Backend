package com.cts.service;

import java.util.List;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.dto.BookingVehicleResponseDTO;
import com.cts.entity.Booking.Status;
import com.cts.entity.Booking.VerificationStatus;


public interface BookingService {
    BookingResponseDTO createBooking(int authId,BookingRequestDTO bookingDto);
    BookingResponseDTO getBookingDetailsById(int id);
    boolean cancelBooking(int id);
//	BookingResponseDTO verifyBookingById(int id);
	List<BookingVehicleResponseDTO> getAllBookingByAuthId(int authId);
	BookingResponseDTO updateVerificationStatus(int bookingId, VerificationStatus status);
	List<BookingVehicleResponseDTO> getAllBookingsByAdmin();
	List<BookingVehicleResponseDTO> findAllBookingByCenterId(int centerId);
	BookingResponseDTO updateBookingStatus(int id, Status status);

}
