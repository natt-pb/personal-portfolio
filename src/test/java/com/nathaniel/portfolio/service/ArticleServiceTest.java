package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Article;
import com.nathaniel.portfolio.model.ArticleType;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ArticleServiceTest {

    private final ArticleService articleService =
            new ArticleService();

    @Test
    void shouldReturnAllArticles() {

        List<Article> articles =
                articleService.getAllArticles();

        assertEquals(2, articles.size());
    }

    @Test
    void shouldReturnOnlyBlogArticles() {

        List<Article> articles =
                articleService.getArticlesByType(
                        ArticleType.BLOG
                );

        assertFalse(articles.isEmpty());

        assertTrue(
                articles.stream().allMatch(
                        article ->
                                article.getType() == ArticleType.BLOG
                )
        );
    }

    @Test
    void shouldReturnOnlyLearningNotes() {

        List<Article> articles =
                articleService.getArticlesByType(
                        ArticleType.NOTE
                );

        assertFalse(articles.isEmpty());

        assertTrue(
                articles.stream().allMatch(
                        article ->
                                article.getType() == ArticleType.NOTE
                )
        );
    }

    @Test
    void shouldFindArticleBySlug() {

        Optional<Article> article =
                articleService.getArticleBySlug(
                        "understanding-big-o",
                        ArticleType.NOTE
                );

        assertTrue(article.isPresent());

        assertEquals(
                "Understanding Big O Notation",
                article.orElseThrow().getTitle()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownSlug() {

        Optional<Article> article =
                articleService.getArticleBySlug(
                        "nonexistent",
                        ArticleType.BLOG
                );

        assertTrue(article.isEmpty());
    }

    @Test
    void shouldRejectIncorrectArticleType() {

        Optional<Article> article =
                articleService.getArticleBySlug(
                        "understanding-big-o",
                        ArticleType.BLOG
                );

        assertTrue(article.isEmpty());
    }

    @Test
    void shouldEstimateReadingTime() {

        String content = "<p>"
                + "word ".repeat(450)
                + "</p>";

        assertEquals(
                3,
                articleService.estimateReadingTime(content)
        );
    }

    @Test
    void shouldReturnMinimumReadingTime() {

        assertEquals(
                1,
                articleService.estimateReadingTime("")
        );
    }

    @Test
    void shouldSortArticlesNewestFirst() {

        List<Article> articles =
                articleService.getAllArticles();

        for (int i = 1; i < articles.size(); i++) {

            assertFalse(
                    articles.get(i - 1)
                            .getPublishedDate()
                            .isBefore(
                                    articles.get(i)
                                            .getPublishedDate()
                            )
            );
        }
    }
}