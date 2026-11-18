# Spring Boot 接口 A 转发到接口 B

接口 A 和接口 B 都在同一个 Spring Boot 应用里。访问 `GET /api/demo/forward/a?id=7` 时，A 返回 `forward:/api/demo/forward/b`，Spring 把当前请求交给 B。B 读到原请求里的 `id=7`，把 `{"from":"B","id":7}` 返回给浏览器。浏览器地址仍然是 A。

`@Controller` 让 Spring 解析 A 返回的 `forward:` 指令，B 上的 `@ResponseBody` 让 Spring 把 B 的结果写入 HTTP 响应体。[查看代码](../backend/src/main/java/com/example/malladmin/controller/ForwardDemoController.java)

打开本地预览时，可以直接访问接口 A。运行完整商城后端时，在 Postman 登录后，从登录响应的 `data.token` 复制 Token。在接口 A 请求的 Authorization 设置里选 Bearer Token，填入 Token 后发送请求。[接口 A](http://localhost:8080/api/demo/forward/a?id=7)

把 A 地址里的 `id=7` 改成 `id=12`，B 返回的 `id` 也会变成 `12`。直接访问 B 会得到同样的 JSON。[接口 B](http://localhost:8080/api/demo/forward/b?id=7)
