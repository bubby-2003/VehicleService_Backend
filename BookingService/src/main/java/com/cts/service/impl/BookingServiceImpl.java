package com.cts.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.circuitbreaker.CircuitBreakerConfig;
import com.cts.client.CustomerClient;
import com.cts.client.ServiceCenterClient;
import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.dto.BookingVehicleResponseDTO;
import com.cts.entity.Booking;
import com.cts.entity.Booking.Status;
import com.cts.entity.Booking.VerificationStatus;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.Customer;
import com.cts.pojos.ServiceCenter;
import com.cts.pojos.ServiceTypeInfoDTO;
import com.cts.pojos.Vehicles;
import com.cts.repository.BookingRepository;
import com.cts.service.BookingService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository brepo;
    private final ServiceCenterClient centerClient;
    private final CustomerClient customerClient;
    private final ModelMapper modelMapper;
    private final CircuitBreakerConfig circuitBreakerConfig;

    @Override
    public BookingResponseDTO createBooking(int authId, BookingRequestDTO bookingDto) {
        Customer user = circuitBreakerConfig.getCustomerProfile("USER", authId);
        Vehicles vehicle = circuitBreakerConfig.getVehicleById(bookingDto.getVehicleId(), "USER", user.getAuthId());
        ServiceCenter serviceCenter = circuitBreakerConfig.getServiceCenterById(bookingDto.getCenterId(), "USER");

        // Fetch service type info using Feign Client
        ServiceTypeInfoDTO serviceTypeInfo = circuitBreakerConfig.getServiceTypeInfo(
            bookingDto.getCenterId(),
            bookingDto.getServiceTypeId(),
            "USER"
        );

        Booking booking = modelMapper.map(bookingDto, Booking.class);
        booking.setCustomerId(user.getId());
        booking.setVehicleId(vehicle.getVehicleId());
        booking.setCenterId(serviceCenter.getServicecenterId());
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(Booking.Status.UPCOMING);
        booking.setIsVerified(Booking.VerificationStatus.NO);


        booking.setServiceTypeName(serviceTypeInfo.getName());
        booking.setServiceTypePrice(serviceTypeInfo.getPrice());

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
	public List<BookingVehicleResponseDTO> getAllBookingByAuthId(int authId) {
		Customer user = circuitBreakerConfig.getCustomerProfile("USER", authId);
		List<Booking> bookings = brepo.findAllByCustomerId(user.getId());
//		ServiceCenter sc = centerClient.getCenterById(b.getCenterId(),"ADMIN").orElseThrow(
//        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
//        Vehicles vehicle = customerClient.getVehicleById(b.getVehicleId(),user.getAuthId(),"USER").orElseThrow(
//        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
//
//
//	    return bookings.stream()
//	        .map(b -> modelMapper.map(b, BookingResponseDTO.class))
//	        .collect(Collectors.toList());
		
//		List<Booking> bookings = brepo.findAllBookingByCenterId(centerId);

	    return bookings.stream().map(b -> {
	        BookingVehicleResponseDTO dto = modelMapper.map(b, BookingVehicleResponseDTO.class);

	        // Fetch service center by ID
	        ServiceCenter sc = centerClient.getCenterById(b.getCenterId(),"ADMIN").orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        Customer customer=customerClient.getByCustomerId("USER",b.getCustomerId()).orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        Vehicles vehicle = customerClient.getVehicleById(b.getVehicleId(),customer.getAuthId(),"USER").orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        if (sc != null) {
	            dto.setCenterName(sc.getName());
	        }
	        if (vehicle != null) {
	            dto.setVehicleName(vehicle.getModel());
	            dto.setRegistrationNumber(vehicle.getRegistrationNumber());
	            dto.setVehicleType(vehicle.getVehicleType());
	        }

	        return dto;
	    }).collect(Collectors.toList());
	}
	@Override
	public BookingResponseDTO updateVerificationStatus(int bookingId, VerificationStatus status) {
	    Booking booking = brepo.findById(bookingId)
	        .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

	    if(status.equals(VerificationStatus.REJECTED)) {
	    	booking.setStatus(Status.CANCELLED);
	    }
	    else if(status.equals(VerificationStatus.YES)) {
	    	booking.setStatus(Status.UPCOMING);
	    }
	    	booking.setIsVerified(status);
	    
	    Booking updated = brepo.save(booking);

	    return modelMapper.map(updated, BookingResponseDTO.class);
	}

	@Override
	public List<BookingVehicleResponseDTO> getAllBookingsByAdmin() {
	    List<Booking> bookings = brepo.findAll();

	    return bookings.stream().map(b -> {
	    	BookingVehicleResponseDTO dto = modelMapper.map(b, BookingVehicleResponseDTO.class);

	        // Fetch service center by ID
	        ServiceCenter sc = centerClient.getCenterById(b.getCenterId(),"ADMIN").orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        Customer customer=customerClient.getByCustomerId("USER",b.getCustomerId()).orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        Vehicles vehicle = customerClient.getVehicleById(b.getVehicleId(),customer.getAuthId(),"USER").orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        if (sc != null) {
	            dto.setCenterName(sc.getName());
	        }
	        if (vehicle != null) {
	            dto.setVehicleName(vehicle.getModel());
	            dto.setRegistrationNumber(vehicle.getRegistrationNumber());
	            dto.setVehicleType(vehicle.getVehicleType());
	        }

	        return dto;
	    }).collect(Collectors.toList());
	}

	@Override
	public List<BookingVehicleResponseDTO> findAllBookingByCenterId(int centerId) {
		List<Booking> bookings = brepo.findAllBookingByCenterId(centerId);

	    return bookings.stream().map(b -> {
	        BookingVehicleResponseDTO dto = modelMapper.map(b, BookingVehicleResponseDTO.class);

	        // Fetch service center by ID
	        ServiceCenter sc = centerClient.getCenterById(b.getCenterId(),"ADMIN").orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        Customer customer=customerClient.getByCustomerId("USER",b.getCustomerId()).orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        Vehicles vehicle = customerClient.getVehicleById(b.getVehicleId(),customer.getAuthId(),"USER").orElseThrow(
	        		()-> new ResourceNotFoundException("Center not found with ID: " + b.getCenterId()));
	        if (sc != null) {
	            dto.setCenterName(sc.getName());
	        }
	        if (vehicle != null) {
	            dto.setVehicleName(vehicle.getModel());
	            dto.setRegistrationNumber(vehicle.getRegistrationNumber());
	            dto.setVehicleType(vehicle.getVehicleType());
	        }

	        return dto;
	    }).collect(Collectors.toList());
	}

	@Override
	public BookingResponseDTO updateBookingStatus(int id, Status status) {
		 Booking booking = brepo.findById(id)
			        .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + id));

			    booking.setStatus(status);
			    Booking updated = brepo.save(booking);

			    return modelMapper.map(updated, BookingResponseDTO.class);
	}



}
