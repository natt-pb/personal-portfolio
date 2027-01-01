package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Article;
import com.nathaniel.portfolio.model.ArticleType;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class ArticleServiceTest {

    private final ArticleService articleService =
            ArticleFixtures.catalog();

    @Test
    void shouldReturnAllArticles() {

        List<Article> articles =
                articleService.getAllArticles();

        assertThat(articles).extracting(Article::getSlug).containsExactlyInAnyOrder(
                "older", "strong", "understanding-big-o", "middle", "blog", "recent", "unrelated");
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
        assertThat(articleService.getAllArticles()).extracting(Article::getSlug)
                .containsExactly("unrelated", "recent", "blog", "middle",
                        "understanding-big-o", "strong", "older");
        assertThat(articleService.getArticlesByType(ArticleType.NOTE)).extracting(Article::getSlug)
                .containsExactly("unrelated", "recent", "middle", "understanding-big-o", "strong", "older");
    }

    @Test
    void shouldSearchArticlesByKeyword() {
        assertThat(articleService.searchArticles(ArticleType.NOTE, "Big O", ""))
                .extracting(Article::getSlug).containsExactly("understanding-big-o");
        assertThat(articleService.searchArticles(ArticleType.NOTE, "study guide", " dsa "))
                .extracting(Article::getSlug).containsExactly("middle", "understanding-big-o", "strong", "older");
    }

    @Test
    void shouldSearchIgnoringCase() {
        assertThat(articleService.searchArticles(ArticleType.NOTE, "PYTHON", ""))
                .extracting(Article::getSlug).containsExactly("understanding-big-o");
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
        assertThat(articleService.searchArticles(ArticleType.NOTE, "Big O", "DSA"))
                .extracting(Article::getSlug).containsExactly("understanding-big-o");
        assertThat(articleService.searchArticles(ArticleType.NOTE, "Big O", "TCP")).isEmpty();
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
        Article current = articleService.getArticleBySlug("understanding-big-o", ArticleType.NOTE)
                .orElseThrow();
        assertThat(articleService.getRelatedArticles(current, 10)).extracting(Article::getSlug)
                .containsExactly("strong", "recent", "middle", "older");
        assertThat(articleService.getRelatedArticles(current, 3)).extracting(Article::getSlug)
                .containsExactly("strong", "recent", "middle");
    }

}