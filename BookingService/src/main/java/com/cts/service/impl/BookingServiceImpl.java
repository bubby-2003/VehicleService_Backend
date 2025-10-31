package com.cts.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.client.CustomerClient;
import com.cts.client.MechanicClient;
import com.cts.client.ServiceCenterClient;
import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.entity.Booking;
import com.cts.entity.Booking.VerificationStatus;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.Customer;
import com.cts.pojos.ServiceCenter;
import com.cts.pojos.Vehicles;
import com.cts.repository.BookingRepository;
import com.cts.service.BookingService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository brepo;
    private final CustomerClient customerClient;
    private final ServiceCenterClient centerClient;
    private final MechanicClient mechanicClient;
    private final ModelMapper modelMapper;

    @Override
    public BookingResponseDTO createBooking(int authId,BookingRequestDTO bookingDto) {
        Customer user = customerClient.viewProfile("USER", authId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + authId));

        Vehicles vehicle = customerClient.getVehicleById(bookingDto.getVehicleId(),"USER",user.getAuthId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + bookingDto.getVehicleId()));

        ServiceCenter serviceCenter = centerClient.getCenterById(bookingDto.getCenterId(),"USER")
            .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with ID: " + bookingDto.getCenterId()));


        Booking booking = modelMapper.map(bookingDto, Booking.class);
        booking.setCustomerId(user.getId());
        booking.setVehicleId(vehicle.getVehicleId());
        booking.setCenterId(serviceCenter.getServicecenterId());
   //   booking.setMechanicId(mechanic.getId());
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(Booking.Status.UPCOMING);
        booking.setIsVerified(Booking.VerificationStatus.NO);

        Booking saved = brepo.save(booking);
        return modelMapper.map(saved, BookingResponseDTO.class);
    }

    @Override
    public BookingResponseDTO getBookingDetailsById(int id) {
        Booking book = brepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + id));
        return modelMapper.map(book, BookingResponseDTO.class);
    }

    @Override
    public boolean cancelBooking(int id) {
        Booking book = brepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + id));
        book.setStatus(Booking.Status.CANCELLED);
        brepo.save(book);
        return true;
    }

	@Override
	public BookingResponseDTO verifyBookingById(int id) {
		// TODO Auto-generated method stub
		
		return null;
	}

	@Override
	public List<BookingResponseDTO> getAllBookingByAuthId(int authId) {
	    Customer user = customerClient.viewProfile("USER", authId)
	        .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + authId));

	    List<Booking> bookings = brepo.findAllByCustomerId(user.getId());

	    return bookings.stream()
	        .map(b -> modelMapper.map(b, BookingResponseDTO.class))
	        .collect(Collectors.toList());
	}
	@Override
	public BookingResponseDTO updateVerificationStatus(int bookingId, VerificationStatus status) {
	    Booking booking = brepo.findById(bookingId)
	        .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

	    booking.setIsVerified(status);
	    Booking updated = brepo.save(booking);

	    return modelMapper.map(updated, BookingResponseDTO.class);
	}


}
