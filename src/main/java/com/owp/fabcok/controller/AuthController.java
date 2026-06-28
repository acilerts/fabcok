package com.owp.fabcok.controller;

import com.owp.fabcok.dto.RegisterDto;
import com.owp.fabcok.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDto", new RegisterDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerDto") RegisterDto dto, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.confirmPassword", "Lozinke se ne poklapaju");
            return "auth/register";
        }

        if (userService.existsByUsername(dto.getUsername())) {
            result.rejectValue("username", "error.username" , "Korisnicko ime je zauzeto");
            return "auth/register";
        }

        if (userService.existsByEmail(dto.getEmail())) {
            result.rejectValue("email", "error.email" , "Email je vec registrovan");
        }

        userService.register(dto);
        return "redirect:/auth/login?registered=true";

    }

}
