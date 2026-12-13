---
name: extend-rest-api
description: Add or change shopping REST endpoints, custom exceptions, or shared HTTP error handling, including request validation, preauthorization, service mapping, and OpenAPI and Postman coverage.
---

# Extend the REST API

Use this for changes to HTTP routes, requests, responses, or controller-facing service behavior. Start with the desired resource, inputs, status codes, error cases, and compatibility expectations. Confirm ambiguous contract or business changes with the requester.

Read [architecture](../../knowledge/architecture.md) and [implementation conventions](../../references/implementation.md). For order semantics also read [data and rules](../../knowledge/data-and-rules.md).

Follow [service method readability](../../references/implementation.md#service-method-readability) when editing application or domain service implementations.

1. Use the [Shopping package inventory](../reproduce-shopping-api/assets/package-design.md) to place a new resource beside User, Product and Order in the layer packages. Give it a controller, application and domain service interfaces with separate implementations, request and response DTO mappers, an entity mapper and a repository as its operations require. Trace Product for simple writes or Order for aggregates and summary reads. Reuse route constants, validation and status conventions.
2. Add or change boundary DTOs and the resource's one-way MapStruct interfaces in `mapper.dtodomain`. Use `<Resource>RequestMapper.toDomain` for create and update requests and their nested DTOs. Use `<Resource>ResponseMapper.toResponseDto` for domain results and their nested values. Inject both mappers separately in the application service. Pass domain objects directly to domain services and pass the validated path ID separately on update. Follow the [mapper conventions and examples](../../references/implementation.md#dto-and-persistence-mappers).
3. Update request validation and response documentation together. For each new or changed operation, add or refresh named, complete JSON examples in OpenAPI for its JSON request body and each distinct successful JSON response shape. Use realistic values that satisfy validation and agree with related fields, such as order totals and line prices. Leave bodyless responses such as 204 without a payload example. Follow [OrderController](../../../src/main/java/org/example/shopping/controller/OrderController.java) for operation-level examples, including the separate order details and user summary operations. Preserve existing field and status semantics unless the change was requested.
4. Add or update executable requests and assertions in the core and secure Postman collections as applicable. Verify success, invalid input, and the affected error cases through HTTP. Follow [verification](../../references/verification.md) and inspect the affected operations at `/v3/api-docs` to confirm examples appear as JSON objects or arrays under the correct request or response media type and match their schemas. If multiple Spring mappings share an OpenAPI operation, verify that every documented response variant has a matching example.

For DELETE endpoints, keep the deletion flag internal and preserve the documented status for active references. Verify that subsequent reads, lists, and summaries exclude deleted records. See [data and rules](../../knowledge/data-and-rules.md).

Complete when the scoped code and contract agree, the relevant checks have run, and any blocked or compatibility-sensitive checks are reported.

## Custom exceptions

- Follow the local exception pattern in [ResourceNotFoundException](../../../src/main/java/org/example/shopping/exception/ResourceNotFoundException.java). Use Lombok `@Getter`, `@ToString(callSuper = true)`, and `@EqualsAndHashCode(callSuper = true)`, and initialize private final context fields in both constructors. Take the caller-supplied `String message` first and add `Throwable cause` last in the cause-aware overload. Pass the message and, when supplied, the original cause to the superclass so `getMessage()` and `getCause()` preserve them.
- For a missing record, construct `ResourceNotFoundException(String message, String resource, long id)` or its cause-aware overload. For the standard message, format the public `DEFAULT_MESSAGE_FORMAT` (`"%s %d was not found."`) at the lookup site with `String.format(Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, resource, id)`. Pass the same resource and ID as constructor arguments. See [ProductDomainServiceImpl](../../../src/main/java/org/example/shopping/service/domain/impl/ProductDomainServiceImpl.java).
- Treat the message as client-facing text. [ApiExceptionHandler](../../../src/main/java/org/example/shopping/controller/ApiExceptionHandler.java) uses `getMessage()` as the HTTP 404 `ProblemDetail.detail`, including when the caller supplies custom text.

## Shared HTTP error handling

For controller advice or validation response changes, follow the [controller advice reference](../../references/implementation.md#controller-advice). Reuse the shared advice and document HTTP 400 responses as `application/problem+json` with the `BadRequestProblem` schema. Keep its `errors` array optional for bad requests that do not involve constraint violations. Verify the runtime and OpenAPI contracts with the [HTTP error checks](../../references/verification.md#http-error-checks).

When changing shared exception logging, follow [controller advice logging](../../references/implementation.md#controller-advice-logging) for the `@Slf4j` pattern, safe event fields, and profile-specific console setup.

## JSON null handling

[AppConfig](../../../src/main/java/org/example/shopping/config/AppConfig.java) registers `JsonNullableJackson3Module` as a Jackson 3 `JacksonModule` bean. The current user DTOs use a nullable `Boolean` for `disabled`. Omission and explicit null have the same effect in the user domain service.

Consider `JsonNullable<T>` when a request contract needs to distinguish omission, explicit JSON null, and a supplied value. Verify all three states through the configured HTTP mapper when introducing such a DTO.

## Request and response DTOs

- Define wire property names in [ShoppingJsonKeys](../../../src/main/java/org/example/shopping/dto/jsonkeyconstants/ShoppingJsonKeys.java). Use the same constant in `@JsonProperty` wherever a JSON name appears on request or response record components, including nested DTOs. Preserve published JSON names when renaming Java components.
- Use `Create<Resource>Request` in `dto.request.post` and `Update<Resource>Request` in `dto.request.put`. The POST body omits the generated resource ID. The PUT body requires a boxed `Long id` with `@NotNull` and `@Positive`. Share nested DTOs whose payload is identical, such as `OrderItemRequest`. POST can still include IDs that reference existing resources.
- Keep the PUT `/{id}` route and use its path ID for authorization and resource lookup. Before calling the service, return HTTP 400 if the validated body ID differs from the path ID. Follow [ProductController](../../../src/main/java/org/example/shopping/controller/ProductController.java) for the check and separate request examples.
- Verify that OpenAPI omits the resource ID from the POST schema and marks it required in the PUT schema. For PUT, exercise a matching ID and check that missing, null, nonpositive, and mismatched IDs return HTTP 400 without a write. Use matching IDs in Postman requests that test other update behavior.

## Preauthorization and authorization service design

- Give each shopping controller handler, including alternate mappings of the same route, a method-level `@PreAuthorize` that calls one boolean policy method on [CustomAuthorizationServiceImpl](../../../src/main/java/org/example/shopping/service/domain/impl/CustomAuthorizationServiceImpl.java). Pass Spring Security's `authentication` and the resource IDs the policy needs. For example, [OrderController](../../../src/main/java/org/example/shopping/controller/OrderController.java) passes the path order ID and the requested owner ID to `canReplaceOrder`.
- Compose each operation's policy in methods such as `canAccessUser`, `canAccessOrder`, and `canReplaceOrder`. Reuse the existing authentication, role, and identity checks. Keep transaction-time rechecks and collection scoping consistent with the controller policy.
- Preserve the secure-profile policy. Authenticated callers with the `ADMIN` or `Admin` app role can perform shopping operations without a `shop_user_id`. For ownership checks on other callers, use the issuer-managed `shop_user_id` as the caller's identity and treat request IDs as resource selectors. Preserve unauthenticated local use outside the secure profile.
- Share the order access policy between preauthorization and transactional enforcement. The controller policy can look up ownership by order ID. The transactional check uses the owner of the order actually loaded, under the write lock for deletion or replacement. Replacement also checks that regular callers retain ownership. Use `scopedShoppingUserId()` for collection filtering, with unrestricted results for admins and outside the secure profile. Follow [OrderDomainServiceImpl](../../../src/main/java/org/example/shopping/service/domain/impl/OrderDomainServiceImpl.java).
- For authorization changes, exercise Spring-proxied handlers to verify expression argument binding and access decisions. Cover admins without a shopping identity, regular owners and non-owners, and ownership reassignment where applicable. Use the [verification reference](../../references/verification.md) for secure-profile HTTP checks.
