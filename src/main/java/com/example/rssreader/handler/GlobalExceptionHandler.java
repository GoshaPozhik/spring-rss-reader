package com.example.rssreader.handler;

import com.example.rssreader.exception.AuthenticationException;
import com.example.rssreader.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AuthenticationException.class)
    public ModelAndView handleAuthentication() {
        return new ModelAndView("redirect:/login");
    }

    @ExceptionHandler({ResourceNotFoundException.class, ConversionFailedException.class, NoHandlerFoundException.class})
    public ModelAndView handleNotFound(Exception exception, HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        ModelAndView modelAndView = new ModelAndView("error/404");
        modelAndView.addObject("message", resolveMessage(exception, "Запрошенный ресурс не найден."));
        return modelAndView;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception exception, HttpServletResponse response) {
        LOGGER.error("Unhandled application error", exception);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        ModelAndView modelAndView = new ModelAndView("error/500");
        modelAndView.addObject("message", "Мы не смогли обработать запрос. Попробуйте ещё раз немного позже.");
        return modelAndView;
    }

    private String resolveMessage(Exception exception, String fallback) {
        return exception.getMessage() == null || exception.getMessage().isBlank() ? fallback : exception.getMessage();
    }
}
