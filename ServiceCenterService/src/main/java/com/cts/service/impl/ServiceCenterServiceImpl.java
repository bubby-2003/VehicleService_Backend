package com.cts.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import com.cts.dto.ServiceCenterRequestDTO;
import com.cts.dto.ServiceCenterResponseDTO;
import com.cts.entity.ServiceCenter;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.ServiceCenterRepository;
import com.cts.service.ServiceCenterService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ServiceCenterServiceImpl implements ServiceCenterService {

    private final ServiceCenterRepository centerRepository;
    private final ModelMapper mapper;
    @Override
    public ServiceCenterResponseDTO createServiceCenter(ServiceCenterRequestDTO centerDto) {
        ServiceCenter center = mapper.map(centerDto, ServiceCenter.class);
        center = centerRepository.save(center);
        return mapper.map(center, ServiceCenterResponseDTO.class);
    }

    @Override
    public ServiceCenterResponseDTO updateServiceCenterById(ServiceCenterRequestDTO centerDto, int id) {
        ServiceCenter existing = centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with Id: " + id));

        existing.setName(centerDto.getName());
        existing.setLocation(centerDto.getLocation());
        existing.setContact(centerDto.getContact());
        existing.setRating(centerDto.getRating());

        ServiceCenter updated = centerRepository.save(existing);
        return mapper.map(updated, ServiceCenterResponseDTO.class);
    }

    @Override
    public ServiceCenterResponseDTO getServiceCenterById(int id) {
        ServiceCenter center = centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with Id: " + id));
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
        ServiceCenter center = centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with Id: " + id));
        centerRepository.delete(center);
    }
}


