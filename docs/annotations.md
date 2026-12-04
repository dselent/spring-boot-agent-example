# Java annotations in the Shopping API

This reference covers the annotation types used explicitly in the project's handwritten Java source. It includes annotations nested inside other annotations, such as OpenAPI annotations inside `@Operation`. Javadoc tags and annotations introduced by code generation are outside this scope.

- [Spring Boot and bean configuration](#spring-boot-and-bean-configuration)
- [Spring MVC](#spring-mvc)
- [Spring Security and transactions](#spring-security-and-transactions)
- [Jakarta Bean Validation](#jakarta-bean-validation)
- [Jackson](#jackson)
- [OpenAPI](#openapi)
- [Jakarta Persistence](#jakarta-persistence)
- [Hibernate and Spring Data JPA](#hibernate-and-spring-data-jpa)
- [MapStruct](#mapstruct)
- [Lombok](#lombok)
- [Java and JSpecify](#java-and-jspecify)

## Spring Boot and bean configuration

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@SpringBootApplication` | Combines Boot configuration, auto-configuration, and component scanning. By default, component scanning starts in the annotated class's package. | Mark the entry point for a Spring Boot application and discover its components. | [ShoppingApplication](../src/main/java/org/example/shopping/ShoppingApplication.java) is in `org.example.shopping`, so the controllers, services, and configuration beneath that package are discoverable. |
| `@ConfigurationPropertiesScan` | Discovers and registers configuration-properties types. With no packages specified, scanning starts in the annotated class's package. | Discover multiple typed settings classes without listing each one. | [ShoppingApplication](../src/main/java/org/example/shopping/ShoppingApplication.java) discovers `SqlQueryConfigProperties` under `config.properties`. |
| `@ConfigurationProperties` | Binds external properties under a prefix to a typed object. | Group related settings into records or classes that can be injected. | [SqlQueryConfigProperties](../src/main/java/org/example/shopping/config/properties/SqlQueryConfigProperties.java) uses `@ConfigurationProperties("app.sql")` to bind `app.sql.queries.*` to its `queries` map. |
| `@EnableConfigurationProperties` | Enables Boot's configuration-properties support and can explicitly register types listed in its value. | Register specific settings types from a configuration class or auto-configuration. | [AppConfig](../src/main/java/org/example/shopping/config/AppConfig.java) declares it with an empty list. `SqlQueryConfigProperties` is registered through scanning. |
| `@Configuration` | Marks a class as a source of Spring bean definitions. | Group related bean factories, such as API documentation or security setup. | [AppConfig](../src/main/java/org/example/shopping/config/AppConfig.java) uses `@Configuration(proxyBeanMethods = false)` for its Jackson module configuration. |
| `@Bean` | Registers the object returned by a factory method as a Spring bean. | Configure third-party types or objects that need custom construction. | [AppConfig](../src/main/java/org/example/shopping/config/AppConfig.java) annotates `jsonNullableModule()` to register a `JsonNullableJackson3Module`. |
| `@Profile` | Makes a bean or configuration eligible for registration when the specified profile expression matches. | Activate environment-specific or optional beans. | [SecurityConfig](../src/main/java/org/example/shopping/config/SecurityConfig.java) uses `@Profile("secure")`. [NoSecurityConfig](../src/main/java/org/example/shopping/config/NoSecurityConfig.java) uses `@Profile("!secure")`. |
| `@Value` | Injects a literal, a resolved property placeholder, or the result of a Spring expression. | Supply a single configuration setting to a field or parameter. | [SecurityConfig](../src/main/java/org/example/shopping/config/SecurityConfig.java) injects `${spring.security.oauth2.resourceserver.jwt.issuer-uri}` into `jwtDecoder(...)`. |
| `@Component` | Makes a class eligible for discovery and registration as a Spring bean. | Register helpers such as registries and row mappers. | [SqlQueryRegistry](../src/main/java/org/example/shopping/config/sql/SqlQueryRegistry.java) is a component that loads and resolves the configured classpath SQL. |
| `@Service` | Specializes `@Component` to identify a service-layer bean. | Register application services or classes that implement business operations. | [OrderServiceImpl](../src/main/java/org/example/shopping/service/application/impl/OrderServiceImpl.java) maps HTTP DTOs and delegates to the order domain service. |
| `@Repository` | Specializes `@Component` to identify a persistence bean and makes it eligible for Spring persistence exception translation. | Register custom implementations that access a database. | [OrderSummaryRepository](../src/main/java/org/example/shopping/repository/OrderSummaryRepository.java) executes the named order summary SQL using JDBC. |

## Spring MVC

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@RestController` | Combines `@Controller` and `@ResponseBody`, so handler return values are written to the HTTP response. | Serve JSON APIs from controller classes. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) serves product DTOs as JSON. |
| `@RequestMapping` | Maps requests to controllers or methods by path, HTTP method, or other request conditions. Class-level mappings combine with method mappings. | Give related endpoints a shared base path or configure request matching explicitly. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) maps the class to `ApiPathConstants.PRODUCTS_BASE_PATH` (`/api/products`). |
| `@GetMapping` | Maps a handler to HTTP GET. | Read a single resource, a collection, or a summary. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) uses `@GetMapping("/{id}")` on `get(...)` to fetch one product. |
| `@PostMapping` | Maps a handler to HTTP POST. | Create a resource or submit a command. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) uses `@PostMapping` on `create(...)` for `POST /api/products`. |
| `@PutMapping` | Maps a handler to HTTP PUT. | Replace a resource or update it at a known URL. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) uses `@PutMapping("/{id}")` on `update(...)`. |
| `@DeleteMapping` | Maps a handler to HTTP DELETE. | Remove a resource at a known URL. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) uses `@DeleteMapping("/{id}")` on `delete(...)`, which returns HTTP 204 on success. |
| `@PathVariable` | Binds a variable from the matched URI template to a method parameter, applying type conversion as needed. | Read resource identifiers embedded in URLs. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) binds the `{id}` in `/api/products/{id}` to the `long id` in `get(...)`. |
| `@RequestParam` | Binds a request parameter, such as a query or form value, to a method argument. | Read filters, paging controls, and sorting options. | [OrderController](../src/main/java/org/example/shopping/controller/OrderController.java) uses `@RequestParam("userId")` to read the required query parameter for `GET /api/orders/summaries`. |
| `@RequestBody` (Spring MVC) | Reads the HTTP request body into a method argument through an HTTP message converter. | Deserialize JSON into create or update DTOs. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) declares `create(@Valid @RequestBody CreateProductRequest request)`. |
| `@RestControllerAdvice` | Combines `@ControllerAdvice` and `@ResponseBody` so shared MVC advice can return response bodies. | Centralize API error responses across controllers. | [ApiExceptionHandler](../src/main/java/org/example/shopping/controller/ApiExceptionHandler.java) returns problem details for missing resources, integrity conflicts, and validation failures. |
| `@ExceptionHandler` | Registers a method to handle matching exceptions raised during MVC request handling. | Translate domain or persistence exceptions into HTTP errors. | [ApiExceptionHandler](../src/main/java/org/example/shopping/controller/ApiExceptionHandler.java) uses `@ExceptionHandler(ResourceNotFoundException.class)` on `notFound(...)` to return HTTP 404. |

## Spring Security and transactions

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@EnableMethodSecurity` | Enables Spring Security's method-level authorization infrastructure, including preauthorization by default. | Activate authorization rules on controller or service methods. | [SecurityConfig](../src/main/java/org/example/shopping/config/SecurityConfig.java) enables method security when the `secure` profile is active. |
| `@PreAuthorize` | Evaluates a Spring Expression Language authorization rule before a secured method runs. | Check roles, authentication, or ownership based on method arguments. | [OrderController](../src/main/java/org/example/shopping/controller/OrderController.java) calls `canAccessOrder(authentication, #id)` on the authorization service before fetching an order. |
| `@Transactional` | Defines transaction behavior for eligible Spring-managed methods, including propagation, rollback rules, and read-only hints. | Group writes into one commit or keep entity reads and mapping in one persistence context. | [OrderDomainServiceImpl](../src/main/java/org/example/shopping/service/domain/impl/OrderDomainServiceImpl.java) defaults to `@Transactional(readOnly = true)` at class level and overrides that default with `@Transactional` on `update(...)` so the order and its replacement lines are written atomically. |

## Jakarta Bean Validation

Constraints are evaluated when Bean Validation runs. In Spring MVC, `@Valid` cascades into request objects and direct constraints can validate controller parameters. [Spring MVC validation reference](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html).

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@Valid` | Cascades validation into a referenced object or container element. | Validate nested DTOs and elements in collections. | [CreateOrderRequest](../src/main/java/org/example/shopping/dto/request/post/CreateOrderRequest.java) uses `List<@NotNull @Valid OrderItemRequest>` to check each line's product ID and quantity. |
| `@NotNull` | Requires a value to be non-null. | Require an ID, amount, or nested object. | [OrderItemRequest](../src/main/java/org/example/shopping/dto/request/OrderItemRequest.java) requires a non-null `productId` and uses `@Positive` to check its value. |
| `@NotBlank` | Requires a character sequence with at least one non-whitespace character. It rejects null. | Require meaningful text in names or other text inputs. | [CreateProductRequest](../src/main/java/org/example/shopping/dto/request/post/CreateProductRequest.java) rejects missing, empty, or whitespace-only product names. |
| `@NotEmpty` | Requires a supported value to be non-null and have at least one element or character. | Require a populated list, map, array, or string. | [CreateOrderRequest](../src/main/java/org/example/shopping/dto/request/post/CreateOrderRequest.java) requires at least one order line in `items`. |
| `@Size` | Checks that the length or size of a non-null string, collection, map, or array is within inclusive bounds. | Limit text length or the number of entries in an input. | [CreateProductRequest](../src/main/java/org/example/shopping/dto/request/post/CreateProductRequest.java) caps `name` at 100 with `@Size(max = 100)`. |
| `@Email` | Checks whether a non-null character sequence has a valid email format according to the validation provider. | Check the format of contact or account email fields. | [CreateUserRequest](../src/main/java/org/example/shopping/dto/request/post/CreateUserRequest.java) applies `@Email` alongside `@NotBlank` and `@Size(max = 254)`. |
| `@Positive` | Checks that a numeric value is greater than zero. Null passes this constraint. | Validate identifiers and strictly positive quantities. | [OrderItemRequest](../src/main/java/org/example/shopping/dto/request/OrderItemRequest.java) requires `quantity` to be greater than zero. |
| `@PositiveOrZero` | Checks that a numeric value is zero or greater. Null passes this constraint. | Validate prices, counters, or balances that can be zero. | [CreateProductRequest](../src/main/java/org/example/shopping/dto/request/post/CreateProductRequest.java) permits a zero price and rejects negative prices. |
| `@Digits` | Caps the integer and fractional digit counts of a non-null numeric value. | Validate decimal values against a storage format or business constraint. | [CreateProductRequest](../src/main/java/org/example/shopping/dto/request/post/CreateProductRequest.java) applies `@Digits(integer = 10, fraction = 2)` to `price`. |

## Jackson

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@JsonProperty` | Declares a Jackson property and can specify the name used in JSON serialization and deserialization. | Keep public JSON keys explicit on DTO fields or record components. | [OrderItemRequest](../src/main/java/org/example/shopping/dto/request/OrderItemRequest.java) uses `@JsonProperty(ShoppingJsonKeys.PRODUCT_ID)` to bind the JSON key `productId`. |

## OpenAPI

Springdoc reads Swagger annotations to generate the OpenAPI description. Spring MVC, Bean Validation, and Jackson handle the corresponding request and response behavior at runtime. [Swagger annotation reference](https://github.com/swagger-api/swagger-core/wiki/Swagger-2.X---Annotations).

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@Tag` | Associates operations with a named OpenAPI group. | Group related endpoints in generated documentation. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) declares `@Tag(name = "Products", ...)`. |
| `@Operation` | Describes an endpoint's OpenAPI operation, including its ID, summary, description, or request body. | Explain what an endpoint does and give it a stable operation ID. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) gives the create endpoint the operation ID `createProduct` and summary `Create a product`. |
| `@Parameter` | Describes one OpenAPI parameter, such as a path or query parameter. | Provide parameter descriptions, examples, and schema details. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) documents the path ID with `@Parameter(description = "Positive product ID", example = "1")`. |
| `@RequestBody` (Swagger) | Describes an operation's request body in OpenAPI, including its content and requiredness. | Publish request models, media types, and sample payloads. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) uses `@io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, ...)` inside the create operation to document JSON based on `CreateProductRequest`. |
| `@ApiResponse` | Describes a possible HTTP response, including its status code, description, content, or headers. | List success and error responses for an operation. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) documents HTTP 201 for create, with a `Location` header and a `ProductResponse` body. |
| `@Content` | Describes a media type and its schema or examples in the API contract. | Document JSON request bodies, JSON responses, and problem details. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) documents the create endpoint's HTTP 400 body as `application/problem+json` with a `BadRequestProblem` schema. |
| `@Schema` | Describes an OpenAPI schema or property, including its type, constraints, examples, or Java implementation class. | Describe DTO properties or reference a model in an operation. | [OrderItemRequest](../src/main/java/org/example/shopping/dto/request/OrderItemRequest.java) documents `quantity` with a minimum of 1 and an example of 3. |
| `@ArraySchema` | Describes an array, its item schema, and array-level constraints. | Document list responses or array-valued request fields. | [CreateOrderRequest](../src/main/java/org/example/shopping/dto/request/post/CreateOrderRequest.java) documents `items` with `@ArraySchema(minItems = 1, ...)`. |
| `@ExampleObject` | Supplies a named example value for OpenAPI documentation. | Show realistic request or response payloads. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) attaches `@ExampleObject(name = "Product to create", value = CREATE_REQUEST_EXAMPLE)` to the create request content. |
| `@Header` | Describes an HTTP header in OpenAPI. | Document response headers such as `Location` or pagination metadata. | [ProductController](../src/main/java/org/example/shopping/controller/ProductController.java) documents the create response's `Location` header as a string with URI format. |

## Jakarta Persistence

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@Entity` | Declares a class whose instances are managed by JPA as persistent entities. | Represent database-backed domain records. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) represents persisted orders. |
| `@Table` | Specifies the primary table for an entity and can supply schema-generation metadata. | Map an entity to an explicit table name or schema. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) uses `PURCHASE_ORDER_TABLE_NAME` to map to `purchase_order`. |
| `@MappedSuperclass` | Defines mappings inherited by entity subclasses. The superclass has no entity table of its own. | Reuse audit fields and other shared persistence mappings. | [CreatableEntity](../src/main/java/org/example/shopping/entity/CreatableEntity.java) supplies the `createdAt` and `deleted` fields to its entity subclasses. |
| `@Id` | Identifies an entity's primary key. | Give JPA the identity it uses to find and track a record. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) marks its `Long id` as the key. |
| `@GeneratedValue` | Specifies how JPA obtains a generated primary key. | Use database identity columns or sequences for new records. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) uses `@GeneratedValue(strategy = GenerationType.IDENTITY)` for its database-generated ID. |
| `@Column` | Configures the column for a persistent attribute, including name, nullability, length, precision, or participation in writes. | Map fields to existing columns or express database column constraints. | [ProductEntity](../src/main/java/org/example/shopping/entity/ProductEntity.java) maps `ProductColumns.PRICE` as non-null with precision 12 and scale 2. |
| `@Version` | Marks the revision field used by JPA for optimistic locking. | Detect writes based on stale entity state. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) applies `@Version` to `version`. Its custom soft-delete SQL also checks the version. |
| `@ManyToOne` | Maps an association from an entity to one target that can be shared by multiple entities. | Link line items to products or orders to users. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) maps `user` with `@ManyToOne(fetch = FetchType.LAZY, optional = false)`. |
| `@OneToMany` | Maps an entity's collection of related entities and configures options such as cascading and orphan removal. | Model aggregate children that are managed with their parent. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) maps `items` with `mappedBy = "order"`, cascades operations, and removes lines orphaned during replacement. |
| `@JoinColumn` | Specifies the column used to join an association, typically a foreign-key column. | Name the column that stores the referenced entity's ID. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) uses a non-null `user_id` join column for `user`. |
| `@ForeignKey` | Configures a foreign-key constraint for JPA schema generation, including its name. | Align generated constraint names with an established schema. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) names the foreign key `fk_order_user` inside `@JoinColumn`. The project creates that constraint through [schema.sql](../src/main/resources/schema.sql). |
| `@OrderBy` | Specifies the attribute order of an association collection when JPA retrieves it. | Return children in a predictable order. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) orders line items by `OrderItemEntity.OrderItemColumns.ID` ascending. |

