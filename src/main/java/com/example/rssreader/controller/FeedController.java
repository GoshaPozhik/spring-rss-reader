package com.example.rssreader.controller;

import com.example.rssreader.dto.SessionUser;
import com.example.rssreader.service.FeedService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping({"/", "/feed"})
    public String feed(@RequestParam(name = "page", defaultValue = "1") int page, HttpSession session, Model model) {
        SessionUser sessionUser = SessionUser.getSessionUserFromSession(session);
        model.addAttribute("feedPage", feedService.getFeedPage(sessionUser.getId(), page));
        return "feed/index";
    }

    @GetMapping("/posts/{postId}")
    public String post(@PathVariable("postId") long postId, HttpSession session, Model model) {
        SessionUser sessionUser = SessionUser.getSessionUserFromSession(session);
        model.addAttribute("post", feedService.getPost(sessionUser.getId(), postId));
        return "feed/post";
    }
}
