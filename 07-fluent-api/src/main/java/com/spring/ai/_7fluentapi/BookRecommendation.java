package com.spring.ai._7fluentapi;

public record BookRecommendation(
        String title,
        String author,
        String publicationYear,
        String genre,
        String pageCount,
        String summary
) {
}