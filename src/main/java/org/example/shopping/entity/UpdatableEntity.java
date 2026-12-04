package org.example.shopping.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/**
 * Adds a database-maintained update timestamp to mutable shopping records.
 *
 * @author dselent
 */
@MappedSuperclass
public abstract class UpdatableEntity extends CreatableEntity
{
    /** Column names shared by entities with update timestamp mappings. */
    public static final class UpdatableColumns
    {
        /** Database-maintained update timestamp column. */
        public static final String UPDATED_AT = "updated_at";

        private UpdatableColumns()
        {
        }
    }

    /** Update timestamp assigned by PostgreSQL when the row is written. */
    @Getter
    @Setter
    @Generated(event = {EventType.INSERT, EventType.UPDATE}, writable = true)
    @Column(name = UpdatableColumns.UPDATED_AT, nullable = false, insertable = false)
    private Instant updatedAt;
}
