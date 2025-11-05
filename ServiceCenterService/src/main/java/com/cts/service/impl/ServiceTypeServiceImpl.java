package com.cts.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import com.cts.dto.ServiceTypeInfoDTO;
import com.cts.dto.ServiceTypeRequestDTO;
import com.cts.dto.ServiceTypeResponseDTO;
import com.cts.entity.ServiceCenter;
import com.cts.entity.ServiceType;
import com.cts.entity.ServiceType.Status;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.ServiceCenterRepository;
import com.cts.repository.ServiceTypeRepository;
import com.cts.service.ServiceTypeService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ServiceTypeServiceImpl implements ServiceTypeService {
	
    private final ServiceTypeRepository typeRepository;
    private final ServiceCenterRepository centerRepository;
    private final ModelMapper mapper;
    

    @Override
    public ServiceTypeResponseDTO addServiceType(ServiceTypeRequestDTO dto, int centerId) {
        ServiceCenter center = centerRepository.findById(centerId)
                .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with Id: " + centerId));

        ServiceType type = mapper.map(dto, ServiceType.class);
        type.setServiceCenter(center);
//        type.setStatus(ServiceType.Status.ACTIVE);

        type = typeRepository.save(type);
        return mapper.map(type, ServiceTypeResponseDTO.class);
    }

    @Override
    public ServiceTypeResponseDTO updateServiceType(int typeId, int centerId, ServiceTypeRequestDTO dto) {
        ServiceType type = typeRepository.findByServiceTypeIdAndServiceCenterId(typeId, centerId)
            .orElseThrow(() -> new ResourceNotFoundException("Service Type not found with Id: " + typeId + " for Center Id: " + centerId));

        type.setName(dto.getName());
        type.setDescription(dto.getDescription());
        type.setPrice(dto.getPrice());
        type.setStatus(dto.getStatus());
        type = typeRepository.save(type);
        return mapper.map(type, ServiceTypeResponseDTO.class);
    }

    @Override
    public ServiceTypeResponseDTO getServiceTypeById(int typeId, int centerId) {
        ServiceType type = typeRepository.findByServiceTypeIdAndServiceCenterId(typeId, centerId)
            .orElseThrow(() -> new ResourceNotFoundException("Service Type not found with Id: " + typeId + " for Center Id: " + centerId));
        return mapper.map(type, ServiceTypeResponseDTO.class);
    }

    @Override
    public List<ServiceTypeResponseDTO> getAllServiceTypes(int centerId) {
    	centerRepository.findById(centerId)
        .orElseThrow(() -> new ResourceNotFoundException("Service Center not found with Id: " + centerId));

        return typeRepository.findAllByServiceCenterId(centerId).stream()
            .map(type -> mapper.map(type, ServiceTypeResponseDTO.class))
            .collect(Collectors.toList());
    }

    @Override
    public boolean deleteServiceTypeById(int typeId, int centerId) {
        ServiceType type = typeRepository.findByServiceTypeIdAndServiceCenterId(typeId, centerId)
            .orElseThrow(() -> new ResourceNotFoundException("Service Type not found with Id: " + typeId + " for Center Id: " + centerId));
        typeRepository.delete(type);
        return true;
    }
    
    @Override
    public ServiceTypeResponseDTO updateServiceTypeStatus(int centerId, int typeId, Status status) {
        ServiceType type = typeRepository.findByServiceTypeIdAndServiceCenterId(typeId, centerId)
            .orElseThrow(() -> new ResourceNotFoundException("Service Type not found with Id: " + typeId + " for Center Id: " + centerId));

        type.setStatus(status);
        type = typeRepository.save(type);

        return mapper.map(type, ServiceTypeResponseDTO.class);
    }
    @Override
    public ServiceTypeInfoDTO getServiceTypeInfo(int centerId, int typeId) {
        ServiceType type = typeRepository.findByServiceTypeIdAndServiceCenterId(typeId, centerId)
            .orElseThrow(() -> new ResourceNotFoundException("Service Type not found with Id: " + typeId + " for Center Id: " + centerId));

        return new ServiceTypeInfoDTO(type.getName(), type.getPrice());
    }

}



