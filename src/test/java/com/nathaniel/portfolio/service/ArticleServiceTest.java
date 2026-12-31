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

    @Test
    void shouldSearchArticlesByKeyword() {

        List<Article> results =
                articleService.searchArticles(
                        ArticleType.NOTE,
                        "Big O",
                        ""
                );
        assertEquals(1, results.size());

        assertEquals(
                "understanding-big-o",
                results.getFirst().getSlug()
        );
    }

    @Test
    void shouldSearchIgnoringCase() {

        List<Article> results = articleService.searchArticles(
                ArticleType.NOTE,
                "PYTHON",
                ""

        );

        assertFalse(results.isEmpty());
    }

    @Test
    void shouldFilterArticlesByTag() {

        List<Article> results =
                articleService.searchArticles(
                        ArticleType.NOTE,
                        "",
                        "DSA"
                );

        assertFalse(results.isEmpty());

        assertTrue(
                results.stream().allMatch(
                        article ->
                                article.getTags().contains("DSA")
                )

        );
    }

    @Test
    void shouldCombineKeywordAndTag() {

        List<Article> results =
                articleService.searchArticles(
                        ArticleType.NOTE,
                        "Big O",
                        "DSA"
                );

        assertEquals(1, results.size());
    }

    @Test
    void shouldReturnNoMatchingArticles() {

        List<Article> results =
                articleService.searchArticles(
                        ArticleType.NOTE,
                        "nonexistentkeyword",
                        ""
                );

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldReturnAllNotesForEmptySearch() {

        List<Article> results =
                articleService.searchArticles(
                        ArticleType.NOTE,
                        "",
                        ""
                );

        assertEquals(
                articleService.getArticlesByType(
                        ArticleType.NOTE
                ),
                results
        );
    }

    @Test
    void shouldNotReturnArticlesOfWrongType() {

        List<Article> results =
                articleService.searchArticles(
                        ArticleType.BLOG,
                        "Big O",
                        ""
                );

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldRetrieveAvailableTags() {

        List<String> tags =
                articleService.getTagsByType(
                        ArticleType.NOTE
                );

        assertTrue(tags.contains("DSA"));
        assertTrue(tags.contains("Python"));
        assertTrue(tags.contains("Algorithms"));
    }

    @Test
    void shouldRecommendArticleWithSharedTags() {

        Article sample = new Article(
                "sample-note",
                "Sample Note",
                "A sample article for testing.",
                java.time.LocalDate.of(2026, 12, 31),
                List.of("DSA", "Algorithms"),
                ArticleType.NOTE,
                "unused.md"
        );

        List<Article> related =
                articleService.getRelatedArticles(
                        sample,
                        3
                );

        assertTrue(
                related.stream().anyMatch(
                        article -> article.getSlug()
                                .equals("understanding-big-o")
                )
        );
    }

    @Test
    void shouldNotRecommendCurrentArticle() {

        Article article = articleService
                .getArticleBySlug(
                        "understanding-big-o",
                        ArticleType.NOTE
                )
                .orElseThrow();

        List<Article> related =
                articleService.getRelatedArticles(
                        article,
                        3
                );

        assertTrue(
                related.stream().noneMatch(
                        candidate ->
                                candidate.getSlug()
                                        .equals(article.getSlug())
                )
        );
    }

    @Test
    void shouldReturnEmptyForZeroLimit() {

        Article article = articleService
                .getArticleBySlug(
                        "understanding-big-o",
                        ArticleType.NOTE
                )
                .orElseThrow();

        assertTrue(
                articleService.getRelatedArticles(
                        article,
                        0
                ).isEmpty()
        );
    }

    @Test
    void shouldRespectRecommendationLimit() {

        Article article = articleService
                .getArticleBySlug(
                        "understanding-big-o",
                        ArticleType.NOTE
                )
                .orElseThrow();

        List<Article> related =
                articleService.getRelatedArticles(
                        article,
                        3
                );

        assertTrue(related.size() <= 3);
    }

}