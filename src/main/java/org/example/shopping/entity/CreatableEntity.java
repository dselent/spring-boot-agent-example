package org.example.shopping.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.time.Instant;

import lombok.Getter;
import org.hibernate.annotations.Generated;

/**
 * Provides the database-generated creation timestamp and soft-delete flag for persistent shopping records.
 *
 * @author dselent
 */
// Makes the superclass's persistence mappings available to its entity subclasses.
@MappedSuperclass
public abstract class CreatableEntity
{
    /** Column names shared by entities with creation and soft-delete mappings. */
    public static final class CreatableColumns
    {
        /** Database-generated creation timestamp column. */
        public static final String CREATED_AT = "created_at";

        /** Soft-delete flag column. */
        public static final String DELETED = "deleted";

        private CreatableColumns()
        {
        }
    }

    /** Database-generated creation timestamp, or {@code null} before persistence. */
    @Getter
    @Generated
    @Column(name = CreatableColumns.CREATED_AT, nullable = false, updatable = false)
    private Instant createdAt;

    /** Soft-delete flag managed by the database default and each entity's delete SQL. */
    @Getter
    @Column(name = CreatableColumns.DELETED, nullable = false, insertable = false, updatable = false)
    private boolean deleted;
}
