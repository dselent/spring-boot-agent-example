package org.example.shopping.exception;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * Indicates that a shopping record could not be found by ID.
 *
 * @author dselent
 */
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ResourceNotFoundException extends RuntimeException
{
    /**
     * The default message template for callers, with the resource type followed by its ID.
     */
    public static final String DEFAULT_MESSAGE_FORMAT = "%s %d was not found.";

    /**
     * The type of record that was requested.
     */
    private final String resource;

    /**
     * The requested record ID.
     */
    private final long id;

    /**
     * Creates an exception with a caller-supplied message.
     *
     * @param message  the detail message
     * @param resource the type of record
     * @param id       the requested record ID
     */
    public ResourceNotFoundException(String message, String resource, long id)
    {
        super(message);
        this.resource = resource;
        this.id = id;
    }

    /**
     * Creates an exception with a caller-supplied message and cause.
     *
     * @param message  the detail message
     * @param resource the type of record
     * @param id       the requested record ID
     * @param cause    the underlying cause
     */
    public ResourceNotFoundException(String message, String resource, long id, Throwable cause)
    {
        super(message, cause);
        this.resource = resource;
        this.id = id;
    }
}
