package com.academy.project.controller;

import com.academy.project.dto.RegistrationForm;
import com.academy.project.exception.PasswordDoNotMatchException;
import com.academy.project.exception.UserAlreadyExistsException;
import com.academy.project.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;

    @GetMapping("/register")
    public String showRegistrationForm (Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("form") RegistrationForm form,
            BindingResult result,
            Model model
    ) {

        log.info("POST /register for email={}", form.getEmail());

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(form);
        } catch (UserAlreadyExistsException | PasswordDoNotMatchException e) {
            log.error("Registration error: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }

        return "redirect:/register/success";
    }

    @GetMapping("/register/success")
    public String success() {
        return "auth/success";
    }
}
