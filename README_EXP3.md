# Spring Cloud 实验三说明

## 项目结构

- `EurekaService_18000`：服务注册中心，端口 `18000`
- `UserService14100`：服务提供者实例 1，端口 `14100`
- `UserService14101`：服务提供者实例 2，端口 `14101`
- `UserService14102`：服务提供者实例 3，端口 `14102`
- `CartService14400`：服务消费者，端口 `14400`
- `ServiceEntity`：共享实体类

父工程使用：

- Spring Cloud `2025.1.1`
- Spring Boot `4.0.3`
- Java `21`

## 启动顺序

```powershell
mvn -pl EurekaService_18000 spring-boot:run
mvn -pl UserService14100 spring-boot:run
mvn -pl UserService14101 spring-boot:run
mvn -pl UserService14102 spring-boot:run
mvn -pl CartService14400 spring-boot:run
```

Eureka 控制台：

```text
http://localhost:18000/
```

## RestTemplate 调用展示

服务消费者通过 `@LoadBalanced RestTemplate` 按服务名 `user-service` 调用服务提供者。

```powershell
curl http://localhost:14400/cart/rest-template/get/1
curl -X POST http://localhost:14400/cart/rest-template/post -H "Content-Type: application/json" -d "{\"userId\":2,\"userName\":\"rest-user\",\"userPassword\":\"123456\"}"
curl -X PUT http://localhost:14400/cart/rest-template/put/2 -H "Content-Type: application/json" -d "{\"userName\":\"rest-user-updated\",\"userPassword\":\"654321\"}"
curl -X DELETE http://localhost:14400/cart/rest-template/delete/2
```

浏览器可直接访问综合演示接口：

```text
http://localhost:14400/cart/rest-template/demo/10
```

## OpenFeign 调用展示

服务消费者已导入 `spring-cloud-starter-openfeign`，主启动类已添加 `@EnableFeignClients`，并创建了 `UserClient` 接口调用 `user-service`。

```powershell
curl http://localhost:14400/cart/feign/get/1
curl -X POST http://localhost:14400/cart/feign/post -H "Content-Type: application/json" -d "{\"userId\":3,\"userName\":\"feign-user\",\"userPassword\":\"123456\"}"
curl -X PUT http://localhost:14400/cart/feign/put/3 -H "Content-Type: application/json" -d "{\"userName\":\"feign-user-updated\",\"userPassword\":\"654321\"}"
curl -X DELETE http://localhost:14400/cart/feign/delete/3
```

浏览器可直接访问综合演示接口：

```text
http://localhost:14400/cart/feign/demo/20
```

## 负载均衡展示

默认策略为 Spring Cloud LoadBalancer 的轮询策略：

```text
http://localhost:14400/cart/loadbalancer/rest-template/9
http://localhost:14400/cart/loadbalancer/feign/9
```

返回结果中的 `userName` 和 `userPassword` 会显示 `14100`、`14101`、`14102` 等端口信息。轮询策略下，端口会按实例顺序循环出现。

切换为随机策略：

```powershell
mvn -pl CartService14400 spring-boot:run -Dspring-boot.run.profiles=random
```

再次访问：

```text
http://localhost:14400/cart/loadbalancer/rest-template/9
http://localhost:14400/cart/loadbalancer/feign/9
```

随机策略下，同一批调用的端口分布不再固定按顺序循环。

## RestTemplate 与 OpenFeign 对比

相同点：

- 都能完成服务消费者到服务提供者之间的 HTTP RESTful 调用。
- 都可以结合 Eureka 服务发现和 Spring Cloud LoadBalancer 按服务名调用集群实例。
- 都支持 GET、POST、PUT、DELETE 等常见 HTTP 方法。

不同点：

- RestTemplate 是模板式客户端，需要手动拼接 URL、HTTP 方法、请求体和响应类型。
- OpenFeign 是声明式客户端，只需要定义接口和 Spring MVC 注解，调用时像调用本地方法。
- RestTemplate 更直接，适合简单或临时调用；OpenFeign 更适合微服务之间稳定接口的长期维护。

OpenFeign 的主要优势：

- 代码更简洁，可读性更强。
- 接口定义集中，便于统一维护服务契约。
- 与 Eureka、LoadBalancer、Spring MVC 注解集成自然。
- 调用方业务代码更少关注 HTTP 细节，更接近面向接口编程。

## GitHub/Gitee 地址

实验报告中填写上传后的个人仓库地址，例如：

```text
https://github.com/你的用户名/你的仓库名
```
