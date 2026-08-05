package com.academy.project.service;

import com.academy.project.dto.RegistrationForm;
import com.academy.project.model.entity.User;

public interface UserService {
    User register(RegistrationForm form);
}
