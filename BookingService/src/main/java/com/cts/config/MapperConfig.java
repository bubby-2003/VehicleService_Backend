package com.cts.config;


import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cts.dto.BookingRequestDTO;
import com.cts.dto.BookingResponseDTO;
import com.cts.entity.Booking;

@Configuration
public class MapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.addMappings(new PropertyMap<Booking, BookingResponseDTO>() {
            @Override
            protected void configure() {
                map().setCustomerId(source.getCustomerId());
                map().setVehicleId(source.getVehicleId());
                map().setCenterId(source.getCenterId());
//                map().setMechanicId(0);
               
            }
        });

        mapper.addMappings(new PropertyMap<BookingRequestDTO, Booking>() {
            @Override
            protected void configure() {
                skip(destination.getBookingId());
                skip(destination.getCustomerId());
                skip(destination.getVehicleId());
//                skip(destination.getCenterId());
//                skip(destination.getMechanicId());
                skip(destination.getCreatedAt());
                skip(destination.getStatus());
                skip(destination.getIsVerified());
            }
        });
        return mapper;
    }
}
