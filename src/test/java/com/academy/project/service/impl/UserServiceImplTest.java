package com.academy.project.service.impl;

import com.academy.project.dto.RegistrationForm;
import com.academy.project.exception.PasswordDoNotMatchException;
import com.academy.project.exception.UserAlreadyExistsException;
import com.academy.project.model.entity.User;
import com.academy.project.model.entity.enums.Role;
import com.academy.project.model.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserServiceImpl userService;
    private RegistrationForm validForm;

    @BeforeEach
    void setUp() {
        validForm = new RegistrationForm();
        validForm.setFirstName("Ivan");
        validForm.setLastName("Ivanov");
        validForm.setEmail("ivan@test.com");
        validForm.setPassword("password123");
        validForm.setConfirmPassword("password123");
    }

    @Test
    void register_shouldSaveNewUser_WhenValidData() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        User result = userService.register(validForm);
        assertNotNull(result);
        assertEquals("ivan@test.com", result.getEmail());
        assertEquals(Role.CLIENT, result.getRole());
        assertEquals("hashedPassword", result.getPasswordHash());
        verify(userRepository).existsByEmail("ivan@test.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldTrowException_WhenEmailExists() {
        when(userRepository.existsByEmail("ivan@test.com")).thenReturn(true);
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(validForm));
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void register_ShouldTrowException_WhenPasswordDoNotMatch() {
        validForm.setConfirmPassword("other");
        assertThrows(PasswordDoNotMatchException.class, () -> userService.register(validForm));
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }
}
