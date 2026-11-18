# 商品后台管理系统接口文档

## 1. 基础说明

- Base URL: `/api`
- 认证方式：`Authorization: Bearer <token>`
- 返回结构：

```json
{
  "success": true,
  "message": "OK",
  "data": {}
}
```

## 2. 认证接口

### 2.1 登录

- `POST /auth/login`

请求：

```json
{
  "username": "admin",
  "password": "admin123"
}
```

响应：

```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "jwt-token",
    "userId": 1,
    "username": "admin",
    "realName": "系统管理员",
    "role": "ADMIN",
    "permissions": ["GOODS_VIEW", "USER_MANAGE"]
  }
}
```

## 3. 商品接口

### 3.1 商品分页查询

- `GET /goods`

参数：

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `keyword` | string | 商品名称模糊搜索 |
| `categoryId` | long | 分类 ID |
| `status` | string | 商品状态 |
| `page` | int | 页码，默认 1 |
| `size` | int | 每页条数，默认 10 |
| `sortBy` | string | 排序字段，如 `createdAt`、`salePrice`、`stock` |
| `sortDirection` | string | `asc` 或 `desc` |

### 3.2 新增商品

- `POST /goods`
- 权限：`GOODS_CREATE`

### 3.3 编辑商品

- `PUT /goods/{id}`
- 权限：`GOODS_EDIT`

### 3.4 删除商品

- `DELETE /goods/{id}`
- 权限：`GOODS_DELETE`

### 3.5 审核商品

- `POST /goods/{id}/review`
- 权限：`GOODS_REVIEW`

请求：

```json
{
  "approved": false,
  "rejectReason": "商品描述不完整"
}
```

### 3.6 上下架

- `POST /goods/{id}/toggle-status`
- 权限：`GOODS_PUBLISH`

## 4. 分类接口

- `GET /categories`，权限：`CATEGORY_VIEW`
- `POST /categories`，权限：`CATEGORY_MANAGE`
- `PUT /categories/{id}`，权限：`CATEGORY_MANAGE`
- `DELETE /categories/{id}`，权限：`CATEGORY_MANAGE`

## 5. 订单接口

### 5.1 订单列表

- `GET /orders`
- 权限：`ORDER_VIEW`

参数支持：
- `orderNo`
- `paymentStatus`
- `deliveryStatus`
- `page`
- `size`
- `sortBy`
- `sortDirection`

### 5.2 订单详情

- `GET /orders/{id}`
- 权限：`ORDER_DETAIL`

### 5.3 发货

- `POST /orders/{id}/ship`
- 权限：`ORDER_SHIP`

请求：

```json
{
  "logisticsCompany": "顺丰",
  "logisticsNo": "SF123456789"
}
```

## 6. 用户接口

- `GET /users`，权限：`USER_VIEW`
- `POST /users`，权限：`USER_MANAGE`
- `PUT /users/{id}`，权限：`USER_MANAGE`
- `POST /users/{id}/toggle-enabled`，权限：`USER_MANAGE`

## 7. 系统接口

- `GET /dashboard/overview`，权限：`DASHBOARD_VIEW`
- `GET /system/configs`，权限：`SYSTEM_CONFIG_VIEW`
- `POST /system/configs`，权限：`SYSTEM_CONFIG_EDIT`
- `GET /system/logs`，权限：`LOG_VIEW`
- `GET /system/profile`，返回系统信息和当前权限集

## 8. 文件接口

### 8.1 图片上传

- `POST /files/upload`
- 权限：`FILE_UPLOAD`
- Content-Type: `multipart/form-data`

表单字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `file` | file | 单张图片，支持 JPG、JPEG、PNG、WebP、GIF，最大 5 MB |

本地调用示例（`TOKEN` 为登录接口返回的令牌）：

```bash
curl -X POST 'http://localhost:8080/api/files/upload' \
  -H "Authorization: Bearer $TOKEN" \
  -F 'file=@./product.png'
```

上传成功后，在同一站点用 `GET` 请求 `data.url` 即可读取图片。缺少 `file` 字段时返回 HTTP 400，文件超过大小限制时返回 HTTP 413。

响应：

```json
{
  "success": true,
  "message": "OK",
  "data": {
    "url": "/uploads/2026-03-20/uuid.png"
  }
}
```
