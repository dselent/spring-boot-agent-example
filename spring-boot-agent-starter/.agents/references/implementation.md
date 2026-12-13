# Implementation conventions

For a new project, use the [worked resource and package tree](../skills/extend-rest-api/assets/package-design.md). When adding a second resource, use the first implementation as the local example.

| Change | Files to trace under the application's base package |
| --- | --- |
| HTTP request or response | `controller/XController`, `dto/request/post/CreateXRequest`, `dto/request/put/UpdateXRequest`, `dto/response/XResponse`, `dto/jsonkeyconstants`, `controller/ApiExceptionHandler` |
| Boundary mapping | `service/application/XService`, `service/application/impl/XServiceImpl`, `mapper/dtodomain/XRequestMapper`, `mapper/dtodomain/XResponseMapper` |
| Transaction and storage | `domain/XDomain`, `service/domain/XDomainService`, `service/domain/impl/XDomainServiceImpl`, `entity/XEntity`, `repository/XRepository`, `mapper/domainentity/XMapper` |
| Named SQL projection | `constants/SqlQueryNameConstants`, `config/properties/SqlQueryConfigProperties`, `config/sql/SqlQueryRegistry`, `repository/XSummaryRepository`, `extractor/XSummaryRowMapper` and the query in `src/main/resources/sql/` |

Substitute the resource name for `X` and link these entries to local files when adopting the starter. Use final dependencies and constructor injection in controllers, services and custom repositories. Document interface contracts, including return types and exceptions, and inherit their Javadoc on service overrides.
