package com.cts.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.client.AuthClient;
import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.CustomerResponseDTO;
import com.cts.entity.Customer;
import com.cts.enums.CustomerStatus;
import com.cts.exception.ResourceNotFoundException;
import com.cts.exception.ResourceAlreadyExist;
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
    public CustomerResponseDTO createProfile(CustomerRequestDTO userDto) {
        Auth existingAuth = authClient.getByUserEmail(userDto.getEmail());
        if(existingAuth==null) {
            throw new ResourceNotFoundException("User Id not found in auth table: " + userDto.getEmail());
        }
        if (customerRepository.findByAuthId(existingAuth.getId()).isPresent()) {
            throw new ResourceAlreadyExist("User Profile Already Created");
        }

        
        Customer user = modelMapper.map(userDto, Customer.class);
        user.setAuthId(existingAuth.getId());
        user.setStatus(CustomerStatus.ACTIVE);
        Customer savedUser = customerRepository.save(user);
        
        CustomerResponseDTO response =  modelMapper.map(savedUser, CustomerResponseDTO.class);
        response.setEmail(existingAuth.getEmail());
        return response;
    }

    @Override
    public CustomerResponseDTO updateProfile(int id, CustomerRequestDTO updatedUserDto) {
    	Auth existingAuth = authClient.getByUserEmail(updatedUserDto.getEmail());
        if(existingAuth==null) {
            throw new ResourceNotFoundException("User Id not found in auth table: " + updatedUserDto.getEmail());
        }
        Customer existingUser = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with Id: " + id));

        modelMapper.map(updatedUserDto, existingUser);
        Customer updatedUser = customerRepository.save(existingUser);
        CustomerResponseDTO response = modelMapper.map(updatedUser, CustomerResponseDTO.class);
        response.setEmail(existingAuth.getEmail());
        return response;
    }

    @Override
    public CustomerResponseDTO viewProfile(int id) {
        Customer user = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with Id: " + id));

        return modelMapper.map(user, CustomerResponseDTO.class);
    }


}
