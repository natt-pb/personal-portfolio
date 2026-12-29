package com.nathaniel.portfolio.model;

import java.util.List;

public class Project {
    private final String title;
    private final String description;
    private final List<String> technologies;
    private final String status;
    private final String githubUrl;
    private final boolean featured;

    public Project(String title,
                   String description,
                   List<String> technologies,
                   String status,
                   String githubUrl,
                   boolean featured) {

        this.title = title;
        this.description = description;
        this.technologies = List.copyOf(technologies);
        this.status = status;
        this.githubUrl = githubUrl;
        this.featured = featured;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTechnologies() {
        return technologies;
    }

    public String getStatus() {
        return status;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public boolean isFeatured() {
        return featured;
    }
}

