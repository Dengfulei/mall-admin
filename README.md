# 商品后台管理系统

基于 `Spring Boot + MySQL + Vue 3 + Element Plus` 的前后端分离后台管理项目，覆盖以下核心模块：

- 登录鉴权
- 细粒度 RBAC 权限点
- 商品管理
- 商品分类管理
- 订单管理
- 后台用户管理
- 系统配置与操作日志
- 数据统计看板
- 本地图片上传
- Docker 一键部署

## 目录结构

```text
mall-admin/
├── backend   # Spring Boot 后端
├── frontend  # Vue 3 前端
└── README.md
```

## 后端启动

1. 创建数据库：`mall_admin`
2. 修改后端配置文件 [application.yml](/Users/dengfulei/Desktop/java/mall-admin/backend/src/main/resources/application.yml)
3. 在后端目录执行：

```bash
mvn spring-boot:run
```

默认端口：`8080`

默认账号：

- 用户名：`admin`
- 密码：`admin123`

默认角色权限：

- `ADMIN`：全部权限
- `PRODUCT_MANAGER`：商品、分类、上传、看板、部分订单查看
- `OPERATOR`：审核、上下架、看板、日志与配置查看
- `WAREHOUSE`：订单查看与发货

## 前端启动

在前端目录执行：

```bash
npm install
npm run dev
```

默认端口：`5173`

## Docker 启动

在项目根目录执行：

```bash
docker compose up --build
```

启动后访问：

- 前端：[http://localhost](http://localhost)
- 后端：[http://localhost:8080](http://localhost:8080)

## 项目文档

- [数据库设计文档](/Users/dengfulei/Desktop/java/mall-admin/docs/database-design.md)
- [接口文档](/Users/dengfulei/Desktop/java/mall-admin/docs/api-document.md)
- [测试用例](/Users/dengfulei/Desktop/java/mall-admin/docs/test-cases.md)

## 已实现接口

- `POST /api/auth/login`
- `GET/POST/PUT/DELETE /api/goods`
- `POST /api/goods/{id}/review`
- `POST /api/goods/{id}/toggle-status`
- `GET/POST/PUT/DELETE /api/categories`
- `GET /api/orders`
- `GET /api/orders/{id}`
- `POST /api/orders/{id}/ship`
- `GET/POST/PUT /api/users`
- `POST /api/users/{id}/toggle-enabled`
- `GET /api/dashboard/overview`
- `GET/POST /api/system/configs`
- `GET /api/system/logs`
- `POST /api/files/upload`

## 后续建议

- 接入真实图片上传和对象存储
- 增加订单取消、地址修改、库存流水等能力
- 引入 SKU、订单明细、库存流水等更细的业务模型
