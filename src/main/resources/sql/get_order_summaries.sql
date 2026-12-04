SELECT po.id AS "PURCHASE_ORDER_ID",
       po.user_id AS "PURCHASE_ORDER_USER_ID",
       COUNT(oi.id) AS "ITEM_COUNT",
       COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS "TOTAL"
FROM ${app.sql.schema.shopping}.purchase_order po
LEFT JOIN ${app.sql.schema.shopping}.order_item oi ON oi.order_id = po.id AND oi.deleted = false
WHERE po.user_id = :userId AND po.deleted = false
GROUP BY po.id, po.user_id
ORDER BY po.id
