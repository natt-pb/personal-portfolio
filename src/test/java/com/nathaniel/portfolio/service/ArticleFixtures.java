package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Article;
import com.nathaniel.portfolio.model.ArticleType;

import java.time.LocalDate;
import java.util.List;

final class ArticleFixtures {
    private ArticleFixtures() {}

    static ArticleService catalog() {
        return new ArticleService(List.of(
                note("understanding-big-o", "Understanding Big O Notation", 3,
                        "DSA", "Algorithms", "Python"),
                note("older", "Queues", 1, "DSA"),
                note("strong", "Trees", 2, "DSA", "Algorithms"),
                note("recent", "Lists", 6, "algorithms"),
                note("middle", "Stacks", 4, "DSA"),
                note("unrelated", "Networking", 7, "TCP"),
                new Article("blog", "Blog", "Only in the blog", LocalDate.of(2026, 1, 5),
                        List.of("DSA", "Algorithms", "Python"), ArticleType.BLOG,
                        "content/blog/building-my-portfolio.md")
        ));
    }

    private static Article note(String slug, String title, int day, String... tags) {
        return new Article(slug, title, "Study guide for " + title,
                LocalDate.of(2026, 1, day), List.of(tags), ArticleType.NOTE,
                "content/notes/understanding-big-o.md");
    }
}
