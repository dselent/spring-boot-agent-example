# Package design for a new Spring Boot service

Use this layout when starting with an empty module. The example uses the base package `com.example.library`, the application name `Library`, and the resource `Book`. Substitute the target names in paths, package declarations, imports and type names. All resources share the same layer packages. For example, adding Author places `AuthorController` next to `BookController` and `AuthorRepository` next to `BookRepository`.

## Module and package tree

Use a single Gradle module with `settings.gradle`, `build.gradle`, `gradle/libs.versions.toml` and the Gradle wrapper at the project root. For the reference design, target Java 17 and use Spring MVC, Jakarta Validation, springdoc, Spring Data JPA, PostgreSQL, Lombok and MapStruct. Declare Lombok as `compileOnly` and as an annotation processor, MapStruct as an implementation dependency, and `mapstruct-processor` on the annotation processor path. Put the PostgreSQL driver on the runtime classpath.

```text
src/main/java/com/example/library/
  LibraryApplication.java
  config/
    AppConfig.java
    OpenApiConfig.java
    SecurityConfig.java                     (secure profile)
    NoSecurityConfig.java                   (outside the secure profile)
    properties/SqlQueryConfigProperties.java (named SQL)
    sql/SqlQueryRegistry.java                (named SQL)
  constants/
    ApiPathConstants.java
    SqlQueryNameConstants.java               (named SQL)
  controller/
    BookController.java
    ApiExceptionHandler.java
  domain/
    BookDomain.java
    BookSummaryDomain.java                   (summary read)
  dto/
    jsonkeyconstants/LibraryJsonKeys.java
    request/
      post/CreateBookRequest.java
      put/UpdateBookRequest.java
    response/
      BookResponse.java
      BookSummaryResponse.java               (summary read)
      BadRequestProblem.java
  entity/
    BookEntity.java
    CreatableEntity.java
    UpdatableEntity.java
  exception/ResourceNotFoundException.java
  extractor/BookSummaryRowMapper.java        (named SQL)
  mapper/
    dtodomain/BookRequestMapper.java
    dtodomain/BookResponseMapper.java
    domainentity/BookMapper.java
  repository/
    BookRepository.java
    BookSummaryRepository.java               (named SQL)
  service/
    application/BookService.java
    application/impl/BookServiceImpl.java
    domain/BookDomainService.java
    domain/impl/BookDomainServiceImpl.java
    domain/impl/CustomAuthorizationServiceImpl.java  (operation authorization)

src/main/resources/
  application.properties
  application-local-template.properties
  application-secure.properties              (secure profile)
  schema.sql
  populate.sql                               (local seed fixtures)
  sql/get_book_summaries.sql                 (named SQL)
postman/collections/
```

Place `@SpringBootApplication` and `@ConfigurationPropertiesScan` on `LibraryApplication` in the base package. Its main method calls `SpringApplication.run(LibraryApplication.class, args)`. This location makes the packages below it discoverable by component, configuration-properties, repository and entity scanning.

Create packages as their features are implemented. `AppConfig` registers application-wide beans such as Jackson modules. `OpenApiConfig` holds shared documentation configuration. Select security dependencies together with the target access policy. For the Shopping two-profile design, include the OAuth2 resource-server starter and the respective filter chains in `config`. `NoSecurityConfig` applies outside the secure profile. Controller `@PreAuthorize` expressions call boolean methods on the policy bean in `service.domain.impl`.

## One resource from HTTP to storage

| Owner | Types to create and decisions they own |
| --- | --- |
| HTTP | `BookController` is a `@RestController` with a base route from `ApiPathConstants`. Inject the `BookService` interface. Validate body and path parameters, document the wire contract and set HTTP status and headers here. |
| Wire types | Use records for `CreateBookRequest`, `UpdateBookRequest` and `BookResponse`. Put Jakarta constraints on input components and OpenAPI schema annotations on the wire types. Apply `@JsonProperty` with constants from `LibraryJsonKeys`. The reference POST omits the generated ID. Its PUT carries a required positive boxed `Long id` that the controller compares to the path ID. |
| Application services | `BookService` exposes DTOs, for example `BookResponse create(CreateBookRequest request)` and `BookResponse update(long id, UpdateBookRequest request)`. Its `@Service` implementation injects `BookRequestMapper`, `BookResponseMapper` and the `BookDomainService` interface as final fields using Lombok `@RequiredArgsConstructor`. |
| Domain model | `BookDomain` carries values such as `Long id`, `String title` and `Instant createdAt` and `updatedAt`. Use a mutable class with `@Data`, `@Builder`, `@NoArgsConstructor` and `@AllArgsConstructor`. Domain service signatures use IDs and domain types. |
| Domain services | `BookDomainService` declares `BookDomain create(BookDomain input)` and `BookDomain update(long id, BookDomain input)`. Put `@Service` and `@Transactional(readOnly = true)` on `BookDomainServiceImpl`, with `@Transactional` on writes. Its dependencies include `BookRepository` and `BookMapper`. It resolves relationships, applies rules and maps persisted state while the persistence context is open. |
| Persistence | `BookRepository` extends `JpaRepository<BookEntity, Long>` and declares any required locking lookups. `BookEntity` holds the JPA mappings, a protected no-arg constructor, a builder limited to creation inputs, and setters for writable fields. Keep a table-name constant on the entity and column constants in a nested `BookColumns` class. Schema constraints and generated values belong in `schema.sql`. |
| Shared failures | For a missing lookup, throw `ResourceNotFoundException(message, resource, id)`. Store the resource and ID and provide an overload accepting the cause. Put a shared `@RestControllerAdvice` extending `ResponseEntityExceptionHandler` in `controller.ApiExceptionHandler`. It translates lookup and integrity failures to 404 and 409. For validation, `dto.response.BadRequestProblem` extends `ProblemDetail` and adds a list of nested `ValidationError(field, message)` records. |

