package com.example.rssreader.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserRegisterDto {

    @NotBlank(message = "Укажите логин.")
    @Size(min = 3, max = 64, message = "Логин должен содержать от 3 до 64 символов.")
    @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Логин может содержать только латинские буквы, цифры и символы ._-")
    private String username;

    @NotBlank(message = "Укажите пароль.")
    @Size(min = 6, max = 128, message = "Пароль должен содержать от 6 до 128 символов.")
    private String password;

    @NotBlank(message = "Повторите пароль.")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
