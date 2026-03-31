package com.example.rssreader.service;

import com.example.rssreader.dto.UserRegisterDto;
import com.example.rssreader.dto.SessionUser;

import java.util.Optional;

public interface UserService {

    void register(UserRegisterDto registerDto);

    Optional<SessionUser> authenticate(String username, String password);
}
