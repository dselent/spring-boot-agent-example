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
import org.example.shopping.dto.request.post.CreateUserRequest;
import org.example.shopping.dto.request.put.UpdateUserRequest;
import org.example.shopping.dto.response.BadRequestProblem;
import org.example.shopping.dto.response.UserResponse;
import org.example.shopping.service.application.UserService;
import org.springframework.http.ProblemDetail;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Exposes HTTP endpoints for managing users.
 *
 * @author dselent
 */
@Tag(name = "Users", description = "Manage profiles and their disabled flag.")
@RestController
@RequestMapping(ApiPathConstants.USERS_BASE_PATH)
@RequiredArgsConstructor
public class UserController
{
    private static final String CREATE_REQUEST_EXAMPLE = """
            {
              "name": "Ada Shopper",
              "email": "ada@example.com",
              "disabled": false
            }
            """;

    private static final String UPDATE_REQUEST_EXAMPLE = """
            {
              "id": 1,
              "name": "Ada Shopper",
              "email": "ada@example.com",
              "disabled": false
            }
            """;

    private static final String RESPONSE_EXAMPLE = """
            {
              "id": 1,
              "name": "Ada Shopper",
              "email": "ada@example.com",
              "disabled": false,
              "createdAt": "2026-01-15T10:30:00Z",
              "updatedAt": "2026-01-15T10:30:00Z"
            }
            """;

    private final UserService userService;

    /**
     * Creates a user from a validated request.
     *
     * @param request the user fields supplied by the client
     * @return HTTP 201 with the created resource and its location
     */
    @Operation(operationId = "createUser", summary = "Create a user",
            description = "Creates a user with an email address unused by active users. The disabled flag defaults to false when omitted or null.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CreateUserRequest.class),
                            examples = @ExampleObject(name = "User to create", value = CREATE_REQUEST_EXAMPLE))))

    @ApiResponse(responseCode = "201", description = "Created successfully.",
            headers = @Header(name = "Location", description = "URI of the new resource.",
                    schema = @Schema(type = "string", format = "uri")),
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UserResponse.class),
                    examples = @ExampleObject(name = "User", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "Malformed JSON or invalid request fields.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "409", description = "The email address is already in use.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "415", description = "The request must use a supported JSON media type.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @PreAuthorize("@customAuthorizationServiceImpl.isAuthenticated(authentication)")
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request)
    {
        UserResponse response = userService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").build(response.id());
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Lists visible users in ascending ID order. A non-admin caller in the secure profile sees only their own profile.
     *
     * @return the matching users, or an empty list
     */
    @Operation(operationId = "listUsers", summary = "List users",
            description = "Returns visible users in ascending ID order. In the secure profile, administrators see all active users and other callers see only their own profile.")

    @ApiResponse(responseCode = "200", description = "User list. In the secure profile, administrators see all profiles and other callers see only their own. An empty result is an empty array.",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = UserResponse.class)),
                    examples = @ExampleObject(name = "User list", value = "[" + RESPONSE_EXAMPLE + "]")))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    @PreAuthorize("@customAuthorizationServiceImpl.canListUsersAndOrders(authentication)")
    @GetMapping
    public List<UserResponse> list()
    {
        return userService.list();
    }

    /**
     * Retrieves a user by ID.
     *
     * @param id the positive user ID
     * @return the matching user
     */
    @Operation(operationId = "getUser", summary = "Get a user",
            description = "Returns the user identified by the path ID.")

    @ApiResponse(responseCode = "200", description = "Resource found.",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UserResponse.class),
                    examples = @ExampleObject(name = "User", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "The path ID must be a positive integer.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The user does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    @PreAuthorize("@customAuthorizationServiceImpl.canAccessUser(authentication, #id)")
    @GetMapping("/{id}")
    public UserResponse get(@Parameter(description = "Positive user ID", example = "1") @PathVariable @Positive long id)
    {
        return userService.get(id);
    }

    /**
     * Replaces the writable fields of a user.
     *
     * @param id      the positive user ID
     * @param request the user fields supplied by the client
     * @return the updated user
     */
    @Operation(operationId = "updateUser", summary = "Update a user",
            description = "Replaces the name and email. Omitting disabled or sending null preserves the stored flag.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UpdateUserRequest.class),
                            examples = @ExampleObject(name = "User to update", value = UPDATE_REQUEST_EXAMPLE))))

    @ApiResponse(responseCode = "200", description = "Updated successfully.",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UserResponse.class),
                    examples = @ExampleObject(name = "User", value = RESPONSE_EXAMPLE)))

    @ApiResponse(responseCode = "400", description = "Invalid request fields, malformed JSON, or a body ID that does not match the path ID.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The user does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "409", description = "The email address is already in use.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "415", description = "The request must use a supported JSON media type.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)

    @PreAuthorize("@customAuthorizationServiceImpl.canAccessUser(authentication, #id)")
    @PutMapping("/{id}")
    public UserResponse update(@Parameter(description = "Positive user ID", example = "1") @PathVariable @Positive long id, @Valid @RequestBody UpdateUserRequest request)
    {
        if (id != request.id())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Body ID must match the path ID.");
        }
        return userService.update(id, request);
    }

    /**
     * Deletes the user with the supplied ID.
     *
     * @param id the positive user ID
     * @return HTTP 204 after successful deletion
     */
    @Operation(operationId = "deleteUser", summary = "Delete a user",
            description = "Soft-deletes the user if no active order references it.")

    @ApiResponse(responseCode = "204", description = "Deleted successfully.", content = @Content)

    @ApiResponse(responseCode = "400", description = "The path ID must be a positive integer.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = BadRequestProblem.class)))

    @ApiResponse(responseCode = "404", description = "The user does not exist.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "409", description = "An active order references the user.",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

    @ApiResponse(responseCode = "403", description = "The caller is neither an administrator nor authorized by the secure profile ownership policy.", content = @Content)
    @PreAuthorize("@customAuthorizationServiceImpl.canAccessUser(authentication, #id)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Positive user ID", example = "1") @PathVariable @Positive long id)
    {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
