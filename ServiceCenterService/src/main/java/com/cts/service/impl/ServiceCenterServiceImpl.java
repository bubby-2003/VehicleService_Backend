package com.cts.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.circuitbreaker.CircuitBreakerConfig;
import com.cts.dto.ServiceCenterRequestDTO;
import com.cts.dto.ServiceCenterResponseDTO;
import com.cts.entity.ServiceCenter;
import com.cts.repository.ServiceCenterRepository;
import com.cts.service.ServiceCenterService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ServiceCenterServiceImpl implements ServiceCenterService {

    private final ServiceCenterRepository centerRepository;
    private final ModelMapper mapper;
    private final CircuitBreakerConfig circuitBreakerConfig;

    @Override
    public ServiceCenterResponseDTO createServiceCenter(ServiceCenterRequestDTO centerDto) {
        ServiceCenter center = mapper.map(centerDto, ServiceCenter.class);
        center = centerRepository.save(center);
        return mapper.map(center, ServiceCenterResponseDTO.class);
    }

    @Override
    public ServiceCenterResponseDTO updateServiceCenterById(ServiceCenterRequestDTO centerDto, int id) {
        ServiceCenter existing = circuitBreakerConfig.getServiceCenterById(id);

        existing.setName(centerDto.getName());
        existing.setLocation(centerDto.getLocation());
        existing.setContact(centerDto.getContact());

        ServiceCenter updated = centerRepository.save(existing);
        return mapper.map(updated, ServiceCenterResponseDTO.class);
    }

    @Override
    public ServiceCenterResponseDTO getServiceCenterById(int id) {
        ServiceCenter center = circuitBreakerConfig.getServiceCenterById(id);
        return mapper.map(center, ServiceCenterResponseDTO.class);
    }

    @Override
    public List<ServiceCenterResponseDTO> getAllServiceCenters() {
        return centerRepository.findAll().stream()
            .map(center -> mapper.map(center, ServiceCenterResponseDTO.class))
            .collect(Collectors.toList());
    }

    @Override
    public void deleteServiceCenterById(int id) {
        ServiceCenter center = circuitBreakerConfig.getServiceCenterById(id);
        centerRepository.delete(center);
    }
}


