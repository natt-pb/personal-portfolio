package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.config.SiteProperties;
import com.nathaniel.portfolio.model.Article;
import com.nathaniel.portfolio.model.ArticleType;
import com.nathaniel.portfolio.model.Project;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLStreamException;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

@Service
public class SitemapService {

    private final SiteProperties siteProperties;
    private final ProjectService projectService;
    private final ArticleService articleService;

    public SitemapService(
            SiteProperties siteProperties,
            ProjectService projectService,
            ArticleService articleService) {

        this.siteProperties = siteProperties;
        this.projectService = projectService;
        this.articleService = articleService;
    }

    public List<String> getAllUrls() {

        List<String> urls = new ArrayList<>();

        // Static pages
        urls.add(buildUrl());
        urls.add(buildUrl("about"));
        urls.add(buildUrl("projects"));
        urls.add(buildUrl("blog"));
        urls.add(buildUrl("notes"));

        // Project detail pages
        for (Project project :
                projectService.getAllProjects()) {

            urls.add(buildUrl(
                    "projects",
                    project.getSlug()
            ));
        }

        // Article detail pages
        for (Article article :
                articleService.getAllArticles()) {

            String basePath =
                    article.getType() == ArticleType.BLOG
                            ? "blog"
                            : "notes";

            urls.add(buildUrl(
                    basePath,
                    article.getSlug()
            ));
        }

        return List.copyOf(urls);
    }

    private String buildUrl(String... segments) {

        String baseUrl = siteProperties.getUrl()
                .replaceAll("/+$", "");

        return UriComponentsBuilder
                .fromUriString(baseUrl)
                .pathSegment(segments)
                .build()
                .encode()
                .toUriString();
    }

    public String generateSitemap() {

        StringWriter output = new StringWriter();

        try {

            XMLStreamWriter writer =
                    XMLOutputFactory.newFactory()
                            .createXMLStreamWriter(output);

            writer.writeStartDocument("UTF-8", "1.0");

            writer.writeStartElement("urlset");

            writer.writeDefaultNamespace(
                    "http://www.sitemaps.org/schemas/sitemap/0.9"
            );

            for (String url : getAllUrls()) {

                writer.writeStartElement("url");

                writer.writeStartElement("loc");
                writer.writeCharacters(url);
                writer.writeEndElement();

                writer.writeEndElement();
            }

            writer.writeEndElement();
            writer.writeEndDocument();

            writer.flush();
            writer.close();

            return output.toString();

        } catch (XMLStreamException exception) {

            throw new IllegalStateException(
                    "Unable to generate sitemap",
                    exception
            );
        }
    }
}