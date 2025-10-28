package com.cts.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.client.AuthClient;
import com.cts.dto.UsersRequestDTO;
import com.cts.dto.UsersResponseDTO;
import com.cts.entity.Customer;
import com.cts.exception.ResourceNotFoundException;
import com.cts.pojos.Auth;
import com.cts.repository.CustomerRepository;
import com.cts.service.UsersService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UsersServiceImpl implements UsersService {
    private final CustomerRepository usersRepository;
    private final AuthClient authClient;
    private final ModelMapper modelMapper;

    @Override
    public UsersResponseDTO createProfile(int id,UsersRequestDTO userDto) {
        Auth existingAuth = authClient.getByUserEmail(userDto.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("User Id not found in auth table: " + id));

        Customer user = modelMapper.map(userDto, Customer.class);
        user.setAuthId(existingAuth.getId());
        Customer savedUser = usersRepository.save(user);
        UsersResponseDTO response =  modelMapper.map(savedUser, UsersResponseDTO.class);
        response.setEmail(existingAuth.getEmail());
        return response;
    }

    @Override
    public UsersResponseDTO updateProfile(int id, UsersRequestDTO updatedUserDto) {
        Customer existingUser = usersRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with Id: " + id));

        modelMapper.map(updatedUserDto, existingUser);
        Customer updatedUser = usersRepository.save(existingUser);
        return modelMapper.map(updatedUser, UsersResponseDTO.class);
    }

    @Override
    public UsersResponseDTO viewProfile(int id) {
        Customer user = usersRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with Id: " + id));

        return modelMapper.map(user, UsersResponseDTO.class);
    }


}
