package com.example.rssreader.service;

import com.example.rssreader.model.ParsedPost;

import java.util.List;

public interface RssParserService {

    boolean isReadable(String url);

    List<ParsedPost> read(String url);
}
