# Shopping API package inventory

Use this inventory to construct the Shopping layout in an empty module or compare a generated layout with the original. Put each top-level type in its own Java file. All paths in the table are relative to `src/main/java/org/example/shopping/`. For a different base package, replace that directory and the matching Java package declarations and imports together. Group resources by layer throughout the module.

| Relative package | Top-level types | Responsibility |
| --- | --- | --- |
| `.` | `ShoppingApplication` | Boot main class with `@SpringBootApplication` and `@ConfigurationPropertiesScan`. Its location sets the scan root. |
| `controller` | `UserController`, `ProductController`, `OrderController`, `ApiExceptionHandler` | HTTP routes, validation, method authorization and OpenAPI examples. Shared controller advice translates failures to problem details. |
| `constants` | `ApiPathConstants`, `SqlQueryNameConstants` | Shared route paths and logical SQL registry keys. |
| `dto.jsonkeyconstants` | `ShoppingJsonKeys` | Wire name constants used in `@JsonProperty` on request and response records. |
| `dto.request.post` | `CreateUserRequest`, `CreateProductRequest`, `CreateOrderRequest` | Create records with writable inputs. The database generates the resource ID. |
| `dto.request.put` | `UpdateUserRequest`, `UpdateProductRequest`, `UpdateOrderRequest` | Update records with a required positive body ID. The controller checks it against the path before delegating. |
| `dto.request` | `OrderItemRequest` | Shared nested input for create and update. |
| `dto.response` | `UserResponse`, `ProductResponse`, `OrderResponse`, `OrderSummaryResponse`, `BadRequestProblem` | HTTP output records and the validation problem type. `OrderResponse.Item` is nested in the order response. |
| `service.application` | `UserService`, `ProductService`, `OrderService` | DTO-facing interfaces injected into controllers. |
| `service.application.impl` | `UserServiceImpl`, `ProductServiceImpl`, `OrderServiceImpl` | Spring service beans, each constructed with its domain service interface and separate request and response mappers. |
| `mapper.dtodomain` | `UserRequestMapper`, `UserResponseMapper`, `ProductRequestMapper`, `ProductResponseMapper`, `OrderRequestMapper`, `OrderResponseMapper` | One-way MapStruct interfaces. Overload `toDomain` for create/update inputs. Use `toResponseDto` for results, including nested values and projections. |
| `domain` | `UserDomain`, `ProductDomain`, `OrderDomain`, `OrderSummaryDomain` | Mutable Lombok domain values independent of HTTP and persistence. `OrderDomain.Item` is a nested class. |
| `service.domain` | `UserDomainService`, `ProductDomainService`, `OrderDomainService` | Interfaces accept IDs and domain values. Updates take the target ID separately. |
| `service.domain.impl` | `UserDomainServiceImpl`, `ProductDomainServiceImpl`, `OrderDomainServiceImpl`, `CustomAuthorizationServiceImpl` | The resource services own the transaction, rules, relationships and mapping of results. The policy bean supplies method-level authorization and ownership checks. |
| `entity` | `UserEntity`, `ProductEntity`, `OrderEntity`, `OrderItemEntity`, `CreatableEntity`, `UpdatableEntity` | JPA types. `CreatableEntity` maps creation time and the internal deletion flag. Its subclass `UpdatableEntity` adds update time for users, products and orders. |
| `repository` | `UserRepository`, `ProductRepository`, `OrderRepository`, `OrderSummaryRepository` | The first three are Spring Data JPA interfaces. The summary repository is a concrete named-parameter JDBC reader. |
| `mapper.domainentity` | `UserMapper`, `ProductMapper`, `OrderMapper` | Map entities to domain values inside the transaction. Order mapping projects relationship IDs and maps the lines. |
| `exception` | `ResourceNotFoundException` | Missing-resource exception with client-facing message, resource and ID. |
| `extractor` | `OrderSummaryRowMapper` | Maps a SQL result row directly to an `OrderSummaryDomain` projection. |
| `config` | `AppConfig`, `OpenApiConfig`, `SecurityConfig`, `NoSecurityConfig` | Shared Jackson module, springdoc configuration, and secure and non-secure profile filter chains. |
| `config.properties` | `SqlQueryConfigProperties` | Binds the map of named classpath resources under `app.sql.queries`. |
| `config.sql` | `SqlQueryRegistry` | Loads SQL at startup, resolves property placeholders, and retrieves statements by key. |

## Reconstruct a write

1. Define the DTOs as records and the domain model as a mutable Lombok class. Use Spring MapStruct interfaces with `unmappedTargetPolicy = ReportingPolicy.ERROR`. In the request mapper, explicitly ignore generated IDs and timestamps and preserve null when the domain service needs it for update semantics.
2. Follow `PUT /api/products/{id}`. `ProductController.update` validates the body and checks the ID. It calls `ProductService.update(long id, UpdateProductRequest request)`. `ProductServiceImpl` calls `ProductRequestMapper.toDomain(request)`, passes the ID and domain input to `ProductDomainService.update`, and calls `ProductResponseMapper.toResponseDto` on the returned domain value.
3. `ProductDomainServiceImpl` defaults to `@Transactional(readOnly = true)` and annotates write methods with `@Transactional`. For update it locks the entity via `ProductRepository.findProductById(id)`, applies the name and price to the managed entity, flushes, and calls `ProductMapper.toDomain(entity)` before returning. On create it builds the entity from creation inputs, saves it and maps the saved state. The controller owns the HTTP status and headers.
4. Use the Order resource to model an aggregate. `OrderItemRequest` maps to `OrderDomain.Item`. `OrderDomainServiceImpl` resolves users and products and captures prices when constructing line entities. Replacement updates the managed parent and its lines in one write transaction. The parent services, repository and mappers cover the lines.

## Reconstruct the custom read

`OrderService.summaries(long userId)` returns a list of `OrderSummaryResponse`. Its implementation calls `OrderDomainService.summaries(userId)`. The domain implementation checks the user and calls `OrderSummaryRepository.findByUserId(userId)`. That repository obtains the registered SQL and binds `userId` using `NamedParameterJdbcTemplate`. The row mapper reads the aliases for the order ID, user ID, item count and total. The domain service returns the resulting projections and the application service calls `OrderResponseMapper.toSummaryList`.

## Resource placement

Under `src/main/resources/` place `application.properties`, `application-secure.properties`, `application-local-template.properties`, `schema.sql`, `populate.sql` and `sql/get_order_summaries.sql`. Register the query as `app.sql.queries.getOrderSummaries=sql/get_order_summaries.sql`. The schema supplies IDs, defaults, constraints and timestamp triggers. Spring runs it at startup, Hibernate validates the mappings, and Open Session in View is disabled. The local PostgreSQL image runs the schema followed by the seed for a fresh volume.

Keep the Gradle wrapper, build and settings files, Compose file and PostgreSQL Dockerfile at project level, the version catalog in `gradle/`, and executable API test collections in `postman/collections/`. For a layout check, compare package declarations and their top-level files against the table, then trace both the product update and summary read across the generated interfaces and implementations.
