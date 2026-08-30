package com.academy.project.service.impl;

import com.academy.project.model.entity.User;
import com.academy.project.model.entity.enums.Role;
import com.academy.project.model.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("ivan@test.com")
                .passwordHash("passwordHash")
                .firstName("Ivan")
                .lastName("Ivanov")
                .role(Role.CLIENT)
                .build();
    }

    @Test
    void loadUserByUsername_ShouldReturnUserDetails_WhenUserExists() {

        when(userRepository.findByEmail("ivan@test.com")).thenReturn(Optional.of(testUser));

        UserDetails userDetails = userDetailsService.loadUserByUsername("ivan@test.com");

        assertNotNull(userDetails);
        assertEquals("ivan@test.com", userDetails.getUsername());
        assertEquals("passwordHash", userDetails.getPassword());

        boolean hasClientRole = false;
        for (GrantedAuthority authority : userDetails.getAuthorities()) {
            if ("ROLE_CLIENT".equals(authority.getAuthority())) {
                hasClientRole = true;
                break;
            }
        }

        assertTrue(hasClientRole, "User should have ROLE_CLIENT authority");
        verify(userRepository).findByEmail("ivan@test.com");
    }

    @Test
    void loadUserByUsername_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail("notfound@test.com")).thenReturn(Optional.empty());

        try {
            userDetailsService.loadUserByUsername("notfound@test.com");
            fail("Expected UsernameNotFoundException");
        } catch (UsernameNotFoundException e) {
            //expected
        }

        verify(userRepository).findByEmail("notfound@test.com");
    }
}