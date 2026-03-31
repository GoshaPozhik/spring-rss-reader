package com.example.rssreader.exception;

public class FeedReadException extends RuntimeException {

    public FeedReadException(String message, Throwable cause) {
        super(message, cause);
    }

    public FeedReadException(String message) {
        super(message);
    }
}
