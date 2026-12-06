package com.darshan.taskmanager.service;

import com.darshan.taskmanager.dto.UserResponse;
import com.darshan.taskmanager.dto.UserUpdateRequest;
import com.darshan.taskmanager.entity.User;
import com.darshan.taskmanager.exception.DuplicateResourceException;
import com.darshan.taskmanager.exception.ResourceNotFoundException;
import com.darshan.taskmanager.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = findUser(id);
        return mapToResponse(user);
    }

    public UserResponse updateUser(Long id, UserUpdateRequest request) {

        User user = findUser(id);

        userRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Email already exists"
                    );
                });

        user.setName(request.name());
        user.setEmail(request.email());

        return mapToResponse(userRepository.save(user));
    }

    public void deleteUser(Long id) {

        User user = findUser(id);

        userRepository.delete(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );
    }

    private UserResponse mapToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}