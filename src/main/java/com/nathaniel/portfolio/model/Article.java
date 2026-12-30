package com.nathaniel.portfolio.model;

import java.time.LocalDate;
import java.util.List;

public class Article {

    private final String slug;
    private final String title;
    private final String description;
    private final LocalDate publishedDate;
    private final List<String> tags;
    private final ArticleType type;
    private final String contentPath;

    public Article(String slug,
                   String title,
                   String description,
                   LocalDate publishedDate,
                   List<String> tags,
                   ArticleType type,
                   String contentPath) {

        this.slug = slug;
        this.title = title;
        this.description = description;
        this.publishedDate = publishedDate;
        this.tags = List.copyOf(tags);
        this.type = type;
        this.contentPath = contentPath;
    }

    public String getSlug() {
        return slug;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getPublishedDate() {
        return publishedDate;
    }

    public List<String> getTags() {
        return tags;
    }

    public ArticleType getType() {
        return type;
    }

    public String getContentPath() {
        return contentPath;
    }
}