package com.cts.service;

import com.cts.dto.VehicleRequestDTO;
import com.cts.dto.VehicleResponseDTO;

import java.util.List;

public interface VehicleService {
    VehicleResponseDTO registerVehicle(VehicleRequestDTO vehicleDto, int authId);
    VehicleResponseDTO updateVehicle(int authId, int vehicleId, VehicleRequestDTO vehicleDto);
    VehicleResponseDTO viewVehicle(int authId, int vehicleId);
    List<VehicleResponseDTO> getAllVehiclesByAuthId(int authId);
}
