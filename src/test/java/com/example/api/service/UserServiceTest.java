package com.example.api.service;

import com.example.api.dto.UserCreateDto;
import com.example.api.dto.UserDto;
import com.example.api.entity.User;
import com.example.api.exception.ResourceNotFoundException;
import com.example.api.mapper.UserMapper;
import com.example.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_Success() {
        UserCreateDto createDto = new UserCreateDto("Test", "test@test.com", "pass");
        User user = new User();
        user.setId(UUID.randomUUID());
        
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());

        when(userRepository.existsByEmail(createDto.getEmail())).thenReturn(false);
        when(userMapper.toEntity(createDto)).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(userDto);

        UserDto result = userService.createUser(createDto);

        assertNotNull(result);
        assertEquals(user.getId(), result.getId());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getUserById_Success() {
        UUID id = UUID.randomUUID();
        User user = new User();
        UserDto userDto = new UserDto();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userDto);

        UserDto result = userService.getUserById(id);

        assertNotNull(result);
        verify(userRepository).findById(id);
    }

    @Test
    void getUserById_NotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(id));
    }

    @Test
    void getAllUsers_Success() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        User user = new User();
        Page<User> userPage = new PageImpl<>(List.of(user));
        UserDto userDto = new UserDto();

        when(userRepository.findAll(pageRequest)).thenReturn(userPage);
        when(userMapper.toDto(user)).thenReturn(userDto);

        Page<UserDto> result = userService.getAllUsers(pageRequest);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
