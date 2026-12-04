package org.example.shopping.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.jdbc.Expectation;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores a persisted order and its line items.
 *
 * @author dselent
 */
// Marks this class as a JPA-managed persistent entity.
@Entity
// Specifies the database table mapped to this entity.
@Table(name = OrderEntity.PURCHASE_ORDER_TABLE_NAME)
@SQLDelete(sql = "UPDATE " + OrderEntity.PURCHASE_ORDER_TABLE_NAME
        + " SET " + CreatableEntity.CreatableColumns.DELETED + " = true"
        + " WHERE " + OrderEntity.OrderColumns.ID + " = ?"
        + " AND " + OrderEntity.OrderColumns.VERSION + " = ?"
        + " AND " + CreatableEntity.CreatableColumns.DELETED + " = false",
        verify = Expectation.RowCount.class)
@SQLRestriction(CreatableEntity.CreatableColumns.DELETED + " = false")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderEntity extends UpdatableEntity
{
    /** Table that stores purchase orders. */
    public static final String PURCHASE_ORDER_TABLE_NAME = "purchase_order";

    /** Column names declared by the purchase order mapping. */
    public static final class OrderColumns
    {
        /** Primary key column. */
        public static final String ID = "id";

        /** Optimistic locking version column. */
        public static final String VERSION = "version";

        /** Foreign key column identifying the shopper. */
        public static final String USER_ID = "user_id";

        private OrderColumns()
        {
        }
    }

    // Marks the entity's primary key field.
    @Id
    // Specifies how JPA obtains a generated primary key.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = OrderColumns.ID)
    private Long id;

    // Hibernate checks the version on writes to detect stale order state.
    // Tracks the entity revision for optimistic locking.
    @Getter(AccessLevel.NONE)
    @Version
    @Column(name = OrderColumns.VERSION)
    private long version;

    // Maps an association where multiple entities can reference the same target entity.
    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // Specifies the column that stores the association's foreign key.
    @JoinColumn(name = OrderColumns.USER_ID, nullable = false, foreignKey =
            // Configures the foreign-key constraint JPA would create during schema generation.
    @ForeignKey(name = "fk_order_user"))
    private UserEntity user;

    // Cascading persists new lines with the order. Orphan removal soft-deletes lines cleared during replacement.
    // Maps an association from one entity to a collection of related entities.
    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    // Specifies how JPA sorts the collection when it loads it.
    @OrderBy(OrderItemEntity.OrderItemColumns.ID + " ASC")
    private List<OrderItemEntity> items = new ArrayList<>();

    /**
     * Creates an order associated with the supplied user.
     *
     * @param user the user who placed the order
     */
    @Builder
    private OrderEntity(UserEntity user)
    {
        this.user = user;
    }
}