Use three one-way MapStruct interfaces per independently writable resource. Declare each with `@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)`.

| Mapper | Methods | Caller |
| --- | --- | --- |
| `mapper.dtodomain.BookRequestMapper` | `BookDomain toDomain(CreateBookRequest request)` and `BookDomain toDomain(UpdateBookRequest request)` | Application service before a write |
| `mapper.dtodomain.BookResponseMapper` | `BookResponse toResponseDto(BookDomain book)` and list mapping for list operations | Application service after the domain call |
| `mapper.domainentity.BookMapper` | `BookDomain toDomain(BookEntity entity)` and entity list mapping | Domain service inside its transaction |

Explicitly ignore `id`, `createdAt` and `updatedAt` on each request mapping for this example, e.g. `@Mapping(target = "id", ignore = true)`. The validated path selects the record. Preserve a nullable update value when it means to retain the stored value. Keep generated fields out of entity builders.

## A worked PUT

These methods belong in three different files. Each uses the interface or mapper declared above.

```java
// controller/BookController.java
@PutMapping("/{id}")
public BookResponse update(@PathVariable @Positive long id,
                           @Valid @RequestBody UpdateBookRequest request) {
    if (request.id() != id) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Body ID must match the path ID.");
    }
    return bookService.update(id, request);
}
```

```java
// service/application/impl/BookServiceImpl.java
@Override
public BookResponse update(long id, UpdateBookRequest request) {
    BookDomain input = requestMapper.toDomain(request);
    BookDomain updated = domainService.update(id, input);
    return responseMapper.toResponseDto(updated);
}
```

```java
// service/domain/impl/BookDomainServiceImpl.java
@Override
@Transactional
public BookDomain update(long id, BookDomain input) {
    BookEntity book = findForWrite(id);
    book.setTitle(input.getTitle());
    repository.flush();
    return mapper.toDomain(book);
}
```

In the reference write pattern, `findForWrite` calls a repository lookup annotated with `@Lock(PESSIMISTIC_WRITE)` and raises the resource exception if the ID is missing. Flush before mapping when the response needs a database-generated update timestamp. For generated audit data use the `CreatableEntity` mapped superclass for creation time and the internal deletion flag, and its subclass `UpdatableEntity` for update time when those features are part of the target model.

For create, the domain service builds an entity from writable values, saves it, and maps the saved entity back to the domain. The controller returns 201 with a Location header. For get and list, load and map inside the read transaction. For delete, enforce applicable reference checks in the write transaction and return an empty 204 from the controller. Add only operations in the requested API.

## Children and summary reads

- **An owned child.** For a Loan with lines managed through the Loan API, add a shared `dto.request.LoanItemRequest`, a nested `LoanDomain.Item`, an `entity.LoanItemEntity`, and a nested `LoanResponse.Item`. Put nested mapping methods in the Loan mappers. Use the parent's services and repository for the aggregate. Resolve reference IDs and change the parent and lines in one domain transaction. A child with independent HTTP operations gets its own resource types.
- **A SQL projection.** For a summary lookup, register `app.sql.queries.getBookSummaries=sql/get_book_summaries.sql` in `application.properties`. Bind the map with `config.properties.SqlQueryConfigProperties` (`@ConfigurationProperties("app.sql")`), load the classpath resource in `config.sql.SqlQueryRegistry`, and put the `getBookSummaries` key in `SqlQueryNameConstants`. Implement `BookSummaryRepository` as a concrete `@Repository` using `NamedParameterJdbcTemplate` with bound parameters. Its `extractor.BookSummaryRowMapper` implements `RowMapper<BookSummaryDomain>` and reads the SQL column aliases into the projection. Return these domain values via the domain service. Add the projection-to-response method to `BookResponseMapper` and return `BookSummaryResponse` through the existing application service and controller.

## Check the generated structure

Run the Gradle build with annotation processing enabled. Trace one write by its actual imports and signatures. The controller calls the DTO-facing interface, the application implementation converts DTOs in both directions using separate mappers, and only the domain implementation and its persistence collaborators handle JPA entities. Check that related records needed for a response are mapped with the transaction open.

For the reference PostgreSQL bootstrap, set `spring.sql.init.mode=always` so Spring runs `schema.sql` on startup. Set `spring.jpa.hibernate.ddl-auto=validate` and `spring.jpa.open-in-view=false`. Exercise the operation through HTTP and check the stored result with a subsequent read. For a SQL projection, also check the registered key, resource path, bound parameters, selected aliases and mapped response against fixture data.
