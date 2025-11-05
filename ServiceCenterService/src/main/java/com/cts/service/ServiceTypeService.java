package com.cts.service;

import java.util.List;

import com.cts.dto.ServiceTypeInfoDTO;
import com.cts.dto.ServiceTypeRequestDTO;
import com.cts.dto.ServiceTypeResponseDTO;
import com.cts.entity.ServiceType.Status;

public interface ServiceTypeService {

    ServiceTypeResponseDTO addServiceType(ServiceTypeRequestDTO serviceTypeDto, int centerId);

    ServiceTypeResponseDTO updateServiceType(int typeId, int centerId, ServiceTypeRequestDTO updatedTypeDto);

    ServiceTypeResponseDTO getServiceTypeById(int typeId, int centerId);

    List<ServiceTypeResponseDTO> getAllServiceTypes(int centerId);

    boolean deleteServiceTypeById(int typeId, int centerId);
    ServiceTypeResponseDTO updateServiceTypeStatus(int centerId, int typeId, Status status);
    ServiceTypeInfoDTO getServiceTypeInfo(int centerId, int typeId);
}


