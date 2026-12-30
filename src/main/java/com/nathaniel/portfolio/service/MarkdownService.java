package com.nathaniel.portfolio.service;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class MarkdownService {

    private final Parser parser;
    private final HtmlRenderer renderer;

    public MarkdownService() {

        List<Extension> extensions = List.of(
                TablesExtension.create()
        );

        this.parser = Parser.builder()
                .extensions(extensions)
                .build();

        this.renderer = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)
                .sanitizeUrls(true)
                .build();
    }

    public String renderMarkdown(String markdown) {

        Node document = parser.parse(markdown);

        return renderer.render(document);
    }

    public String readAndRender(String contentPath) {

        ClassPathResource resource =
                new ClassPathResource(contentPath);

        try (InputStream inputStream =
                     resource.getInputStream()) {

            String markdown = new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            return renderMarkdown(markdown);

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to read article: " + contentPath,
                    exception
            );
        }
    }
}