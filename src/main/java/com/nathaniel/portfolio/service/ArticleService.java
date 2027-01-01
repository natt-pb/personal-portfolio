package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Article;
import com.nathaniel.portfolio.model.ArticleType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;



@Service
public class ArticleService {

    private static final int WORDS_PER_MINUTE = 200;

    private static final List<Article> DEFAULT_ARTICLES = List.of(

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

    private final List<Article> articles;

    public ArticleService() {
        this(DEFAULT_ARTICLES);
    }

    ArticleService(List<Article> articles) {
        this.articles = List.copyOf(articles);
    }

    private record ArticleMatch(
            Article article,
            long score
    ) {}

    private boolean matchesKeyword( Article article, String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String searchTerm = keyword
                .strip()
                .toLowerCase(Locale.ROOT);

        return article.getTitle()
                .toLowerCase(Locale.ROOT)
                .contains(searchTerm)

                || article.getDescription()
                .toLowerCase(Locale.ROOT)
                .contains(searchTerm)

                || article.getTags()
                .stream()
                .anyMatch( tag ->
                        tag.toLowerCase(Locale.ROOT)
                                .contains(searchTerm)
                );
    }

    private boolean matchesTag(
            Article article, String selectedTag) {
        if (selectedTag == null || selectedTag.isBlank()) {
            return true;
        }

        return article.getTags()
                .stream()
                .anyMatch( tag ->
                        tag.equalsIgnoreCase(
                                selectedTag.strip()
                        )
                );
    }

    private long countSharedTags(
            Article article,
            Set<String> currentTags) {

        return article.getTags()
                .stream()
                .map(tag ->
                        tag.toLowerCase(Locale.ROOT)
                )
                .distinct()
                .filter(currentTags::contains)
                .count();
    }

    public List<Article> searchArticles(
            ArticleType type,
            String keyword,
            String tag) {

        return articles.stream()

                .filter(article ->
                        article.getType() == type
                )

                .filter(article ->
                        matchesKeyword(article, keyword)
                )

                .filter(article ->
                        matchesTag(article, tag)
                )

                .sorted(
                        Comparator.comparing(
                                Article::getPublishedDate
                        ).reversed()
                )

                .toList();
    }

    public List<String> getTagsByType(
            ArticleType type) {

        return articles.stream()

                .filter(article ->
                        article.getType() == type
                )

                .flatMap(article ->
                        article.getTags().stream()
                )

                .distinct()

                .sorted(String.CASE_INSENSITIVE_ORDER)

                .toList();
    }

    public List<Article> getRelatedArticles(
            Article currentArticle, int limit) {

        if (limit <= 0) {
            return List.of();
        }

        Set<String> currentTags =
                currentArticle.getTags()
                        .stream()
                        .map(tag ->
                                tag.toLowerCase(Locale.ROOT)
                        )
                        .collect(Collectors.toSet());

        return articles.stream()

                .filter(article ->
                        article.getType()
                                == currentArticle.getType()
                )

                .filter(article ->
                        !article.getSlug().equals(
                                currentArticle.getSlug()
                        )
                )

                .map(article ->
                        new ArticleMatch(
                                article,
                                countSharedTags(
                                        article,
                                        currentTags
                                )
                        )
                )

                .filter(match -> match.score() > 0)

                .sorted(
                        Comparator.comparingLong(
                                        ArticleMatch::score
                                ).reversed()
                                .thenComparing(
                                        match ->
                                                match.article()
                                                        .getPublishedDate(),
                                        Comparator.reverseOrder()
                                )
                )

                .limit(limit)

                .map(ArticleMatch::article)

                .toList();
    }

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
