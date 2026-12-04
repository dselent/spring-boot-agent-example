package org.example.shopping.controller;


import lombok.extern.slf4j.Slf4j;
import org.example.shopping.dto.response.BadRequestProblem;
import org.example.shopping.dto.response.BadRequestProblem.ValidationError;
import org.example.shopping.exception.ResourceNotFoundException;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Converts MVC, resource, and database constraint exceptions into HTTP problem details.
 *
 * @author dselent
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler
{
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request)
    {
        List<ValidationError> errors = exception.getBindingResult().getAllErrors().stream()
                .map(error -> validationError(error, "request"))
                .toList();
        ProblemDetail problem = exception.updateAndGetBody(getMessageSource(), LocaleContextHolder.getLocale());
        return handleExceptionInternal(exception, new BadRequestProblem(problem, errors), headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception exception, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request)
    {
        logHandledException(exception, status, request);
        return super.handleExceptionInternal(exception, body, headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request)
    {
        if (exception.isForReturnValue())
        {
            return super.handleHandlerMethodValidationException(exception, headers, status, request);
        }

        List<ValidationError> errors = new ArrayList<>();
        for (ParameterValidationResult result : exception.getParameterValidationResults())
        {
            String field = result instanceof ParameterErrors ? "request"
                    : Objects.requireNonNullElse(result.getMethodParameter().getParameterName(), "request");
            for (MessageSourceResolvable error : result.getResolvableErrors())
            {
                errors.add(validationError(error, field));
            }
        }
        for (MessageSourceResolvable error : exception.getCrossParameterValidationResults())
        {
            errors.add(validationError(error, "request"));
        }
        ProblemDetail problem = exception.updateAndGetBody(getMessageSource(), LocaleContextHolder.getLocale());
        return handleExceptionInternal(exception, new BadRequestProblem(problem, errors), headers, status, request);
    }

    /**
     * Converts a missing resource into an HTTP 404 response.
     *
     * @param exception the exception identifying the missing resource
     * @param request the current request
     * @return the problem details
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail notFound(ResourceNotFoundException exception, WebRequest request)
    {
        logHandledException(exception, HttpStatus.NOT_FOUND, request);
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * Converts a constraint violation into an HTTP 409 response.
     *
     * @param exception the database constraint violation
     * @param request the current request
     * @return the problem details
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail conflict(DataIntegrityViolationException exception, WebRequest request)
    {
        logHandledException(exception, HttpStatus.CONFLICT, request);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The change violates a database constraint. Check for a duplicate email or an existing order reference.");
    }

    private void logHandledException(Exception exception, HttpStatusCode status, WebRequest request)
    {
        Object route = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, WebRequest.SCOPE_REQUEST);
        String exceptionType = exception.getClass().getSimpleName();
        if (status.is5xxServerError())
        {
            log.error("HTTP {} handled for route {} ({})", status.value(), route, exceptionType);
        }
        else
        {
            log.debug("HTTP {} handled for route {} ({})", status.value(), route, exceptionType);
        }
    }

    private ValidationError validationError(MessageSourceResolvable error, String fallbackField)
    {
        String field = error instanceof FieldError fieldError ? fieldError.getField() : fallbackField;
        return new ValidationError(field, Objects.requireNonNullElse(error.getDefaultMessage(), "Invalid value."));
    }
}
