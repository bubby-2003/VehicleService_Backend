package com.cts.service;

import java.util.List;

import com.cts.dto.ServiceCenterRequestDTO;
import com.cts.dto.ServiceCenterResponseDTO;

public interface ServiceCenterService {
    ServiceCenterResponseDTO createServiceCenter(ServiceCenterRequestDTO centerDto);
    List<ServiceCenterResponseDTO> getAllServiceCenters();
    ServiceCenterResponseDTO getServiceCenterById(int id);
    void deleteServiceCenterById(int id);
    ServiceCenterResponseDTO updateServiceCenterById(ServiceCenterRequestDTO centerDto, int id);
}


