package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Project;
import org.springframework.stereotype.Service;
import com.nathaniel.portfolio.model.ProjectCategory;

import java.util.List;

@Service
public class ProjectService {

    private final List<Project> projects = List.of(

            new Project(
                    "Personal Portfolio",
                    "A personal website documenting my technical projects and learning journey.",
                    List.of("Java", "Spring Boot", "Thymeleaf"),
                    "In development",
                    "",
                    true,
                    ProjectCategory.SOFTWARE_ENGINEERING
            ),

            new Project(
                    "ETL Pipeline",
                    "An automated pipeline for extracting, transforming and loading data.",
                    List.of("Python", "PostgreSQL", "Apache Airflow"),
                    "Planned",
                    "",
                    true,
                    ProjectCategory.DATA_ENGINEERING
            ),

            new Project(
                    "Data Warehouse",
                    "A data warehouse and analytics pipeline.",
                    List.of("SQL", "PostgreSQL", "dbt"),
                    "Planned",
                    "",
                    true,
                    ProjectCategory.DATA_ENGINEERING
            ),

            new Project(
                    "Real-Time Streaming Pipeline",
                    "A pipeline for processing continuous streams of events.",
                    List.of("Python", "Apache Kafka", "Docker"),
                    "Planned",
                    "",
                    true,
                    ProjectCategory.DATA_ENGINEERING
            )
    );

    public List<Project> getAllProjects() {
        return projects;
    }

    public List<Project> getFeaturedProjects() {
        return projects.stream()
                .filter(Project::isFeatured)
                .toList();
    }
}