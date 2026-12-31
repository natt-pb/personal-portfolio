package com.nathaniel.portfolio.controller;

import com.nathaniel.portfolio.model.Project;
import com.nathaniel.portfolio.service.ProjectService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String projects(Model model) {

        model.addAttribute(
                "projects",
                projectService.getAllProjects()
        );

        model.addAttribute(
                "seoDescription",
                "Explore my technical projects in software "
                        + "engineering, machine learning, data engineering "
                        + "and embedded systems."
        );

        return "projects";
    }

    @GetMapping("/{slug}")
    public String projectDetails(
            @PathVariable("slug") String slug,
            Model model) {

        Project project = projectService
                .getProjectBySlug(slug)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Project not found"
                        )
                );

        model.addAttribute("project", project);

        model.addAttribute(
                "seoDescription",
                project.getDescription()
        );

        return "project-details";
    }
}