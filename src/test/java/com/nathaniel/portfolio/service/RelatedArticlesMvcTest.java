package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.TestDatabase;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestDatabase
class RelatedArticlesMvcTest {
    @TestBean
    private ArticleService articleService;

    static ArticleService articleService() {
        return ArticleFixtures.catalog();
    }

    @Test
    void hidesTheSectionWhenNoTagsMatch(@Autowired MockMvc mvc) throws Exception {
        String html = mvc.perform(get("/notes/unrelated"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(html).doesNotContain("id=\"related-heading\"");
    }

    @Test
    void showsOnlyTheThreeHighestRankedNoteLinks(@Autowired MockMvc mvc) throws Exception {
        String html = mvc.perform(get("/notes/understanding-big-o"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(html).containsSubsequence("Related Articles", "href=\"/notes/strong\"",
                        "href=\"/notes/recent\"", "href=\"/notes/middle\"")
                .doesNotContain("/notes/older", "/notes/unrelated", "/blog/blog");
    }
}
