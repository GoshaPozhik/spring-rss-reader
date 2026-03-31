package com.example.rssreader.controller;

import com.example.rssreader.dto.SourceCreateDto;
import com.example.rssreader.exception.DuplicateResourceException;
import com.example.rssreader.model.RssSource;
import com.example.rssreader.dto.SessionUser;
import com.example.rssreader.service.SourceService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/sources")
public class SourceController {

    private final SourceService sourceService;

    public SourceController(SourceService sourceService) {
        this.sourceService = sourceService;
    }

    @GetMapping
    public String manageSources(HttpSession session, Model model) {
        SessionUser sessionUser = SessionUser.getSessionUserFromSession(session);
        populateModel(model, sessionUser.getId());
        return "sources/manage";
    }

    @PostMapping
    public String addSource(
            @Valid @ModelAttribute("sourceForm") SourceCreateDto sourceForm,
            BindingResult bindingResult,
            HttpSession session,
            Model model
    ) {
        SessionUser sessionUser = SessionUser.getSessionUserFromSession(session);
        if (bindingResult.hasErrors()) {
            populateModel(model, sessionUser.getId());
            return "sources/manage";
        }

        try {
            sourceService.addSource(sessionUser.getId(), sourceForm);
        } catch (DuplicateResourceException exception) {
            bindingResult.rejectValue("url", "duplicate", exception.getMessage());
            populateModel(model, sessionUser.getId());
            return "sources/manage";
        }

        return "redirect:/sources?added=1";
    }

    @PostMapping("/{source}/delete")
    public String deleteSource(@PathVariable("source") RssSource source, HttpSession session) {
        SessionUser sessionUser = SessionUser.getSessionUserFromSession(session);
        sourceService.deleteSource(sessionUser.getId(), source);
        return "redirect:/sources?deleted=1";
    }

    private void populateModel(Model model, long userId) {
        model.addAttribute("sources", sourceService.getUserSources(userId));
        if (!model.containsAttribute("sourceForm")) {
            model.addAttribute("sourceForm", new SourceCreateDto());
        }
    }
}
