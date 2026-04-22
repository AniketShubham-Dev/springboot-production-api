package com.example.api.service;

import com.example.api.dto.UserCreateDto;
import com.example.api.dto.UserDto;
import com.example.api.dto.UserUpdateDto;
import com.example.api.entity.User;
import com.example.api.exception.ResourceNotFoundException;
import com.example.api.mapper.UserMapper;
import com.example.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserDto createUser(UserCreateDto createDto) {
        log.info("Creating new user with email: {}", createDto.getEmail());
        
        if (userRepository.existsByEmail(createDto.getEmail())) {
            log.warn("User creation failed. Email already exists: {}", createDto.getEmail());
            throw new IllegalArgumentException("Email already exists");
        }

        User user = userMapper.toEntity(createDto);
        user = userRepository.save(user);
        
        log.info("User created successfully with id: {}", user.getId());
        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(UUID id) {
        log.info("Fetching user by id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public Page<UserDto> getAllUsers(Pageable pageable) {
        log.info("Fetching all users with pagination: {}", pageable);
        return userRepository.findAll(pageable)
                .map(userMapper::toDto);
    }

    @Transactional
    public UserDto updateUser(UUID id, UserUpdateDto updateDto) {
        log.info("Updating user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (updateDto.getName() != null) {
            user.setName(updateDto.getName());
        }
        if (updateDto.getPassword() != null) {
            user.setPassword(updateDto.getPassword());
        }

        user = userRepository.save(user);
        log.info("User updated successfully with id: {}", id);
        return userMapper.toDto(user);
    }

    @Transactional
    public void deleteUser(UUID id) {
        log.info("Deleting user with id: {}", id);
        if (!userRepository.existsById(id)) {
            log.warn("User deletion failed. User not found with id: {}", id);
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        log.info("User deleted successfully with id: {}", id);
    }
}
