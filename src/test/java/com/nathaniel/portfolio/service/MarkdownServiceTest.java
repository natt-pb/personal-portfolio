package com.nathaniel.portfolio.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MarkdownServiceTest {

    private final MarkdownService markdownService =
            new MarkdownService();

    @Test
    void shouldRenderHeading() {

        String markdown = "## Hello World";

        String html =
                markdownService.renderMarkdown(markdown);

        assertTrue(
                html.contains("<h2>Hello World</h2>")
        );
    }

    @Test
    void shouldRenderBoldText() {

        String markdown = "**Important**";

        String html =
                markdownService.renderMarkdown(markdown);

        assertTrue(
                html.contains("<strong>Important</strong>")
        );
    }

    @Test
    void shouldRenderMarkdownTable() {

        String markdown = """
            | Algorithm | Complexity |
            | --- | --- |
            | Linear Search | O(n) |
            """;

        String html =
                markdownService.renderMarkdown(markdown);

        assertTrue(html.contains("<table>"));
        assertTrue(html.contains("Linear Search"));
        assertTrue(html.contains("O(n)"));
    }

    @Test
    void shouldRenderCodeBlock() {

        String markdown = """
            ```java
            System.out.println("Hello");
            ```
            """;

        String html =
                markdownService.renderMarkdown(markdown);

        assertTrue(html.contains("<pre>"));
        assertTrue(html.contains("language-java"));
        assertTrue(html.contains("System.out.println"));
    }

    @Test
    void shouldEscapeRawHtml() {

        String markdown =
                "<script>alert('test')</script>";

        String html =
                markdownService.renderMarkdown(markdown);

        assertFalse(html.contains("<script>"));

        assertTrue(
                html.contains("&lt;script&gt;")
        );
    }

    @Test
    void shouldReadMarkdownFile() {

        String html = markdownService.readAndRender(
                "content/notes/understanding-big-o.md"
        );

        assertTrue(
                html.contains(
                        "<h2>What Is Big O Notation?</h2>"
                )
        );
    }

    @Test
    void shouldThrowExceptionForMissingFile() {

        assertThrows(
                IllegalStateException.class,
                () -> markdownService.readAndRender(
                        "content/nonexistent.md"
                )
        );
    }
}