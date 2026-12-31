package com.nathaniel.portfolio.controller;

import com.nathaniel.portfolio.config.SiteProperties;
import com.nathaniel.portfolio.service.SitemapService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SeoController {

    private final SitemapService sitemapService;
    private final SiteProperties siteProperties;

    public SeoController(
            SitemapService sitemapService,
            SiteProperties siteProperties) {

        this.sitemapService = sitemapService;
        this.siteProperties = siteProperties;
    }

    @GetMapping(
            value = "/sitemap.xml",
            produces = MediaType.APPLICATION_XML_VALUE
    )
    public String sitemap() {

        return sitemapService.generateSitemap();
    }

    @GetMapping(
            value = "/robots.txt",
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public String robots() {

        String baseUrl = siteProperties.getUrl()
                .replaceAll("/+$", "");

        return """
                User-agent: *
                Allow: /

                Sitemap: %s/sitemap.xml
                """.formatted(baseUrl);
    }
}