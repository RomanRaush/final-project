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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public User register(RegistrationForm form) {

        if (userRepository.existsByEmail(form.getEmail())) {
            throw new UserAlreadyExistsException(form.getEmail());
        }

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new PasswordDoNotMatchException();
        }

        User user = User.builder()
                .email(form.getEmail())
                .passwordHash(passwordEncoder.encode(form.getPassword()))
                .firstName(form.getFirstName())
                .lastName(form.getFirstName())
                .role(Role.CLIENT)
                .build();

        return userRepository.save(user);
    }
}