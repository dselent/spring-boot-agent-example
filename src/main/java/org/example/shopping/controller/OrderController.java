package org.example.shopping.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import java.net.URI;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.example.shopping.constants.ApiPathConstants;
import org.example.shopping.dto.request.post.CreateOrderRequest;
import org.example.shopping.dto.request.put.UpdateOrderRequest;
import org.example.shopping.dto.response.BadRequestProblem;
import org.example.shopping.dto.response.OrderResponse;
import org.example.shopping.dto.response.OrderSummaryResponse;
import org.example.shopping.service.application.OrderService;
import org.springframework.http.ProblemDetail;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Exposes HTTP endpoints for managing orders.
 *
 * @author dselent
 */
// Groups operations under a named tag in the OpenAPI description.
@Tag(name = "Orders", description = "Create, read, replace, and delete purchases and their line items.")
// Registers a web controller whose return values are written to the HTTP response body.
@RestController
// Defines a shared URL path for this controller's request handlers.
@RequestMapping(ApiPathConstants.ORDERS_BASE_PATH)
// Generates a constructor for uninitialized final fields and uninitialized fields marked non-null by Lombok.
@RequiredArgsConstructor
public class OrderController
{
    private static final String CREATE_REQUEST_EXAMPLE = """
            {
              "userId": 1,
              "items": [
                {
                  "productId": 2,
                  "quantity": 3
                }
              ]
            }
            """;
    
    private static final String UPDATE_REQUEST_EXAMPLE = """
            {
              "id": 10,
              "userId": 1,
              "items": [
                {
                  "productId": 2,
                  "quantity": 3
                }
              ]
            }
            """;
    
    private static final String RESPONSE_EXAMPLE = """
            {
              "id": 10,
              "userId": 1,
              "items": [
                {
                  "id": 11,
                  "productId": 2,
                  "quantity": 3,
                  "unitPrice": 4.5,
                  "createdAt": "2026-01-15T10:30:00Z"
                }
              ],
              "total": 13.5,
              "createdAt": "2026-01-15T10:30:00Z",
              "updatedAt": "2026-01-15T10:30:00Z"
            }
            """;
    
    private static final String SUMMARY_LIST_EXAMPLE = """
            [
              {
                "id": 10,
                "userId": 1,
                "itemCount": 1,
                "total": 13.5
              }
            ]
            """;

    private final OrderService orderService;

