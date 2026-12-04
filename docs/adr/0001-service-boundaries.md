# Service boundaries and mapping

**Status** — Observed in the current implementation.

## Context

The module serves HTTP clients and exposes reusable operations for users, products, and orders. The historical rationale and alternatives are undocumented in this checkout.

## Decision

Controllers call application services. Application services use one-way MapStruct mappers at the DTO boundary. Request mappers convert request DTOs into domain objects for writes. Response mappers convert domain results into response DTOs. Domain services accept domain objects for writes and own transactions, persistence access, and entity-to-domain mapping. Updates use the ID passed separately to select the stored record. Domain values carry the results out of the transaction.

Entities hold persistence mappings and data. Domain services apply business rules and coordinate changes to managed entities, including order-line replacement and price capture.

## Consequences

HTTP representations and persistence can evolve within their boundaries. An endpoint or field change can require multiple models and mappers to stay aligned. Lazy state needed for a result must be read while the transaction is open.

## Evidence

[OrderController](../../src/main/java/org/example/shopping/controller/OrderController.java), [OrderServiceImpl](../../src/main/java/org/example/shopping/service/application/impl/OrderServiceImpl.java), [OrderDomainServiceImpl](../../src/main/java/org/example/shopping/service/domain/impl/OrderDomainServiceImpl.java), [OrderRequestMapper](../../src/main/java/org/example/shopping/mapper/dtodomain/OrderRequestMapper.java), [OrderResponseMapper](../../src/main/java/org/example/shopping/mapper/dtodomain/OrderResponseMapper.java).