## Hibernate and Spring Data JPA

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@Generated` (Hibernate) | Tells Hibernate to retrieve a property value generated by the database after the specified write events. | Read timestamps produced by defaults or triggers into the entity. | [UpdatableEntity](../src/main/java/org/example/shopping/entity/UpdatableEntity.java) marks `updatedAt` with `@Generated(event = {EventType.INSERT, EventType.UPDATE}, writable = true)` so Hibernate reads the timestamp after inserts and updates. |
| `@SQLDelete` (Hibernate) | Supplies custom SQL that Hibernate executes in place of its usual delete statement. | Implement soft deletion or another database-specific delete operation. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) sets `deleted = true` for the matching ID and version, with `Expectation.RowCount` checking the affected row count. |
| `@SQLRestriction` (Hibernate) | Adds an always-applied native SQL predicate to Hibernate-generated SQL for an entity or collection. | Hide soft-deleted records in ORM queries. Handwritten JDBC queries need their own predicates. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) builds the `deleted = false` predicate using the inherited column constant. |
| `@EntityGraph` (Spring Data JPA) | Sets the fetch graph for a repository query, including which associations to fetch up front. | Load associations needed for a list or detail response and avoid per-record lazy loads. | [OrderRepository](../src/main/java/org/example/shopping/repository/OrderRepository.java) uses `@EntityGraph(attributePaths = "items")` on `findAllByOrderByIdAsc()` to fetch order lines with their orders. |
| `@Lock` (Spring Data JPA) | Sets the JPA lock mode for a repository method. | Coordinate concurrent reads and writes inside transactions. | [OrderRepository](../src/main/java/org/example/shopping/repository/OrderRepository.java) uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` on `findOrderById(...)` to serialize updates and deletes of the same order. |

