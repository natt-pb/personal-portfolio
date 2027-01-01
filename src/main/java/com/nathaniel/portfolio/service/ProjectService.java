package com.nathaniel.portfolio.service;

import com.nathaniel.portfolio.model.Project;
import com.nathaniel.portfolio.model.ProjectCategory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    private static final List<Project> DEFAULT_PROJECTS = List.of(

            new Project(
                    "personal-portfolio",
                    "Personal Portfolio",
                    "A personal website documenting my technical projects and learning journey.",
                    """
                    A server-rendered personal portfolio built using
                    Java, Spring Boot and Thymeleaf.
        
                    The application follows a layered architecture
                    with reusable components, responsive layouts,
                    dynamic project rendering and category filtering.
                    """,
                    List.of("Java", "Spring Boot", "Thymeleaf"),
                    "In development",
                    "",
                    true,
                    ProjectCategory.SOFTWARE_ENGINEERING
            ),

            new Project(
                    "etl-pipeline",
                    "ETL Pipeline",
                    "An automated pipeline for extracting, transforming and loading data.",
                    """
                    A planned data engineering project focused on
                    extracting data from external sources, cleaning
                    and validating it, and loading it into PostgreSQL.
        
                    Apache Airflow will be used for orchestration
                    and scheduling.
                    """,
                    List.of("Python", "PostgreSQL", "Apache Airflow"),
                    "Planned",
                    "",
                    true,
                    ProjectCategory.DATA_ENGINEERING
            ),

            new Project(
                    "data-warehouse",
                    "Data Warehouse",
                    "A data warehouse and analytics pipeline.",
                    """
                    A planned project exploring dimensional modelling,
                    SQL transformations, data quality testing and
                    analytical reporting using PostgreSQL and dbt.
                    """,
                    List.of("SQL", "PostgreSQL", "dbt"),
                    "Planned",
                    "",
                    true,
                    ProjectCategory.DATA_ENGINEERING
            ),

            new Project(
                    "real-time-streaming",
                    "Real-Time Streaming Pipeline",
                    "A pipeline for processing continuous streams of events.",
                    """
                    A planned streaming data engineering project
                    exploring event producers, consumers and
                    real-time data processing using Apache Kafka.
                    """,
                    List.of("Python", "Apache Kafka", "Docker"),
                    "Planned",
                    "",
                    true,
                    ProjectCategory.DATA_ENGINEERING
            )
    );

    private final List<Project> projects;

    public ProjectService() {
        this(DEFAULT_PROJECTS);
    }

    ProjectService(List<Project> projects) {
        this.projects = List.copyOf(projects);
    }

    public List<Project> getAllProjects() {
        return projects;
    }

    public List<Project> getFeaturedProjects() {
        return projects.stream()
                .filter(Project::isFeatured)
                .toList();
    }

    public Optional<Project> getProjectBySlug(String slug) {
        return projects.stream()
                .filter(project -> project.getSlug().equals(slug))
                .findFirst();
    }
}
