package com.example.rssreader.controller;

import com.example.rssreader.dto.UserRegisterDto;
import com.example.rssreader.exception.DuplicateResourceException;
import com.example.rssreader.dto.SessionUser;
import com.example.rssreader.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Objects;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute(SessionUser.SESSION_KEY) != null) {
            return "redirect:/feed";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute(SessionUser.SESSION_KEY) != null) {
            return "redirect:/feed";
        }
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new UserRegisterDto());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerForm") UserRegisterDto registerForm,
            BindingResult bindingResult,
            HttpSession session
    ) {
        if (session.getAttribute(SessionUser.SESSION_KEY) != null) {
            return "redirect:/feed";
        }

        if (!Objects.equals(registerForm.getPassword(), registerForm.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Пароли не совпадают.");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(registerForm);
        } catch (DuplicateResourceException exception) {
            bindingResult.rejectValue("username", "duplicate", exception.getMessage());
            return "auth/register";
        }

        return "redirect:/login?registered=1";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=1";
    }
}
