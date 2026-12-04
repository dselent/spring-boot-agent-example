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

import java.math.BigDecimal;

/**
 * Represents a persisted product and its current catalog price.
 *
 * @author dselent
 */
@Entity
@Table(name = ProductEntity.PRODUCT_TABLE_NAME)
@SQLDelete(sql = "UPDATE " + ProductEntity.PRODUCT_TABLE_NAME
        + " SET " + CreatableEntity.CreatableColumns.DELETED + " = true"
        + " WHERE " + ProductEntity.ProductColumns.ID + " = ?"
        + " AND " + CreatableEntity.CreatableColumns.DELETED + " = false",
        verify = Expectation.RowCount.class)
@SQLRestriction(CreatableEntity.CreatableColumns.DELETED + " = false")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductEntity extends UpdatableEntity
{
    /** Table that stores catalog products. */
    public static final String PRODUCT_TABLE_NAME = "product";

    /** Column names declared by the product mapping. */
    public static final class ProductColumns
    {
        /** Primary key column. */
        public static final String ID = "id";

        /** Catalog display name column. */
        public static final String NAME = "name";

        /** Current catalog price column. */
        public static final String PRICE = "price";

        private ProductColumns()
        {
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ProductColumns.ID)
    private Long id;

    @Setter
    @Column(name = ProductColumns.NAME, nullable = false, length = 100)
    private String name;

    @Setter
    @Column(name = ProductColumns.PRICE, nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    /**
     * Creates a product entity with initial values.
     *
     * @param name  the catalog display name
     * @param price the catalog unit price
     */
    @Builder
    private ProductEntity(String name, BigDecimal price)
    {
        this.name = name;
        this.price = price;
    }
}
