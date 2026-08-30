package com.academy.project.service.impl;

import com.academy.project.dto.RegistrationForm;
import com.academy.project.exception.PasswordDoNotMatchException;
import com.academy.project.exception.UserAlreadyExistsException;
import com.academy.project.model.entity.User;
import com.academy.project.model.entity.enums.Role;
import com.academy.project.model.repository.UserRepository;
import com.academy.project.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User register(RegistrationForm form) {
        log.info("Attempt to register user with email: {}", form.getEmail());

        if (userRepository.existsByEmail(form.getEmail())) {
            log.warn("Registration failed: email {} already exists", form.getEmail());
            throw new UserAlreadyExistsException(form.getEmail());
        }

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            log.warn("Registration failed: passwords do not match for email {}", form.getEmail());
            throw new PasswordDoNotMatchException();
        }

        User user = User.builder()
                .email(form.getEmail())
                .passwordHash(passwordEncoder.encode(form.getPassword()))
                .firstName(form.getFirstName())
                .lastName(form.getLastName())
                .role(Role.CLIENT)
                .build();

        User saved = userRepository.save(user);
        log.info("User registered successfully: id={}, email={}", saved.getId(), saved.getEmail());
        return saved;
    }
}