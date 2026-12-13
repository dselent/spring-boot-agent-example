# Architecture and stack

Use a single Java module and place the Spring Boot entry point directly in the base package. The reference layout uses Java 17, Gradle, Spring MVC, Lombok, MapStruct, JPA, PostgreSQL and springdoc. The [portable package design](../skills/extend-rest-api/assets/package-design.md) gives the directory tree, a concrete resource, and the extra packages for aggregates and named SQL.

Controllers use application service interfaces. Application implementations convert requests to domain inputs and domain results to responses. Domain implementations own rules, transactions and persistence access. Map entities and lazy associations before returning domain values. A custom JDBC read can return a domain projection directly from a row mapper.

When adopting this starter, record the chosen base package, application class, main resources and any contract-driven departures here. Link representative files from the [implementation reference](../references/implementation.md) once they exist.
