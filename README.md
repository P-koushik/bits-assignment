# Books and Authors Spring Boot App

## Run

```bash
mvn spring-boot:run
```

Open the app at `http://localhost:8080`.

## Features

- JPA entities for books and authors with a one-to-many relationship
- H2 in-memory database seeded with 10 authors and 10 books
- JSP pages for creating, listing, and updating books and authors
- Repository inner join query for the books list
- Unit tests for repository and service behavior
- WAR packaging for JSP compatibility

## Structure

- `pom.xml`: Maven build and dependency management
- `src/main/java/com/example/app/Application.java`: application entry point
- `src/main/java/com/example/app/author`: author entity, repository, service, and controller
- `src/main/java/com/example/app/book`: book entity, repository, service, projection, and controller
- `src/main/java/com/example/app/bootstrap/DataSeeder.java`: sample data loader
- `src/main/webapp/WEB-INF/jsp`: JSP views
- `src/main/resources/application.yml`: app configuration and actuator setup
