package org.example.shopping.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ProblemDetail;

import java.util.List;

/**
 * Problem details for HTTP 400 responses with optional request validation errors.
 */
@Schema(description = "Bad request problem details. The errors array appears for request constraint violations.")
public final class BadRequestProblem extends ProblemDetail
{
    /** The individual request constraint violations. */
    private final List<ValidationError> errors;

    /**
     * Adds validation errors to the problem details created by Spring MVC.
     *
     * @param problem the base problem details
     * @param errors  the request constraint violations
     */
    public BadRequestProblem(ProblemDetail problem, List<ValidationError> errors)
    {
        super(problem);
        this.errors = List.copyOf(errors);
    }

    /**
     * Returns all request constraint violations.
     *
     * @return the validation errors
     */
    @Schema(description = "Individual violations. A field may appear more than once.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    public List<ValidationError> getErrors()
    {
        return errors;
    }

    /**
     * Identifies a request constraint violation.
     *
     * @param field   the request field or parameter, or "request" for a request-level violation
     * @param message the constraint message
     */
    public record ValidationError(
            @Schema(description = "Field or parameter name. Nested fields include the index, such as items[0].quantity.",
                    example = "items[0].quantity")
            String field,
            
            @Schema(description = "Constraint message.", example = "must be greater than 0")
            String message)
    {
    }
}
