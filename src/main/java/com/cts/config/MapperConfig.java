package com.cts.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.dto.UsersResponseDTO;
import com.cts.dto.VehicleResponseDTO;
import com.cts.entity.Booking;
import com.cts.entity.Customer;
import com.cts.entity.Mechanic;
import com.cts.entity.Vehicles;

@Configuration
public class MapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        mapper.addMappings(new PropertyMap<Customer, UsersResponseDTO>() {
            @Override
            protected void configure() {
                map().setEmail(source.getAuth().getEmail());
            }
        });

        mapper.addMappings(new PropertyMap<Vehicles, VehicleResponseDTO>() {
            @Override
            protected void configure() {
                map().setEmail(source.getCustomer().getAuth().getEmail());
            }
        });

        mapper.addMappings(new PropertyMap<Mechanic, MechanicResponseDTO>() {
            @Override
            protected void configure() {
                map().setEmail(source.getAuth().getEmail());
                when(ctx -> source.getServiceCenter() != null)
                    .map(source.getServiceCenter().getServicecenterId(), destination.getCenterId());
            }
        });

        mapper.addMappings(new PropertyMap<Booking, BookingResponseDTO>() {
            @Override
            protected void configure() {
                map().setUserEmail(source.getCustomer().getAuth().getEmail());
                map().setVehicleId(source.getVehicle().getVehicleId());
                map().setCenterId(source.getServiceCenter().getServicecenterId());
                when(ctx -> source.getMechanic() != null)
                    .map(source.getMechanic().getAuth().getEmail(), destination.getMechanicEmail());
            }
        });

        mapper.addMappings(new PropertyMap<BookingRequestDTO, Booking>() {
            @Override
            protected void configure() {
                skip(destination.getBookingId());
                skip(destination.getCustomer());
                skip(destination.getVehicle());
                skip(destination.getServiceCenter());
                skip(destination.getMechanic());
                skip(destination.getCreatedAt());
                skip(destination.getStatus());
                skip(destination.getIsVerified());
            }
        });

        return mapper;
    }
}
