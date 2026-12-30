package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Article;
import com.nathaniel.portfolio.model.ArticleType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;



@Service
public class ArticleService {

    private static final int WORDS_PER_MINUTE = 200;

    private final List<Article> articles = List.of(

            new Article(
                    "building-my-portfolio",
                    "Building My Personal Technical Portfolio",
                    "Exploring Java, Spring Boot and server-side rendering while building my portfolio.",
                    LocalDate.of(2026, 12, 30),
                    List.of("Java", "Spring Boot", "Web Development"),
                    ArticleType.BLOG,
                    "content/blog/building-my-portfolio.md"
            ),

            new Article(
                    "understanding-big-o",
                    "Understanding Big O Notation",
                    "An introduction to algorithm analysis, time complexity and space complexity.",
                    LocalDate.of(2026, 12, 30),
                    List.of("DSA", "Algorithms", "Python"),
                    ArticleType.NOTE,
                    "content/notes/understanding-big-o.md"
            )
    );

    public List<Article> getAllArticles() {

        return articles.stream()
                .sorted(
                        Comparator.comparing(
                                Article::getPublishedDate
                        ).reversed()
                )
                .toList();
    }

    public List<Article> getArticlesByType(ArticleType type) {

        return articles.stream()
                .filter(article -> article.getType() == type)
                .sorted(
                        Comparator.comparing(
                                Article::getPublishedDate
                        ).reversed()
                )
                .toList();
    }

    public Optional<Article> getArticleBySlug(
            String slug, ArticleType type) {

        return articles.stream()
                .filter(article ->
                        article.getSlug().equals(slug)
                                && article.getType() == type
                )
                .findFirst();
    }

    public int estimateReadingTime(String html) {

        String plainText = html
                .replaceAll("<[^>]*>", " ")
                .strip();

        if (plainText.isEmpty()) {
            return 1;
        }

        int wordCount = plainText.split("\\s+").length;

        return Math.max(
                1,
                (int) Math.ceil(
                        wordCount / (double) WORDS_PER_MINUTE
                )
        );
    }
}