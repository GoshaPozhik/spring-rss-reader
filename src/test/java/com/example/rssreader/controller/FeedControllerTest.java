package com.example.rssreader.controller;

import com.example.rssreader.handler.GlobalExceptionHandler;
import com.example.rssreader.model.FeedPage;
import com.example.rssreader.model.Post;
import com.example.rssreader.dto.SessionUser;
import com.example.rssreader.service.FeedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class FeedControllerTest {

    @Mock
    private FeedService feedService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FeedController(feedService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void feedRedirectsToLoginWhenSessionHasNoUser() throws Exception {
        mockMvc.perform(get("/feed").session(new MockHttpSession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void feedReturnsViewForAuthenticatedUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionUser.SESSION_KEY, new SessionUser(1L, "reader"));
        when(feedService.getFeedPage(1L, 1)).thenReturn(new FeedPage(List.of(), 1, 1, 0));

        mockMvc.perform(get("/feed").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("feed/index"))
                .andExpect(model().attributeExists("feedPage"));
    }

    @Test
    void postReturnsViewForAuthenticatedUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionUser.SESSION_KEY, new SessionUser(1L, "reader"));
        when(feedService.getPost(1L, 37L)).thenReturn(
                new Post(37L, 5L, "Habr", "News", "Desc", "https://example.com", null)
        );

        mockMvc.perform(get("/posts/37").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("feed/post"))
                .andExpect(model().attributeExists("post"));
    }
}
