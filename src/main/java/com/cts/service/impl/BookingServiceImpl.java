package com.cts.service.impl;

import java.time.LocalDateTime;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.entity.Booking;
import com.cts.entity.Mechanic;
import com.cts.entity.ServiceCenter;
import com.cts.entity.Customer;
import com.cts.entity.Vehicles;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.BookingRepository;
import com.cts.repository.MechanicRepository;
import com.cts.repository.ServiceCenterRepository;
import com.cts.repository.CustomerRepository;
import com.cts.repository.VehicleRepository;
import com.cts.service.BookingService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository brepo;
    private final CustomerRepository userRepo;
    private final VehicleRepository vehicleRepo;
    private final ServiceCenterRepository centerRepo;
    private final MechanicRepository mechanicRepo;
    private final ModelMapper modelMapper;

    @Override
    public BookingResponseDTO createBooking(BookingRequestDTO bookingDto) {
        Customer user = userRepo.findById(bookingDto.getCustomerId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + bookingDto.getCustomerId()));

        Vehicles vehicle = vehicleRepo.findById(bookingDto.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + bookingDto.getVehicleId()));

        ServiceCenter serviceCenter = centerRepo.findById(bookingDto.getCenterId())
            .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with ID: " + bookingDto.getCenterId()));

        Mechanic mechanic = null; // Optional, can be set later

        Booking booking = modelMapper.map(bookingDto, Booking.class);
        booking.setCustomer(user);
        booking.setVehicle(vehicle);
        booking.setServiceCenter(serviceCenter);
        booking.setMechanic(mechanic);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(Booking.Status.Upcoming);
        booking.setIsVerified(Booking.VerificationStatus.No);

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
        book.setStatus(Booking.Status.Canceled);
        brepo.save(book);
        return true;
    }
}
