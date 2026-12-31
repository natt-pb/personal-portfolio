package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.config.SiteProperties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;

import org.xml.sax.InputSource;

import static org.junit.jupiter.api.Assertions.*;

class SitemapServiceTest {

    private SitemapService sitemapService;
    private SiteProperties siteProperties;

    @BeforeEach
    void setUp() {

        siteProperties = new SiteProperties();

        siteProperties.setName("Nathaniel Baah");
        siteProperties.setUrl("https://example.com");

        sitemapService = new SitemapService(
                siteProperties,
                new ProjectService(),
                new ArticleService()
        );
    }

    @Test
    void shouldIncludeHomepage() {

        assertTrue(
                sitemapService.getAllUrls()
                        .contains("https://example.com")
        );
    }

    @Test
    void shouldIncludeStaticPages() {

        List<String> urls =
                sitemapService.getAllUrls();

        assertTrue(urls.contains(
                "https://example.com/about"
        ));

        assertTrue(urls.contains(
                "https://example.com/projects"
        ));

        assertTrue(urls.contains(
                "https://example.com/blog"
        ));

        assertTrue(urls.contains(
                "https://example.com/notes"
        ));
    }

    @Test
    void shouldIncludeProjectPages() {

        assertTrue(
                sitemapService.getAllUrls()
                        .contains(
                                "https://example.com/projects/personal-portfolio"
                        )
        );
    }

    @Test
    void shouldIncludeBlogArticles() {

        assertTrue(
                sitemapService.getAllUrls()
                        .contains(
                                "https://example.com/blog/building-my-portfolio"
                        )
        );
    }

    @Test
    void shouldIncludeLearningNotes() {

        assertTrue(
                sitemapService.getAllUrls()
                        .contains(
                                "https://example.com/notes/understanding-big-o"
                        )
        );
    }

    @Test
    void shouldNotContainDuplicateUrls() {

        List<String> urls =
                sitemapService.getAllUrls();

        assertEquals(
                (long) urls.size(),
                urls.stream().distinct().count()
        );
    }

    @Test
    void shouldHandleTrailingSlash() {

        siteProperties.setUrl(
                "https://example.com/"
        );

        assertTrue(
                sitemapService.getAllUrls()
                        .contains(
                                "https://example.com/about"
                        )
        );
    }

    @Test
    void shouldGenerateValidXml() throws Exception {

        String xml =
                sitemapService.generateSitemap();

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);

        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        var document = factory
                .newDocumentBuilder()
                .parse(new InputSource(
                        new StringReader(xml)
                ));

        assertEquals(
                "urlset",
                document.getDocumentElement()
                        .getLocalName()
        );

        assertEquals(
                "http://www.sitemaps.org/schemas/sitemap/0.9",
                document.getDocumentElement()
                        .getNamespaceURI()
        );

        assertEquals(
                sitemapService.getAllUrls().size(),
                document.getElementsByTagNameNS(
                        "http://www.sitemaps.org/schemas/sitemap/0.9",
                        "loc"
                ).getLength()
        );
    }
}