package com.logbox.logbox.controller;

import com.logbox.logbox.dto.auth.RegisterRequestDTO;
import com.logbox.logbox.exception.DuplicateResourceException;
import com.logbox.logbox.service.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @GetMapping("/login")
    public String loginPage(Authentication auth) {
        return isAuthenticated(auth) ? "redirect:/" : "login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication auth) {
        return isAuthenticated(auth) ? "redirect:/" : "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequestDTO request,
                           BindingResult result,
                           @RequestParam String confirmPassword,
                           Model model) {
        Map<String, String> errors = new HashMap<>();
        result.getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));

        if (request.password() != null && !request.password().equals(confirmPassword)) {
            errors.put("confirmPassword", "Passwords do not match.");
        }

        if (errors.isEmpty()) {
            try {
                userService.createUser(request);
                return "redirect:/login?registered";
            } catch (DuplicateResourceException e) {
                model.addAttribute("formError", e.getMessage());
            }
        }

        model.addAttribute("errors", errors);
        model.addAttribute("username", request.username());
        model.addAttribute("email", request.email());
        return "register"; // the password is deliberately never sent back to the page
    }

    private boolean isAuthenticated(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
}