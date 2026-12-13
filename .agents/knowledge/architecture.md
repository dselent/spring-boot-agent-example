# Architecture and stack

## Module layout

- The project is a single Java module declared in [settings.gradle](../../settings.gradle). [build.gradle](../../build.gradle) sets source and target compatibility to Java 17 and uses the invoking JDK. [Gradle wrapper properties](../../gradle/wrapper/gradle-wrapper.properties) identify Gradle 9.2.0.
- The [catalog](../../gradle/libs.versions.toml) declares the Spring Boot, Spring dependency management, MapStruct, springdoc, and Jackson nullable module versions. Boot manages starter, PostgreSQL driver, and Lombok versions. MapStruct and Lombok run during Java compilation. [AppConfig](../../src/main/java/org/example/shopping/config/AppConfig.java) registers the Jackson 3 nullable module. User update requests use a nullable Boolean for `disabled`.
- [ShoppingApplication](../../src/main/java/org/example/shopping/ShoppingApplication.java) starts Boot, scans configuration properties, and is the root of component scanning. Java code lives under `org.example.shopping`. [Resources](../../src/main/resources) contains runtime properties, schema setup, and custom SQL.

For the full list of files by package and where to place them in an empty module, use the [Shopping package inventory](../skills/reproduce-shopping-api/assets/package-design.md). Its worked write and projection paths can be read independently of this checkout.

## Request and data flow

1. Spring MVC controllers validate requests with Jakarta Bean Validation and call an interface in `service.application`. Routes are grouped by [ApiPathConstants](../../src/main/java/org/example/shopping/constants/ApiPathConstants.java).
2. Application implementations use separate `mapper.dtodomain` request and response mappers. Request mappers produce domain objects, and response mappers turn domain results into response DTOs. [OrderServiceImpl](../../src/main/java/org/example/shopping/service/application/impl/OrderServiceImpl.java) maps order details and user summaries to separate response DTOs. The order domain service scopes the detail list to the caller when required.
3. `service.domain` accepts domain objects for writes and returns domain objects. Updates take the target ID separately. Implementations own transactions and use `mapper.domainentity` while the persistence context is open. [OrderDomainServiceImpl](../../src/main/java/org/example/shopping/service/domain/impl/OrderDomainServiceImpl.java) illustrates both JPA and JDBC reads.
4. JPA repositories persist shopping entities. The custom SQL repository returns an order summary domain projection directly via a row mapper. Controllers serialize response DTOs. [ApiExceptionHandler](../../src/main/java/org/example/shopping/controller/ApiExceptionHandler.java) translates missing resources and integrity violations to problem details.

[Implementation conventions](../references/implementation.md) links representative source by change type. The [layering ADR](../../docs/adr/0001-service-boundaries.md) records the observable boundary decision.
