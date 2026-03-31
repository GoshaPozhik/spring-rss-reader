package com.example.rssreader.filter;

import com.example.rssreader.dto.SessionUser;
import com.example.rssreader.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component("loginProcessingFilter")
public class LoginProcessingFilter extends OncePerRequestFilter {

    private final UserService userService;

    public LoginProcessingFilter(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod()) && "/login".equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String username = request.getParameter("username") == null ? "" : request.getParameter("username").trim();
        String password = request.getParameter("password") == null ? "" : request.getParameter("password");

        if (username.isBlank() || password.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/login?error=1");
            return;
        }

        userService.authenticate(username, password)
                .ifPresentOrElse(sessionUser -> login(request, response, sessionUser), () -> redirectWithError(request, response));
    }

    private void login(HttpServletRequest request, HttpServletResponse response, SessionUser sessionUser) {
        try {
            request.getSession(true).setAttribute(SessionUser.SESSION_KEY, sessionUser);
            response.sendRedirect(request.getContextPath() + "/feed");
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot complete login redirect.", exception);
        }
    }

    private void redirectWithError(HttpServletRequest request, HttpServletResponse response) {
        try {
            response.sendRedirect(request.getContextPath() + "/login?error=1");
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot redirect after failed login.", exception);
        }
    }
}
