package com.cts.service;

import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;

public interface MechanicService {

    MechanicResponseDTO createMechanic(MechanicRequestDTO mechanicDto);

    MechanicResponseDTO updateMechanic(int id, MechanicRequestDTO mechanicDto);

    MechanicResponseDTO getMechanicById(int id);
}
