package com.nathaniel.portfolio.controller;

import com.nathaniel.portfolio.TestDatabase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Year;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "site.url=https://portfolio.example")
@AutoConfigureMockMvc
@TestDatabase
class PublicPagesTest {
    private static final String SITE = "https://portfolio.example";

    @Autowired
    private MockMvc mvc;

    private static String normalizeWhitespace(String html) {
        return html.replaceAll("\\s+", " ");
    }

    @ParameterizedTest
    @CsvSource({
            "/, index, Nathaniel Baah.",
            "/about, about, About Me.",
            "/projects, projects, Projects.",
            "/blog, articles, Blog",
            "/notes, articles, Learning Notes",
            "/projects/personal-portfolio, project-details, Personal Portfolio",
            "/projects/etl-pipeline, project-details, ETL Pipeline",
            "/projects/data-warehouse, project-details, Data Warehouse",
            "/projects/real-time-streaming, project-details, Real-Time Streaming Pipeline",
            "/blog/building-my-portfolio, article-details, Building My Personal Technical Portfolio",
            "/notes/understanding-big-o, article-details, Understanding Big O Notation"
    })
    void rendersPublicPageWithCanonicalMetadata(String path, String template, String heading)
            throws Exception {
        String html = mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(view().name(template))
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        String title = switch (path) {
            case "/" -> "Home";
            case "/about" -> "About";
            case "/projects" -> "Projects";
            default -> heading;
        } + " | Nathaniel Baah";
        assertThat(normalizeWhitespace(html)).contains("<h1>" + heading + "</h1>",
                "rel=\"canonical\" href=\"" + SITE + path + "\"",
                "property=\"og:url\" content=\"" + SITE + path + "\"",
                "name=\"robots\" content=\"index, follow\"")
                .containsPattern("name=\"description\"\\s+content=\"[^\"]+\"")
                .contains("<title>" + title + "</title>",
                "property=\"og:title\" content=\"" + title + "\"",
                "name=\"twitter:title\" content=\"" + title + "\"");
    }

    @Test
    void homeShowsFeaturedWorkAndCurrentCopyright() throws Exception {
        mvc.perform(get("/"))
                .andExpect(model().attributeExists("featuredProjects"))
                .andExpect(content().string(containsString("href=\"/projects/personal-portfolio\"")))
                .andExpect(content().string(containsString("<span>" + Year.now() + "</span>")));
    }

    @Test
    void catalogueLinksAllProjectsAndExposesFilterCategories() throws Exception {
        String html = mvc.perform(get("/projects")).andReturn().getResponse().getContentAsString();
        assertThat(html).contains("href=\"/projects/personal-portfolio\"", "href=\"/projects/etl-pipeline\"",
                "href=\"/projects/data-warehouse\"", "href=\"/projects/real-time-streaming\"",
                "data-category=\"SOFTWARE_ENGINEERING\"", "data-category=\"DATA_ENGINEERING\"");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/projects/missing", "/blog/missing", "/notes/missing",
            "/notes/building-my-portfolio", "/blog/understanding-big-o"})
    void unknownSlugsAndWrongArticleTypesReturn404(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @CsvSource({
            "/blog, SPRING, '', building-my-portfolio",
            "/notes, '', dsa, understanding-big-o",
            "/notes, complexity, Python, understanding-big-o",
            "/blog, portfolio, Java, building-my-portfolio"
    })
    void filtersAndPreservesTrimmedSearchState(String path, String query, String tag, String slug)
            throws Exception {
        String html = mvc.perform(get(path).param("q", " " + query + " ").param("tag", " " + tag + " "))
                .andExpect(status().isOk())
                .andExpect(model().attribute("query", query))
                .andExpect(model().attribute("selectedTag", tag))
                .andExpect(content().string(containsString("href=\"" + path + "/" + slug + "\"")))
                .andReturn().getResponse().getContentAsString();
        assertThat(normalizeWhitespace(html)).contains("rel=\"canonical\" href=\"" + SITE + path + "\"");
    }

    @ParameterizedTest
    @CsvSource({"/blog, unknownkeyword, Java", "/notes, complexity, Java", "/blog, Python, ''"})
    void emptySearchShowsRecoveryLink(String path, String query, String tag) throws Exception {
        mvc.perform(get(path).param("q", query).param("tag", tag))
                .andExpect(status().isOk())
                .andExpect(model().attribute("resultCount", 0))
                .andExpect(content().string(containsString("No matching articles")))
                .andExpect(content().string(containsString("Clear all filters")));
    }

    @Test
    void rendersNoteMarkdownAndArticleMetadata() throws Exception {
        String html = mvc.perform(get("/notes/understanding-big-o"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(normalizeWhitespace(html)).contains("<table>", "<th>Complexity</th>", "<td>Linear</td>",
                "<pre><code class=\"language-python\">def linear_search(",
                "property=\"og:type\" content=\"article\"",
                "datetime=\"2026-12-30\"", "1 min read")
                .containsPattern("src=\"/vendor/highlight/highlight\\.min(-[a-f0-9]+)?\\.js\"");
    }

    @Test
    void rendersBlogMarkdown() throws Exception {
        mvc.perform(get("/blog/building-my-portfolio"))
                .andExpect(content().string(containsString("<h2>Application Architecture</h2>")))
                .andExpect(content().string(containsString("<li>Dependency injection</li>")));
    }

    @Test
    void sitemapContainsAllPublicPages() throws Exception {
        var namespace = Map.of("sm", "http://www.sitemaps.org/schemas/sitemap/0.9");
        var result = mvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
        for (String path : new String[]{"", "/about", "/projects", "/blog", "/notes",
                "/projects/personal-portfolio", "/projects/etl-pipeline", "/projects/data-warehouse",
                "/projects/real-time-streaming", "/blog/building-my-portfolio", "/notes/understanding-big-o"}) {
            result.andExpect(xpath("/sm:urlset/sm:url/sm:loc[text()='%s']", namespace, SITE + path)
                    .nodeCount(1));
        }
    }

    @Test
    void robotsPointsToPublicSitemap() throws Exception {
        mvc.perform(get("/robots.txt"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("User-agent: *\nAllow: /\n\nSitemap: " + SITE + "/sitemap.xml\n"));
    }

    // MockMvc checks the status but does not run the container's error dispatch.
    @Test
    void servletRendersCustom404Page(@LocalServerPort int port) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/projects/missing"))
                .header("Accept", "text/html").build();
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertThat(response.statusCode()).isEqualTo(404);
            assertThat(normalizeWhitespace(response.body())).contains("<h1>Page not found.</h1>", "Back to Home",
                    "Browse Projects", "name=\"robots\" content=\"noindex, follow\"")
                    .doesNotContain("rel=\"canonical\"");
        }
    }
}
