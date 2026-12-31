package com.nathaniel.portfolio.controller;

import com.nathaniel.portfolio.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ProjectService projectService;

    public HomeController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute(
                "featuredProjects",
                projectService.getFeaturedProjects()
        );
        model.addAttribute(
                "seoDescription",
                "Nathaniel Baah is a Computer Science student "
                        + "at the University of Cape Coast. Explore "
                        + "his software engineering, machine learning, "
                        + "data engineering and embedded systems projects."
        );

        return "index";
    }

    @GetMapping("/about")
    public String about(Model model) {

        model.addAttribute(
                "seoDescription",
                "Learn more about Nathaniel Baah, a Computer "
                        + "Science student at the University of Cape Coast, "
                        + "his technical interests and development journey."
        );return "about";
    }
}