package com.cts.service;

import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.entity.Mechanic.VerificationStatus;

public interface MechanicService {
    MechanicResponseDTO createMechanic(MechanicRequestDTO mechanicDto, int authId);
    MechanicResponseDTO updateMechanicByAuthId(int authId, MechanicRequestDTO mechanicDto);
    MechanicResponseDTO getMechanicByAuthId(int authId);
    MechanicResponseDTO updateCenterIdByAuthId(int authId, int centerId);
    MechanicResponseDTO updateVerificationStatus(int mechanicAuthId, VerificationStatus status);




}
