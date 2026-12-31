package com.nathaniel.portfolio.controller;

import com.nathaniel.portfolio.model.Article;
import com.nathaniel.portfolio.model.ArticleType;
import com.nathaniel.portfolio.service.ArticleService;
import com.nathaniel.portfolio.service.MarkdownService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final MarkdownService markdownService;

    public ArticleController(
            ArticleService articleService,
            MarkdownService markdownService) {

        this.articleService = articleService;
        this.markdownService = markdownService;
    }

    private String renderArticleListing(
            ArticleType type,
            String query,
            String tag,
            Model model) {

        boolean isBlog = type == ArticleType.BLOG;

        query = query.strip();
        tag = tag.strip();

        List<Article> articles =
                articleService.searchArticles(
                        type,
                        query,
                        tag
                );

        model.addAttribute("articles", articles);

        model.addAttribute(
                "availableTags",
                articleService.getTagsByType(type)
        );

        model.addAttribute("query", query);
        model.addAttribute("selectedTag", tag);
        model.addAttribute("resultCount", articles.size());

        model.addAttribute(
                "pageTitle",
                isBlog ? "Blog" : "Learning Notes"
        );

        model.addAttribute(
                "eyebrow",
                isBlog ? "MY THOUGHTS" : "CONTINUOUS LEARNING"
        );

        model.addAttribute(
                "basePath",
                isBlog ? "/blog" : "/notes"
        );

        model.addAttribute(
                "pageDescription",
                isBlog
                        ? "Articles on software engineering, data systems, technology and my experiences building projects."
                        : "A growing collection of technical concepts, study notes and things I learn along the way."
        );

        model.addAttribute(
                "seoDescription",
                isBlog
                        ? "Articles about software engineering, "
                        + "data systems and technology."
                        : "Technical learning notes covering "
                        + "algorithms, programming and computer science."
        );

        return "articles";
    }

    @GetMapping("/blog")
    public String blog(
            @RequestParam(name = "q", defaultValue = "")
            String query,

            @RequestParam(name = "tag", defaultValue = "")
            String tag,

            Model model) {

        return renderArticleListing(
                ArticleType.BLOG,
                query,
                tag,
                model
        );
    }

    @GetMapping("/notes")
    public String notes(
            @RequestParam(name = "q", defaultValue = "")
            String query,

            @RequestParam(name = "tag", defaultValue = "")
            String tag,

            Model model) {

        return renderArticleListing(
                ArticleType.NOTE,
                query,
                tag,
                model
        );
    }

    @GetMapping("/blog/{slug}")
    public String blogDetails(
            @PathVariable("slug") String slug,
            Model model) {

        return renderArticle(
                slug,
                ArticleType.BLOG,
                model
        );
    }

    @GetMapping("/notes/{slug}")
    public String noteDetails(
            @PathVariable("slug") String slug,
            Model model) {

        return renderArticle(
                slug,
                ArticleType.NOTE,
                model
        );
    }

    private String renderArticle(
            String slug,
            ArticleType type,
            Model model) {

        Article article = articleService
                .getArticleBySlug(slug, type)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Article not found"
                        )
                );

        String content = markdownService.readAndRender(
                article.getContentPath()
        );

        model.addAttribute("article", article);
        model.addAttribute("enableHighlighting", true);
        model.addAttribute("content", content);

        model.addAttribute(
                "readingTime",
                articleService.estimateReadingTime(content)
        );

        model.addAttribute(
                "basePath",
                type == ArticleType.BLOG ? "/blog" : "/notes"
        );

        model.addAttribute(
                "backLabel",
                type == ArticleType.BLOG
                        ? "Back to Blog"
                        : "Back to Learning Notes"
        );

        model.addAttribute(
                "relatedArticles",
                articleService.getRelatedArticles(
                        article,
                        3
                )
        );

        model.addAttribute(
                "seoDescription",
                article.getDescription()
        );
        model.addAttribute("ogType", "article");

        return "article-details";
    }
}
