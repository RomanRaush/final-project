package com.academy.project.dto;

import com.academy.project.model.entity.enums.Role;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id;
    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private Role role = Role.CLIENT;
    private LocalDateTime createdAt;
}
