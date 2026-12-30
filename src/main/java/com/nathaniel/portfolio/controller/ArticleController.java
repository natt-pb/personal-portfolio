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

    @GetMapping("/blog")
    public String blog(Model model) {

        model.addAttribute(
                "articles",
                articleService.getArticlesByType(
                        ArticleType.BLOG
                )
        );

        model.addAttribute("pageTitle", "Blog");
        model.addAttribute("eyebrow", "MY THOUGHTS");
        model.addAttribute("basePath", "/blog");

        model.addAttribute(
                "pageDescription",
                "Articles on software engineering, data systems, "
                        + "technology and my experiences building projects."
        );

        return "articles";
    }

    @GetMapping("/notes")
    public String notes(Model model) {

        model.addAttribute(
                "articles",
                articleService.getArticlesByType(
                        ArticleType.NOTE
                )
        );

        model.addAttribute("pageTitle", "Learning Notes");
        model.addAttribute("eyebrow", "CONTINUOUS LEARNING");
        model.addAttribute("basePath", "/notes");

        model.addAttribute(
                "pageDescription",
                "A growing collection of technical concepts, "
                        + "study notes and things I learn along the way."
        );

        return "articles";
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

        return "article-details";
    }
}