[Hibernate ORM guide to custom SQL](https://docs.hibernate.org/orm/7.2/introduction/html_single/), [`@Generated` API](https://docs.hibernate.org/orm/7.2/javadocs/org/hibernate/annotations/Generated.html), [`@SQLRestriction` API](https://docs.hibernate.org/orm/7.2/javadocs/org/hibernate/annotations/SQLRestriction.html).

## MapStruct

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@Mapper` | Tells MapStruct to generate a mapping implementation during compilation. | Convert between DTOs, domain objects, and persistence entities. | [OrderMapper](../src/main/java/org/example/shopping/mapper/domainentity/OrderMapper.java) sets the Spring component model and `unmappedTargetPolicy = ReportingPolicy.ERROR` so the mapper is injectable and unmapped target properties fail compilation. |
| `@Mapping` | Configures an individual target property, such as its source, conversion, or exclusion from mapping. | Rename properties, flatten nested objects, or skip values set by the server. | [OrderMapper](../src/main/java/org/example/shopping/mapper/domainentity/OrderMapper.java) uses `@Mapping(target = "userId", source = "user.id")` to flatten the user association. |

## Lombok

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@Getter` | Generates getters for annotated fields or eligible fields in an annotated class. `AccessLevel.NONE` suppresses generation for a field. | Expose readable properties while controlling field access. | [OrderEntity](../src/main/java/org/example/shopping/entity/OrderEntity.java) uses a class-level getter and applies `@Getter(AccessLevel.NONE)` to its internal `version` field. |
| `@Setter` | Generates setters for annotated fields or eligible non-final fields in an annotated class. | Allow targeted updates to mutable fields. | [ProductEntity](../src/main/java/org/example/shopping/entity/ProductEntity.java) generates setters for `name` and `price`. |
| `@Data` | Generates getters, setters for non-final fields, `equals`, `hashCode`, `toString`, and a required-arguments constructor subject to Lombok's generation rules. | Define mutable data holders with standard Java methods. | [ProductDomain](../src/main/java/org/example/shopping/domain/ProductDomain.java) uses `@Data` for its accessors and object methods and explicitly selects its constructors with separate Lombok annotations. |
| `@Builder` | Generates a fluent builder for a type, constructor, or method. | Create objects with named arguments and control which values callers supply. | [ProductEntity](../src/main/java/org/example/shopping/entity/ProductEntity.java) annotates the constructor that takes `name` and `price`, so the builder exposes those inputs. |
| `@Builder.Default` | Uses a field initializer as the default when the caller leaves that field unset in a class-level builder. | Initialize collections or default values for builder-created objects. | [OrderDomain](../src/main/java/org/example/shopping/domain/OrderDomain.java) initializes `items` to a new `ArrayList<>()` when omitted from the builder. [Lombok builder reference](https://projectlombok.org/features/Builder). |
| `@NoArgsConstructor` | Generates a constructor with no parameters and optional access control. | Support framework instantiation or allow empty data objects. | [ProductEntity](../src/main/java/org/example/shopping/entity/ProductEntity.java) uses `@NoArgsConstructor(access = AccessLevel.PROTECTED)` for JPA instantiation. |
| `@AllArgsConstructor` | Generates a constructor with parameters for the instance fields covered by Lombok. | Construct a data object with all its values supplied. | [ProductDomain](../src/main/java/org/example/shopping/domain/ProductDomain.java) has a generated constructor for `id`, `name`, `price`, `createdAt`, and `updatedAt`. |
| `@RequiredArgsConstructor` | Generates a constructor for uninitialized final fields and uninitialized fields marked `@NonNull`. | Use constructor injection for a Spring component's dependencies. | [OrderSummaryRepository](../src/main/java/org/example/shopping/repository/OrderSummaryRepository.java) gets a constructor for its JDBC template, query registry, and row mapper. |
| `@NonNull` | Adds a null check to an annotated parameter or to Lombok-generated methods that accept a value for an annotated field. | Enforce a non-null Java member when values are assigned through generated constructors or setters. | [OrderDomain](../src/main/java/org/example/shopping/domain/OrderDomain.java) applies `@NonNull` to `items`, so generated setters and constructors reject a null list supplied by the caller. |
| `@EqualsAndHashCode` | Generates equality and hash-code methods, with options to include superclass behavior. | Define consistent equality and hashing for data classes. | [ResourceNotFoundException](../src/main/java/org/example/shopping/exception/ResourceNotFoundException.java) uses `@EqualsAndHashCode(callSuper = true)` to incorporate superclass behavior along with its `resource` and `id` fields. |
| `@ToString` | Generates a string representation from instance fields and can include the superclass representation. | Provide readable object diagnostics. | [ResourceNotFoundException](../src/main/java/org/example/shopping/exception/ResourceNotFoundException.java) uses `@ToString(callSuper = true)` to include the superclass's exception text alongside `resource` and `id`. |
| `@Slf4j` | Generates a static SLF4J logger named `log` by default. | Add application logging without writing logger setup code. | [ApiExceptionHandler](../src/main/java/org/example/shopping/controller/ApiExceptionHandler.java) uses the generated logger to log handled HTTP errors with status, route pattern, and exception type. |

## Java and JSpecify

| Annotation | What it does | Common uses | Example in this project |
| --- | --- | --- | --- |
| `@Override` (Java) | Tells the compiler to check that a method overrides a superclass method or implements an interface method. | Catch signature mistakes and show which methods fulfill an inherited contract. | [OrderSummaryRowMapper](../src/main/java/org/example/shopping/extractor/OrderSummaryRowMapper.java) marks `mapRow(...)` as the implementation of Spring JDBC's `RowMapper` method. |
| `@Nullable` (JSpecify) | Marks a reference type as allowing null for callers and static analysis tools. | Document nullable parameters, return types, or generic arguments. | [ApiExceptionHandler](../src/main/java/org/example/shopping/controller/ApiExceptionHandler.java) marks the `body` parameter and response return type of `handleExceptionInternal(...)` as nullable, matching the Spring MVC contract. |
