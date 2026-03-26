# 商品后台管理系统数据库设计文档

## 1. 设计目标

数据库基于 MySQL 8 设计，满足商品、订单、后台用户、系统配置、操作日志和统计分析的核心场景。当前版本偏向后台管理，优先保证结构清晰、可维护和后续扩展性。

## 2. 表结构概览

| 表名 | 说明 |
| --- | --- |
| `categories` | 商品分类，支持三级结构 |
| `goods` | 商品主表 |
| `orders` | 订单主表 |
| `sys_users` | 后台用户表 |
| `operation_logs` | 操作日志表 |
| `system_configs` | 系统配置表 |

## 3. 核心表设计

### 3.1 `categories`

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, AI | 分类 ID |
| `name` | VARCHAR(64) | NOT NULL | 分类名称 |
| `parent_id` | BIGINT | NULL | 父分类 ID |
| `level` | INT | NOT NULL | 分类层级，1-3 |
| `sort_order` | INT | NOT NULL | 排序值 |
| `enabled` | TINYINT(1) | NOT NULL | 是否启用 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

说明：
- 用 `parent_id + level` 维护树形结构，适合后台检索和维护。
- 删除前需校验子分类与商品引用关系。

### 3.2 `goods`

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, AI | 商品 ID |
| `name` | VARCHAR(128) | NOT NULL | 商品名称 |
| `main_image` | VARCHAR(255) | NOT NULL | 主图地址 |
| `gallery_images` | LONGTEXT | NULL | 图册 JSON |
| `description` | LONGTEXT | NULL | 商品描述 |
| `sale_price` | DECIMAL(10,2) | NOT NULL | 销售价 |
| `market_price` | DECIMAL(10,2) | NULL | 市场价 |
| `stock` | INT | NOT NULL | 库存 |
| `warning_stock` | INT | NOT NULL | 预警库存 |
| `category_id` | BIGINT | NOT NULL | 分类 ID |
| `attributes` | LONGTEXT | NULL | 属性 JSON |
| `tags` | VARCHAR(255) | NULL | 商品标签 |
| `publish_time` | DATETIME | NULL | 上架时间 |
| `status` | VARCHAR(32) | NOT NULL | 商品状态 |
| `reject_reason` | VARCHAR(255) | NULL | 驳回原因 |
| `deleted` | TINYINT(1) | NOT NULL | 逻辑删除 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

建议索引：
- `idx_goods_category_id(category_id)`
- `idx_goods_status(status)`
- `idx_goods_created_at(created_at)`
- `idx_goods_deleted_status(deleted, status)`

### 3.3 `orders`

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, AI | 订单 ID |
| `order_no` | VARCHAR(64) | UNIQUE | 订单号 |
| `buyer_name` | VARCHAR(64) | NOT NULL | 买家姓名 |
| `buyer_phone` | VARCHAR(32) | NOT NULL | 买家手机号 |
| `address` | VARCHAR(255) | NOT NULL | 收货地址 |
| `items` | LONGTEXT | NULL | 商品明细 JSON |
| `goods_count` | INT | NOT NULL | 商品总数 |
| `amount` | DECIMAL(10,2) | NOT NULL | 订单金额 |
| `payment_status` | VARCHAR(32) | NOT NULL | 支付状态 |
| `delivery_status` | VARCHAR(32) | NOT NULL | 发货状态 |
| `logistics_company` | VARCHAR(64) | NULL | 物流公司 |
| `logistics_no` | VARCHAR(64) | NULL | 物流单号 |
| `order_time` | DATETIME | NULL | 下单时间 |
| `shipped_time` | DATETIME | NULL | 发货时间 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

建议索引：
- `uk_orders_order_no(order_no)`
- `idx_orders_order_time(order_time)`
- `idx_orders_delivery_status(delivery_status)`
- `idx_orders_payment_status(payment_status)`

### 3.4 `sys_users`

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, AI | 用户 ID |
| `username` | VARCHAR(64) | UNIQUE | 登录名 |
| `password` | VARCHAR(128) | NOT NULL | BCrypt 密码 |
| `real_name` | VARCHAR(64) | NOT NULL | 真实姓名 |
| `role` | VARCHAR(32) | NOT NULL | 角色类型 |
| `enabled` | TINYINT(1) | NOT NULL | 是否启用 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

说明：
- 当前版本通过 `role -> permission` 的代码映射实现 RBAC。
- 若后续要支持可配置权限，可新增 `sys_roles`、`sys_permissions`、`sys_role_permissions`、`sys_user_roles`。

### 3.5 `operation_logs`

用于记录登录、商品操作、订单发货、系统配置变更等关键事件，便于审计与问题追踪。

### 3.6 `system_configs`

用于维护站点名称、库存阈值、订单自动取消时间等全局配置。

## 4. 关系说明

- `goods.category_id -> categories.id`
- 商品删除采用逻辑删除，不直接物理删除数据
- 订单商品明细当前以 JSON 保存，便于快速演示；生产环境建议拆出 `order_items`

## 5. 生产化扩展建议

建议新增以下表：

| 表名 | 说明 |
| --- | --- |
| `goods_sku` | SKU 明细，支持颜色、尺码、库存维度 |
| `goods_stock_log` | 库存流水 |
| `order_items` | 订单商品明细拆表 |
| `file_records` | 文件上传记录 |
| `sys_roles` / `sys_permissions` | 可配置 RBAC |
| `login_logs` | 登录日志独立存储 |
