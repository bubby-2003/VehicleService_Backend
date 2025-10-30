package com.cts.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cts.dto.MechanicRequestDTO;
import com.cts.entity.Mechanic;

@Configuration
public class MapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        // Prevent overwriting the ID during update
        TypeMap<MechanicRequestDTO, Mechanic> typeMap = mapper.createTypeMap(MechanicRequestDTO.class, Mechanic.class);
        typeMap.addMappings(m -> m.skip(Mechanic::setId));

        return mapper;
    }
}