    /**
     * Creates an order from a validated request.
     *
     * @param request the order fields supplied by the client
     * @return HTTP 201 with the created resource and its location
     */
    // Documents an HTTP operation in the generated OpenAPI description.
    @Operation(operationId = "createOrder", summary = "Create an order",
            description = "Validates the user and product IDs, captures current catalog prices, and saves the order and its items in one transaction.",
            // Documents the request body and whether it is required in OpenAPI.
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    // Describes an OpenAPI payload's media type, schema, and examples.
                    content = @Content(mediaType = "application/json",
                            // Describes the shape and metadata of a value in OpenAPI.
                            schema = @Schema(implementation = CreateOrderRequest.class),
                            // Supplies a named example for the OpenAPI documentation.
                            examples = @ExampleObject(name = "Order to create", value = CREATE_REQUEST_EXAMPLE))))

    // Documents an HTTP response status and its associated details in OpenAPI.
    @ApiResponse(responseCode = "201", description = "Created successfully.",
            // Documents an HTTP header in OpenAPI.
            headers = @Header(name = "Location", description = "URI of the new resource.",
                    schema = @Schema(type = "string", format = "uri")),
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = OrderResponse.class),
                    examples = @ExampleObject(name = "Order", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "Malformed JSON or invalid request fields.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))
    
    @ApiResponse(responseCode = "404", description = "A referenced user or product does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    
    @ApiResponse(responseCode = "409", description = "A referenced user or product changed concurrently and the order could not be saved.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    
    @ApiResponse(responseCode = "415", description = "The request must use a supported JSON media type.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    
    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    // Checks the authorization expression before invoking the method when method security is enabled.
    // Spring Security resolves #request by the Java parameter name retained in the compiled class.
    @PreAuthorize("@customAuthorizationServiceImpl.canAccessUser(authentication, #request.userId())")
    // Routes HTTP POST requests to this method.
    @PostMapping
    public ResponseEntity<OrderResponse> create(
            // Triggers Bean Validation on this object and cascades to fields marked for validation.
            @Valid
            // Deserializes the HTTP request body into this controller parameter.
            @RequestBody CreateOrderRequest request)
    {
        OrderResponse response = orderService.create(request);

        // Append the new order ID to the current request URI, dropping any query string.
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").build(response.id());

        // Set the resulting URI as the Location header on the 201 Created response.
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Lists visible orders in ascending ID order. A non-admin caller in the secure profile sees only their own orders.
     *
     * @return the matching orders with their items, or an empty list
     */
    @Operation(operationId = "listOrders", summary = "List orders",
            description = "Returns orders with their items in ascending order ID. In the secure profile, administrators see all orders and other callers see only their own.")

    @ApiResponse(responseCode = "200", description = "Order details, or an empty array.",
            content = @Content(mediaType = "application/json",
                    // Describes an array and its item schema in OpenAPI.
                    array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class)),
                    examples = @ExampleObject(name = "Order details", value = "[" + RESPONSE_EXAMPLE + "]")))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor assigned a valid shopping identity.", content = @Content)

    @PreAuthorize("@customAuthorizationServiceImpl.canListUsersAndOrders(authentication)")
    // Routes HTTP GET requests to this method.
    @GetMapping
    public List<OrderResponse> list()
    {
        return orderService.list();
    }

    /**
     * Retrieves an order by ID.
     *
     * @param id the positive order ID
     * @return the matching order
     */
    @Operation(operationId = "getOrder", summary = "Get an order",
            description = "Returns an order with its items and the total calculated from captured prices.")

    @ApiResponse(responseCode = "200", description = "Resource found.",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = OrderResponse.class),
                    examples = @ExampleObject(name = "Order", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "The path ID must be a positive integer.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The order does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    @PreAuthorize("@customAuthorizationServiceImpl.canAccessOrder(authentication, #id)")
    @GetMapping("/{id}")
    public OrderResponse get(
            // Documents an operation parameter in OpenAPI.
            @Parameter(description = "Positive order ID", example = "1")
            // Binds a URI template variable to this controller parameter.
            @PathVariable
            // Requires a numeric value greater than zero.
            @Positive long id)
    {
        return orderService.get(id);
    }

    /**
     * Replaces an order and its line items.
     *
     * @param id      the positive order ID
     * @param request the order fields supplied by the client
     * @return the updated order
     */
    @Operation(operationId = "updateOrder", summary = "Replace an order",
            description = "Replaces the user and all items in one transaction. Replacement items capture current catalog prices. The order ID and creation time are preserved. In the secure profile, administrators can replace any order and assign its owner. Other callers can replace their own orders while retaining ownership.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UpdateOrderRequest.class),
                            examples = @ExampleObject(name = "Order to replace", value = UPDATE_REQUEST_EXAMPLE))))

    @ApiResponse(responseCode = "200", description = "Updated successfully.",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = OrderResponse.class),
                    examples = @ExampleObject(name = "Order", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "Invalid request fields, malformed JSON, or a body ID that does not match the path ID.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The order or a referenced user or product does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "409", description = "A referenced user or product changed concurrently and the order could not be saved.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "415", description = "The request must use a supported JSON media type.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    // The policy reads the caller from authentication. The body supplies the requested order owner.
    @PreAuthorize("@customAuthorizationServiceImpl.canReplaceOrder(authentication, #id, #request.userId())")
    // Routes HTTP PUT requests to this method.
    @PutMapping("/{id}")
    public OrderResponse update(
            @Parameter(description = "Positive order ID", example = "10")
            @PathVariable @Positive long id,
            @Valid @RequestBody UpdateOrderRequest request)
    {
        if (id != request.id())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Body ID must match the path ID.");
        }

        return orderService.update(id, request);
    }

    /**
     * Deletes the order with the supplied ID.
     *
     * @param id the positive order ID
     * @return HTTP 204 after successful deletion
     */
    @Operation(operationId = "deleteOrder", summary = "Delete an order",
            description = "Soft-deletes the order and all its current items.")

    @ApiResponse(responseCode = "204", description = "Deleted successfully.", content = @Content)

    @ApiResponse(responseCode = "400", description = "The path ID must be a positive integer.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The order does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    @PreAuthorize("@customAuthorizationServiceImpl.canAccessOrder(authentication, #id)")
    // Routes HTTP DELETE requests to this method.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Positive order ID", example = "1") @PathVariable @Positive long id)
    {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Lists order summaries for the user selected by the query parameter.
     *
     * @param userId the positive user ID
     * @return the order summaries in ascending order ID, or an empty list
     */
    @Operation(operationId = "getOrderSummaries", summary = "Get order summaries for a user",
            description = "Returns summaries in ascending order ID. In the secure profile, administrators can request summaries for any user and other callers can request only their own.")

    @ApiResponse(responseCode = "200", description = "Order summaries, or an empty array.",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = OrderSummaryResponse.class)),
                    examples = @ExampleObject(name = "Order summaries", value = SUMMARY_LIST_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "The userId query parameter is required and must be a positive integer.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The specified user does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    @PreAuthorize("@customAuthorizationServiceImpl.canAccessUser(authentication, #userId)")
    @GetMapping("/summaries")
    public List<OrderSummaryResponse> getOrderSummaries(
            @Parameter(description = "Positive ID of the user whose order summaries to return.", example = "1")
            // Binds a request parameter to this controller parameter.
            @RequestParam("userId") @Positive long userId)
    {
        return orderService.summaries(userId);
    }
}
