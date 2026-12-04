package org.example.shopping.extractor;


import java.sql.ResultSet;
import java.sql.SQLException;

import org.example.shopping.domain.OrderSummaryDomain;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/**
 * Maps SQL order-summary rows to domain projections.
 *
 * @author dselent
 */
@Component
public class OrderSummaryRowMapper implements RowMapper<OrderSummaryDomain>
{
    /**
     * Reads an order summary from the current result row.
     *
     * @param row       the result set positioned at the current row
     * @param rowNumber the zero-based row number
     * @return the mapped summary
     * @throws SQLException if a result column cannot be read
     */
    @Override
    public OrderSummaryDomain mapRow(ResultSet row, int rowNumber) throws SQLException
    {
        return OrderSummaryDomain.builder()
                .id(row.getLong("PURCHASE_ORDER_ID"))
                .userId(row.getLong("PURCHASE_ORDER_USER_ID"))
                .itemCount(row.getLong("ITEM_COUNT"))
                .total(row.getBigDecimal("TOTAL"))
                .build();
    }
}
