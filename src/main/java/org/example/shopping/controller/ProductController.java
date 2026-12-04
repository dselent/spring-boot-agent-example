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
import org.example.shopping.dto.request.post.CreateProductRequest;
import org.example.shopping.dto.request.put.UpdateProductRequest;
import org.example.shopping.dto.response.BadRequestProblem;
import org.example.shopping.dto.response.ProductResponse;
import org.example.shopping.service.application.ProductService;
import org.springframework.http.ProblemDetail;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Exposes HTTP endpoints for managing products.
 *
 * @author dselent
 */
@Tag(name = "Products", description = "Manage the product catalog and current prices.")
@RestController
@RequestMapping(ApiPathConstants.PRODUCTS_BASE_PATH)
@RequiredArgsConstructor
public class ProductController
{
    private static final String CREATE_REQUEST_EXAMPLE = """
            {
              "name": "Notebook",
              "price": 4.5
            }
            """;

    private static final String UPDATE_REQUEST_EXAMPLE = """
            {
              "id": 1,
              "name": "Notebook",
              "price": 4.5
            }
            """;

    private static final String RESPONSE_EXAMPLE = """
            {
              "id": 2,
              "name": "Notebook",
              "price": 4.5,
              "createdAt": "2026-01-15T10:30:00Z",
              "updatedAt": "2026-01-15T10:30:00Z"
            }
            """;

    private final ProductService productService;

    /**
     * Creates a product from a validated request.
     *
     * @param request the product fields supplied by the client
     * @return HTTP 201 with the created resource and its location
     */
    @Operation(operationId = "createProduct", summary = "Create a product",
            description = "Adds a product with a nonnegative catalog price.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CreateProductRequest.class),
                            examples = @ExampleObject(name = "Product to create", value = CREATE_REQUEST_EXAMPLE))))

    @ApiResponse(responseCode = "201", description = "Created successfully.",
            headers = @Header(name = "Location", description = "URI of the new resource.",
                    schema = @Schema(type = "string", format = "uri")),
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ProductResponse.class),
                    examples = @ExampleObject(name = "Product", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "Malformed JSON or invalid request fields.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "415", description = "The request must use a supported JSON media type.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @PreAuthorize("@customAuthorizationServiceImpl.isAuthenticated(authentication)")
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request)
    {
        ProductResponse response = productService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").build(response.id());
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Lists all products in ascending ID order.
     *
     * @return the full resource list, or an empty list
     */
    @Operation(operationId = "listProducts", summary = "List products",
            description = "Returns all products in ascending ID order.")

    @ApiResponse(responseCode = "200", description = "Resource list. An empty result is an empty array.",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class)),
                    examples = @ExampleObject(name = "Product list", value = "[" + RESPONSE_EXAMPLE + "]")))

    @PreAuthorize("@customAuthorizationServiceImpl.isAuthenticated(authentication)")
    @GetMapping
    public List<ProductResponse> list()
    {
        return productService.list();
    }

    /**
     * Retrieves a product by ID.
     *
     * @param id the positive product ID
     * @return the matching product
     */
    @Operation(operationId = "getProduct", summary = "Get a product",
            description = "Returns the product identified by the path ID.")

    @ApiResponse(responseCode = "200", description = "Resource found.",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ProductResponse.class),
                    examples = @ExampleObject(name = "Product", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "The path ID must be a positive integer.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The product does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @PreAuthorize("@customAuthorizationServiceImpl.isAuthenticated(authentication)")
    @GetMapping("/{id}")
    public ProductResponse get(@Parameter(description = "Positive product ID", example = "1") @PathVariable @Positive long id)
    {
        return productService.get(id);
    }

    /**
     * Replaces the writable fields of a product.
     *
     * @param id      the positive product ID
     * @param request the product fields supplied by the client
     * @return the updated product
     */
    @Operation(operationId = "updateProduct", summary = "Update a product",
            description = "Replaces the name and catalog price. Prices captured on existing order items are preserved.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UpdateProductRequest.class),
                            examples = @ExampleObject(name = "Product to update", value = UPDATE_REQUEST_EXAMPLE))))

    @ApiResponse(responseCode = "200", description = "Updated successfully.",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ProductResponse.class),
                    examples = @ExampleObject(name = "Product", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "Invalid request fields, malformed JSON, or a body ID that does not match the path ID.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The product does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "415", description = "The request must use a supported JSON media type.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @PreAuthorize("@customAuthorizationServiceImpl.isAuthenticated(authentication)")
    @PutMapping("/{id}")
    public ProductResponse update(@Parameter(description = "Positive product ID", example = "1") @PathVariable @Positive long id,
                                  @Valid @RequestBody UpdateProductRequest request)
    {
        if (id != request.id())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Body ID must match the path ID.");
        }
        return productService.update(id, request);
    }

    /**
     * Deletes the product with the supplied ID.
     *
     * @param id the positive product ID
     * @return HTTP 204 after successful deletion
     */
    @Operation(operationId = "deleteProduct", summary = "Delete a product",
            description = "Soft-deletes the product if no active order line references it.")

    @ApiResponse(responseCode = "204", description = "Deleted successfully.", content = @Content)

    @ApiResponse(responseCode = "400", description = "The path ID must be a positive integer.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The product does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "409", description = "An active order line references the product.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @PreAuthorize("@customAuthorizationServiceImpl.isAuthenticated(authentication)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Positive product ID", example = "1") @PathVariable @Positive long id)
    {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
