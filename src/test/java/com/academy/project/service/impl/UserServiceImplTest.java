package com.academy.project.service.impl;

import com.academy.project.dto.RegistrationForm;
import com.academy.project.exception.PasswordDoNotMatchException;
import com.academy.project.exception.UserAlreadyExistsException;
import com.academy.project.model.entity.User;
import com.academy.project.model.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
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
    void shouldRegisterNewUser_Success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invoc -> invoc.getArgument(0));
        User result = userService.register(validForm);
        assertNotNull(result);
        assertEquals("ivan@test.com", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldTrowException_WhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("ivan@test.com")).thenReturn(true);
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(validForm));
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldTrowException_WhenPasswordDoNotMatch() {
        validForm.setConfirmPassword("other");
        assertThrows(PasswordDoNotMatchException.class, () -> userService.register(validForm));
        verify(userRepository, never()).save(any());
    }
}
