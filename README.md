# Personal Portfolio

A personal technical portfolio and blog built with Java and Spring Boot to document my projects, technical interests and learning journey.

## Technology Stack

- Java 25
- Spring Boot
- Thymeleaf
- HTML
- Maven

## Current Features

- Homepage
- About page
- Page navigation
- Server-side rendering with Thymeleaf
- Spring MVC architecture

## Planned Features

- Responsive user interface
- Project showcase
- Technical blog
- Learning notes
- Database integration
- Application deployment

## Running Locally

Clone the repository, navigate to the project directory and run:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Visit `http://localhost:8080` in your browser.

## Project Status

Currently under active development as a personal learning and software engineering project.

## Current Features

- Responsive homepage and About page
- Dark and light themes with persistent user preferences
- Reusable Thymeleaf fragments for shared components
- Dynamic project cards rendered from Java objects
- Featured project filtering using Java Streams
- Conditional rendering of GitHub repository links
- Layered architecture with controller, service and model packages

## Architecture

The application follows the Spring MVC architectural pattern,
with a separate service layer for managing project data.

Project data is currently stored in memory using Java
collections. Database persistence may be introduced in
future development.

