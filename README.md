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
- Database-backed content management
- Application deployment

## Running Locally

Use JDK 25 and a running local PostgreSQL server. The Maven Wrapper supplies Maven.
The databases and roles below must already exist. Each role needs access to its own
database and permission to create Flyway's history table in its schema. Keep the test
role separate from development and production.

| Profile | Database on localhost port 5432 | Role | Password environment variable |
|---|---|---|---|
| `dev` | `portfolio_dev` | `portfolio_app` | `PORTFOLIO_DB_PASSWORD` |
| `test` | `portfolio_test` | `portfolio_test_user` | `PORTFOLIO_TEST_DB_PASSWORD` |

Configure the relevant environment variable privately in the shell or IDE run
configuration that launches Maven. Restart the terminal or IDE after changing
inherited environment variables. Keep credentials out of source files, command
arguments and shared run configurations. A local .env file is not loaded automatically.

Select the development profile explicitly. No database profile is active by default.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Visit `http://localhost:8080` in your browser.

## Verifying the persistence foundation

Run these PowerShell commands from the repository root. Compilation needs no database.
The second command checks connectivity and Flyway. The third runs the full suite.

```powershell
.\mvnw.cmd test-compile
.\mvnw.cmd "-Dtest=PostgreSqlConnectivityTest" test
.\mvnw.cmd test
```

On macOS or Linux use `./mvnw` in place of `.\mvnw.cmd`. Only the test password
is needed for the tests. All Spring Boot integration tests use `@TestDatabase`,
which activates `test` and checks the connection settings before context refresh.
Remove any conflicting Spring profiles, datasource or Flyway overrides from the
test launcher. Missing credentials stop startup. There is no fallback database.

## Persistence configuration

- Spring Boot manages the versions of Data JPA, the PostgreSQL runtime driver,
  Flyway with PostgreSQL support, and Bean Validation for future input constraints.
- `spring.jpa.hibernate.ddl-auto=validate` checks mapped tables without creating or
  updating them. There are no mapped portfolio entities yet.
- `spring.jpa.open-in-view=false` prevents templates from relying on an open
  persistence context for lazy database reads.
- `spring.flyway.enabled=true` and `spring.flyway.locations=classpath:db/migration`
  designate Flyway as the schema migration mechanism. No migrations are included
  yet. An empty migration location can produce a warning. On first connection
  Flyway may create its own schema history table.
- `spring.flyway.clean-disabled=true` blocks Flyway clean. Keeping
  `baseline-on-migrate=false` prevents automatically adopting an unmanaged
  nonempty schema. Investigate unexpected schema contents before proceeding.
- `spring.sql.init.mode=never` disables competing schema.sql and data.sql scripts.
- The development profile shows formatted Hibernate SQL. Tests disable SQL display.
  The test profile lives under `src/test/resources` and is excluded from the application JAR.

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
collections. Articles still use bundled Markdown. The database connection
is ready for future persistence work, with no content import at this stage.

