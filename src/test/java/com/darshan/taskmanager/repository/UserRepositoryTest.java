package com.darshan.taskmanager.repository;

import com.darshan.taskmanager.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// Spring Boot 4.1.1 package
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveUser_ShouldPersistUser() {

        User user = new User(
                "Darshan",
                "darshan@example.com",
                "encoded-password",
                "USER"
        );

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("Darshan", savedUser.getName());
    }

    @Test
    void existsByEmail_ShouldReturnTrue_WhenEmailExists() {

        User user = new User(
                "Darshan",
                "darshan@example.com",
                "encoded-password",
                "USER"
        );

        userRepository.save(user);

        assertTrue(
                userRepository.existsByEmail("darshan@example.com")
        );
    }
}