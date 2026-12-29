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

        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }
}