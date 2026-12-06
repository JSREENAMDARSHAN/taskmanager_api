package com.darshan.taskmanager.service;

import com.darshan.taskmanager.dto.UserResponse;
import com.darshan.taskmanager.entity.User;
import com.darshan.taskmanager.exception.ResourceNotFoundException;
import com.darshan.taskmanager.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "Darshan",
                "darshan@example.com",
                "encoded-password",
                "USER"
        );
    }

    @Test
    void getUserById_ShouldReturnUser_WhenUserExists() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertNotNull(response);
        assertEquals("Darshan", response.name());
        assertEquals("darshan@example.com", response.email());
        assertEquals("USER", response.role());

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_ShouldThrowException_WhenUserDoesNotExist() {

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(99L)
        );

        verify(userRepository, times(1)).findById(99L);
    }

    @Test
    void deleteUser_ShouldDeleteUser_WhenUserExists() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository, times(1)).delete(user);
    }
}