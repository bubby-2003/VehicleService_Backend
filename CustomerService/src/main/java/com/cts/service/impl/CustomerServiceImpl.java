package com.cts.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.client.AuthClient;
import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.CustomerResponseDTO;
import com.cts.entity.Customer;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.Auth;
import com.cts.repository.CustomerRepository;
import com.cts.service.CustomerService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final AuthClient authClient;
    private final ModelMapper modelMapper;

    @Override
    public CustomerResponseDTO createProfile(int id,CustomerRequestDTO userDto) {
        Auth existingAuth = authClient.getByUserEmail(userDto.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("User Id not found in auth table: " + id));

        Customer user = modelMapper.map(userDto, Customer.class);
        user.setAuthId(existingAuth.getId());
        Customer savedUser = customerRepository.save(user);
        CustomerResponseDTO response =  modelMapper.map(savedUser, CustomerResponseDTO.class);
        response.setEmail(existingAuth.getEmail());
        return response;
    }

    @Override
    public CustomerResponseDTO updateProfile(int id, CustomerRequestDTO updatedUserDto) {
        Customer existingUser = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with Id: " + id));

        modelMapper.map(updatedUserDto, existingUser);
        Customer updatedUser = customerRepository.save(existingUser);
        return modelMapper.map(updatedUser, CustomerResponseDTO.class);
    }

    @Override
    public CustomerResponseDTO viewProfile(int id) {
        Customer user = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with Id: " + id));

        return modelMapper.map(user, CustomerResponseDTO.class);
    }


}
