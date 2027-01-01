package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Project;
import com.nathaniel.portfolio.model.ProjectCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectServiceTest {
    private final Project first = project("zeta", true);
    private final Project hiddenFromHome = project("zeta-tools", false);
    private final Project last = project("alpha", true);
    private final ProjectService service =
            new ProjectService(List.of(first, hiddenFromHome, last));

    private static Project project(String slug, boolean featured) {
        return new Project(slug, "Sample", "Summary", "Overview", List.of("Java"),
                "Planned", "", featured, ProjectCategory.SOFTWARE_ENGINEERING);
    }

    @Test
    void listsAllProjectsInCatalogueOrder() {
        assertThat(service.getAllProjects()).containsExactly(first, hiddenFromHome, last);
    }

    @Test
    void selectsOnlyFeaturedProjectsWithoutReorderingTheCatalogue() {
        assertThat(service.getFeaturedProjects()).containsExactly(first, last);
        assertThat(service.getAllProjects()).containsExactly(first, hiddenFromHome, last);
    }

    @Test
    void findsNonFeaturedProjectsByExactSlug() {
        assertThat(service.getProjectBySlug("zeta-tools")).contains(hiddenFromHome);
        assertThat(service.getProjectBySlug("zeta")).contains(first);
    }

    @Test
    void rejectsMissingPartialAndWrongCaseSlugs() {
        for (String slug : List.of("missing", "zet", "ZETA", "")) {
            assertThat(service.getProjectBySlug(slug)).as("slug '%s'", slug).isEmpty();
        }
    }

    @Test
    void handlesAnEmptyCatalogue() {
        ProjectService empty = new ProjectService(List.of());
        assertThat(empty.getAllProjects()).isEmpty();
        assertThat(empty.getFeaturedProjects()).isEmpty();
        assertThat(empty.getProjectBySlug("zeta")).isEmpty();
    }

    @Test
    void doesNotFallBackToAllProjectsWhenNoneAreFeatured() {
        assertThat(new ProjectService(List.of(hiddenFromHome)).getFeaturedProjects()).isEmpty();
    }
}
