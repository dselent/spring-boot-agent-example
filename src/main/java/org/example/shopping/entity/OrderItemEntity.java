package org.example.shopping.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.jdbc.Expectation;

import java.math.BigDecimal;

/**
 * Represents a persisted order line with its quantity and captured catalog price.
 *
 * @author dselent
 */
@Entity
@Table(name = OrderItemEntity.ORDER_ITEM_TABLE_NAME)
@SQLDelete(sql = "UPDATE " + OrderItemEntity.ORDER_ITEM_TABLE_NAME
        + " SET " + CreatableEntity.CreatableColumns.DELETED + " = true"
        + " WHERE " + OrderItemEntity.OrderItemColumns.ID + " = ?"
        + " AND " + CreatableEntity.CreatableColumns.DELETED + " = false",
        verify = Expectation.RowCount.class)
@SQLRestriction(CreatableEntity.CreatableColumns.DELETED + " = false")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItemEntity extends CreatableEntity
{
    /** Table that stores purchase order lines. */
    public static final String ORDER_ITEM_TABLE_NAME = "order_item";

    /** Column names declared by the order item mapping. */
    public static final class OrderItemColumns
    {
        /** Primary key column. */
        public static final String ID = "id";

        /** Foreign key column identifying the order. */
        public static final String ORDER_ID = "order_id";

        /** Foreign key column identifying the product. */
        public static final String PRODUCT_ID = "product_id";

        /** Ordered quantity column. */
        public static final String QUANTITY = "quantity";

        /** Captured unit price column. */
        public static final String UNIT_PRICE = "unit_price";

        private OrderItemColumns()
        {
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = OrderItemColumns.ID)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = OrderItemColumns.ORDER_ID, nullable = false, foreignKey = @ForeignKey(name = "fk_item_order"))
    private OrderEntity order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = OrderItemColumns.PRODUCT_ID, nullable = false, foreignKey = @ForeignKey(name = "fk_item_product"))
    private ProductEntity product;

    @Column(name = OrderItemColumns.QUANTITY, nullable = false)
    private int quantity;

    @Column(name = OrderItemColumns.UNIT_PRICE, nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Builder
    private OrderItemEntity(OrderEntity order, ProductEntity product, int quantity, BigDecimal unitPrice)
    {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
}
