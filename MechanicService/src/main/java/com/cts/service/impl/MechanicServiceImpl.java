package com.cts.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import com.cts.circuitbreaker.CircuitBreakerConfig;
import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.entity.Mechanic;
import com.cts.entity.Mechanic.VerificationStatus;
import com.cts.exception.ResourceAlreadyExist;
import com.cts.repository.MechanicRepository;
import com.cts.service.MechanicService;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MechanicServiceImpl implements MechanicService {

    private final MechanicRepository mechrepo;
    private final ModelMapper modelMapper;
    private final CircuitBreakerConfig circuitBreakerConfig;
    
    @Override
    public MechanicResponseDTO createMechanic(MechanicRequestDTO mechanicDto, int authId) {
        if (circuitBreakerConfig.mechanicExistsByAuthId(authId)) {
            throw new ResourceAlreadyExist("Mechanic profile already exists.");
        }

        Mechanic mechanic = modelMapper.map(mechanicDto, Mechanic.class);
        mechanic.setAuthId(authId);
        mechanic.setCenterId(mechanicDto.getCenterId());

        Mechanic saved = mechrepo.save(mechanic);
        return modelMapper.map(saved, MechanicResponseDTO.class);
    }

    @Override
    public MechanicResponseDTO updateMechanicByAuthId(int authId, MechanicRequestDTO mechanicDto) {
        Mechanic existing = circuitBreakerConfig.getMechanicByAuthId(authId);

        modelMapper.map(mechanicDto, existing);
        existing.setCenterId(mechanicDto.getCenterId());

        Mechanic updated = mechrepo.save(existing);
        return modelMapper.map(updated, MechanicResponseDTO.class);
    }

    @Override
    public MechanicResponseDTO getMechanicByAuthId(int authId) {
    	Mechanic existing = circuitBreakerConfig.getMechanicByAuthId(authId);
        return modelMapper.map(existing, MechanicResponseDTO.class);
    }

    @Override
    public MechanicResponseDTO updateCenterIdByAuthId(int authId, int centerId) {
    	Mechanic mechanic = circuitBreakerConfig.getMechanicByAuthId(authId);

        mechanic.setCenterId(centerId);
        Mechanic updated = mechrepo.save(mechanic);

        return modelMapper.map(updated, MechanicResponseDTO.class);
    }
    
    @Override
    public MechanicResponseDTO updateVerificationStatus(int mechanicAuthId, VerificationStatus status) {
        Mechanic mechanic = circuitBreakerConfig.getMechanicByAuthId(mechanicAuthId);

        mechanic.setIsVerified(status);
        Mechanic updated = mechrepo.save(mechanic);

        return modelMapper.map(updated, MechanicResponseDTO.class);
    }
    
    @Override
    public List<MechanicResponseDTO> getAllMechanic() {
        List<Mechanic> mechanic = mechrepo.findAll();
        return mechanic.stream()
            .map(c -> modelMapper.map(c, MechanicResponseDTO.class))
            .collect(Collectors.toList());
    }

}





