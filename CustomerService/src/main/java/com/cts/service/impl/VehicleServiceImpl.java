package com.cts.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import com.cts.dto.VehicleRequestDTO;
import com.cts.dto.VehicleResponseDTO;
import com.cts.entity.Customer;
import com.cts.entity.Vehicles;
import com.cts.exception.AccessDeniedException;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.CustomerRepository;
import com.cts.repository.VehicleRepository;
import com.cts.service.VehicleService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final ModelMapper modelMapper;
    private final CustomerRepository customerRepository;

    @Override
    public VehicleResponseDTO registerVehicle(VehicleRequestDTO vehicleDto, int authId) {
        Customer customer = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Auth ID: " + authId));

        Vehicles vehicle = modelMapper.map(vehicleDto, Vehicles.class);
        vehicle.setCustomer(customer);

        Vehicles savedVehicle = vehicleRepository.save(vehicle);
        return modelMapper.map(savedVehicle, VehicleResponseDTO.class);
    }

    @Override
    public VehicleResponseDTO updateVehicle(int authId, int vehicleId, VehicleRequestDTO vehicleDto) {
        Customer customer = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Auth ID: " + authId));

        Vehicles existingVehicle = vehicleRepository.findById(vehicleId)  
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));

        if (existingVehicle.getCustomer().getId()!=customer.getId()) {
            throw new AccessDeniedException("Vehicle does not belong to the authenticated customer.");
        }

        modelMapper.map(vehicleDto, existingVehicle);
        existingVehicle.setCustomer(customer);

        Vehicles updatedVehicle = vehicleRepository.save(existingVehicle);
        return modelMapper.map(updatedVehicle, VehicleResponseDTO.class);
    }

    @Override
    public VehicleResponseDTO viewVehicle(int authId, int vehicleId) {
        Customer customer = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Auth ID: " + authId));

        Vehicles vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));

        if (vehicle.getCustomer() == null || vehicle.getCustomer().getId() != customer.getId()) {
            throw new AccessDeniedException("Vehicle does not belong to the authenticated customer.");
        }


        return modelMapper.map(vehicle, VehicleResponseDTO.class);
    }

    @Override
    public List<VehicleResponseDTO> getAllVehiclesByAuthId(int authId) {
    	Customer customer = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Auth ID: " + authId));

        List<Vehicles> vehicles = vehicleRepository.findByCustomerId(customer.getId());
        if (vehicles.isEmpty()) {
            throw new ResourceNotFoundException("No vehicles found for customer with authId: " + authId);
        }

        return vehicles.stream()
            .map(vehicle -> modelMapper.map(vehicle, VehicleResponseDTO.class))
            .collect(Collectors.toList());
    }
}
