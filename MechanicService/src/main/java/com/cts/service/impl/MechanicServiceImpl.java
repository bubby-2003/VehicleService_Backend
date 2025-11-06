package com.cts.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.cts.client.ServiceCenterClient;
import com.cts.config.CircuitBreakerConfig;
import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.entity.Mechanic;
import com.cts.entity.Mechanic.Status;
import com.cts.entity.Mechanic.VerificationStatus;
import com.cts.exception.ResourceAlreadyExist;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.ServiceCenter;
import com.cts.repository.MechanicRepository;
import com.cts.service.MechanicService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MechanicServiceImpl implements MechanicService {

    private final MechanicRepository mechrepo;
    private final ModelMapper modelMapper;
    private final CircuitBreakerConfig circuitBreakerConfig;

    @Override
    public MechanicResponseDTO createMechanic(MechanicRequestDTO mechanicDto, int authId) {
        if (mechrepo.findByAuthId(authId).isPresent()) {
            throw new ResourceAlreadyExist("Mechanic profile already exists.");
        }

        Mechanic mechanic = modelMapper.map(mechanicDto, Mechanic.class);
        mechanic.setAuthId(authId);
        mechanic.setCenterId(mechanicDto.getCenterId());
        mechanic.setStatus(Status.ACTIVE);
        mechanic.setIsVerified(VerificationStatus.NO);

        Mechanic saved = mechrepo.save(mechanic);
        return modelMapper.map(saved, MechanicResponseDTO.class);
    }

    @Override
    public MechanicResponseDTO updateMechanicByAuthId(int authId, MechanicRequestDTO mechanicDto) {
        Mechanic existing = mechrepo.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found for authId: " + authId));

        modelMapper.map(mechanicDto, existing);
        existing.setCenterId(mechanicDto.getCenterId());
        existing.setAvailability(mechanicDto.getAvailability());
        existing.setRating(mechanicDto.getRating());

        Mechanic updated = mechrepo.save(existing);

        MechanicResponseDTO response = modelMapper.map(updated, MechanicResponseDTO.class);
        response.setResponseStatus("SUCCESS");
        response.setResponseMessage("Mechanic updated successfully");

        return response;
    }

    @Override
    public MechanicResponseDTO getMechanicByAuthId(int authId) {
        Optional<Mechanic> optionalMechanic = mechrepo.findByAuthId(authId);

        if (optionalMechanic.isPresent()) {
            MechanicResponseDTO dto = modelMapper.map(optionalMechanic.get(), MechanicResponseDTO.class);
            dto.setResponseStatus("SUCCESS");
            dto.setResponseMessage("Mechanic found");
            return dto;
        } else {
            MechanicResponseDTO dto = new MechanicResponseDTO();
            dto.setResponseStatus("NOT_FOUND");
            dto.setResponseMessage("Mechanic not found for authId: " + authId);
            return dto;
        }
    }

    @Override
    public MechanicResponseDTO updateCenterIdByAuthId(int mechanicId, int centerId, Status status) {
        Mechanic mechanic = mechrepo.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found for ID: " + mechanicId));

        mechanic.setCenterId(centerId);
        mechanic.setStatus(status);
        Mechanic updated = mechrepo.save(mechanic);

        return modelMapper.map(updated, MechanicResponseDTO.class);
    }

    @Override
    public MechanicResponseDTO updateVerificationStatus(int mechanicAuthId, VerificationStatus verify) {
        Mechanic mechanic = mechrepo.findById(mechanicAuthId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found for authId: " + mechanicAuthId));

        mechanic.setIsVerified(verify);
        Mechanic updated = mechrepo.save(mechanic);

        return modelMapper.map(updated, MechanicResponseDTO.class);
    }

    @Override
    public List<MechanicResponseDTO> getAllMechanic() {
        List<Mechanic> mechanics = mechrepo.findAll();

        return mechanics.stream().map(mechanic -> {
            MechanicResponseDTO dto = modelMapper.map(mechanic, MechanicResponseDTO.class);

            if (mechanic.getCenterId() != 0) {
                ServiceCenter center = circuitBreakerConfig.getMechanicCenterById(mechanic.getCenterId(), "ADMIN");
                dto.setCenterName(center.getName());
            } else {
                dto.setCenterName("Unassigned");
            }

            return dto;
        }).collect(Collectors.toList());
    }
}