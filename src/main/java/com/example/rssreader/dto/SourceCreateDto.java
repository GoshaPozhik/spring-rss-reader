package com.example.rssreader.dto;

import com.example.rssreader.validation.ValidRss;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SourceCreateDto {

    @NotBlank(message = "Укажите название источника.")
    @Size(max = 120, message = "Название источника не должно превышать 120 символов.")
    private String title;

    @NotBlank(message = "Укажите URL RSS-ленты.")
    @Size(max = 500, message = "URL не должен превышать 500 символов.")
    @ValidRss
    private String url;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
