SELECT 
    c.id,
    c.name,
    SUM(
        CASE 
            WHEN t.transaction_type = 'CREDIT' THEN t.amount
            ELSE -t.amount
        END
    ) AS balance
FROM customers c
LEFT JOIN transactions t ON t.customer_id = c.id
WHERE c.shop_id = :shop_id
GROUP BY c.id, c.name;
