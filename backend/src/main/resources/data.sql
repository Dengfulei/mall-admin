INSERT IGNORE INTO categories (id, name, parent_id, level, sort_order, enabled, created_at, updated_at) VALUES
(1, '数码家电', NULL, 1, 1, 1, NOW(), NOW()),
(2, '手机通讯', 1, 2, 1, 1, NOW(), NOW()),
(3, '智能手机', 2, 3, 1, 1, NOW(), NOW()),
(4, '家居生活', NULL, 1, 2, 1, NOW(), NOW()),
(5, '厨房用品', 4, 2, 1, 1, NOW(), NOW()),
(6, '锅具', 5, 3, 1, 1, NOW(), NOW());

INSERT IGNORE INTO sys_users (id, username, password, real_name, role, enabled, created_at, updated_at) VALUES
(1, 'admin', '$2y$10$kzOADamwgfE7pX7lk2N1t.zG71fUFVkbvRxfZG4AQ9QwQ.fu1UkRG', '系统管理员', 'ADMIN', 1, NOW(), NOW()),
(2, 'operator', '$2y$10$kzOADamwgfE7pX7lk2N1t.zG71fUFVkbvRxfZG4AQ9QwQ.fu1UkRG', '运营专员', 'OPERATOR', 1, NOW(), NOW()),
(3, 'warehouse', '$2y$10$kzOADamwgfE7pX7lk2N1t.zG71fUFVkbvRxfZG4AQ9QwQ.fu1UkRG', '仓库管理员', 'WAREHOUSE', 1, NOW(), NOW());

INSERT IGNORE INTO goods (id, name, main_image, gallery_images, description, sale_price, market_price, stock, warning_stock, category_id, attributes, tags, publish_time, status, reject_reason, deleted, created_at, updated_at) VALUES
(1, '旗舰智能手机 X1', 'https://picsum.photos/200/200?1', '["https://picsum.photos/400/400?1","https://picsum.photos/400/400?2"]', '高性能旗舰手机', 3999.00, 4599.00, 88, 10, 3, '{"颜色":["黑色","白色"],"内存":["12G+256G","16G+512G"]}', '新品,热销', NOW(), 'ON_SALE', NULL, 0, NOW(), NOW()),
(2, '珐琅炒锅 Pro', 'https://picsum.photos/200/200?3', '["https://picsum.photos/400/400?3"]', '轻量化不粘锅', 299.00, 399.00, 9, 10, 6, '{"颜色":["奶油白","深空灰"]}', '低库存', NOW(), 'OFF_SALE', NULL, 0, NOW(), NOW());

INSERT IGNORE INTO buyers (id, name, phone, total_order_count, total_order_amount, last_order_time, created_at, updated_at) VALUES
(1, '张三', '13800138000', 1, 3999.00, NOW(), NOW(), NOW()),
(2, '李四', '13900139000', 1, 598.00, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), NOW());

INSERT IGNORE INTO orders (id, order_no, buyer_id, buyer_name, buyer_phone, address, items, goods_count, amount, payment_status, delivery_status, logistics_company, logistics_no, order_time, shipped_time, created_at, updated_at) VALUES
(1, 'DD202601010001', 1, '张三', '13800138000', '上海市浦东新区世纪大道100号', '[{"goodsName":"旗舰智能手机 X1","count":1,"price":3999.00}]', 1, 3999.00, 'PAID', 'PENDING', NULL, NULL, NOW(), NULL, NOW(), NOW()),
(2, 'DD202601010002', 2, '李四', '13900139000', '北京市海淀区中关村1号', '[{"goodsName":"珐琅炒锅 Pro","count":2,"price":299.00}]', 2, 598.00, 'PAID', 'SHIPPED', '顺丰', 'SF123456789', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), NOW());

INSERT IGNORE INTO order_items (id, order_id, goods_id, goods_name, quantity, price, line_amount, created_at, updated_at) VALUES
(1, 1, 1, '旗舰智能手机 X1', 1, 3999.00, 3999.00, NOW(), NOW()),
(2, 2, 2, '珐琅炒锅 Pro', 2, 299.00, 598.00, NOW(), NOW());

INSERT INTO buyers (name, phone, total_order_count, total_order_amount, last_order_time, created_at, updated_at)
SELECT DISTINCT o.buyer_name, o.buyer_phone, 0, 0.00, NULL, NOW(), NOW()
FROM orders o
LEFT JOIN buyers b ON b.phone = o.buyer_phone
WHERE b.id IS NULL;

UPDATE orders o
JOIN buyers b ON b.phone = o.buyer_phone
SET o.buyer_id = b.id
WHERE o.buyer_id IS NULL;

UPDATE buyers b
LEFT JOIN (
    SELECT
        buyer_id,
        COUNT(*) AS total_order_count,
        COALESCE(SUM(amount), 0) AS total_order_amount,
        MAX(order_time) AS last_order_time
    FROM orders
    WHERE buyer_id IS NOT NULL
    GROUP BY buyer_id
) s ON s.buyer_id = b.id
SET b.total_order_count = COALESCE(s.total_order_count, 0),
    b.total_order_amount = COALESCE(s.total_order_amount, 0),
    b.last_order_time = s.last_order_time,
    b.updated_at = NOW();

INSERT INTO order_items (order_id, goods_id, goods_name, quantity, price, line_amount, created_at, updated_at)
SELECT
    o.id,
    g.id,
    jt.goods_name,
    jt.quantity,
    jt.price,
    jt.quantity * jt.price,
    NOW(),
    NOW()
FROM orders o
JOIN JSON_TABLE(
    o.items,
    '$[*]' COLUMNS (
        goods_name VARCHAR(128) PATH '$.goodsName',
        quantity INT PATH '$.count',
        price DECIMAL(10,2) PATH '$.price'
    )
) jt
LEFT JOIN goods g ON g.name = (jt.goods_name COLLATE utf8mb4_unicode_ci)
LEFT JOIN order_items oi
    ON oi.order_id = o.id
   AND oi.goods_name = (jt.goods_name COLLATE utf8mb4_unicode_ci)
   AND oi.price = jt.price
   AND oi.quantity = jt.quantity
WHERE o.items IS NOT NULL
  AND o.items <> ''
  AND oi.id IS NULL;

INSERT IGNORE INTO system_configs (id, config_key, config_value, description, created_at, updated_at) VALUES
(1, 'site_name', '商品后台管理系统', '站点名称', NOW(), NOW()),
(2, 'stock_warning_threshold', '10', '库存预警阈值', NOW(), NOW()),
(3, 'order_auto_cancel_minutes', '30', '订单自动取消时间', NOW(), NOW());
