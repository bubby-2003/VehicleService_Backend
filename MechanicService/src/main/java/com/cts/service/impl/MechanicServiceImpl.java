package com.cts.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.client.AuthClient;
import com.cts.dto.MechanicRequestDTO;
import com.cts.dto.MechanicResponseDTO;
import com.cts.pojos.Auth;
import com.cts.entity.Mechanic;
//import com.cts.entity.ServiceCenter;
import com.cts.exception.ResourceNotFoundException;
//import com.cts.repository.BookingRepository;
import com.cts.repository.MechanicRepository;
import com.cts.service.MechanicService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MechanicServiceImpl implements MechanicService {

    private final AuthClient authClient;
    private final MechanicRepository mechrepo;
//    private final BookingRepository bookrepo;
    private final ModelMapper modelMapper;

    @Override
    public MechanicResponseDTO createMechanic(MechanicRequestDTO mechanicDto) {
        Auth auth = authClient.getByUserEmail(mechanicDto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Email not found"));

        Mechanic mechanic = modelMapper.map(mechanicDto, Mechanic.class);
        mechanic.setAuth(auth);

        if (mechanicDto.getCenterId() != null) {
            mechanic.setServiceCenter(new ServiceCenter(mechanicDto.getCenterId()));
        }

        Mechanic saved = mechrepo.save(mechanic);
        return modelMapper.map(saved, MechanicResponseDTO.class);
    }

    @Override
    public MechanicResponseDTO updateMechanic(int id, MechanicRequestDTO mechanicDto) {
        Mechanic existing = mechrepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));

        modelMapper.map(mechanicDto, existing);

        if (mechanicDto.getCenterId() != null) {
            existing.setServiceCenter(new ServiceCenter(mechanicDto.getCenterId()));
        }

        Mechanic updated = mechrepo.save(existing);
        return modelMapper.map(updated, MechanicResponseDTO.class);
    }

    @Override
    public MechanicResponseDTO getMechanicById(int id) {
        Mechanic mechanic = mechrepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));
        return modelMapper.map(mechanic, MechanicResponseDTO.class);
    }
}
