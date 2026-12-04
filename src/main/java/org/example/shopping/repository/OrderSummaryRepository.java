package org.example.shopping.repository;


import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.example.shopping.config.sql.SqlQueryRegistry;
import org.example.shopping.domain.OrderSummaryDomain;
import org.example.shopping.extractor.OrderSummaryRowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import static org.example.shopping.constants.SqlQueryNameConstants.ORDER_SUMMARIES_QUERY;

/**
 * Runs the registered order-summary SQL query and maps its result rows.
 *
 * @author dselent
 */
// Registers this class as a Spring persistence component eligible for exception translation.
@Repository
@RequiredArgsConstructor
public class OrderSummaryRepository {
    private final NamedParameterJdbcTemplate jdbc;
    private final SqlQueryRegistry queries;
    private final OrderSummaryRowMapper rowMapper;

    /**
     * Runs the summary query with the user ID as a named JDBC parameter.
     *
     * @param userId the user ID used to filter orders
     * @return the summaries in ascending order ID, or an empty list
     */
    public List<OrderSummaryDomain> findByUserId(long userId) {
        return jdbc.query(queries.get(ORDER_SUMMARIES_QUERY), Map.of("userId", userId), rowMapper);
    }
}
