# Qiu Picture Backend

基于 Spring Boot 的图片管理与审核服务，支持图片上传、空间化管理、多角色权限、内容审核与对象存储能力，适合搭建个人或团队的图片资产平台。

## 功能亮点

- **用户与权限**：使用 Sa-Token + Redis 维持登录态，内置 `viewer / editor / admin` 角色与对应权限（见 `src/main/resources/biz/spaceUserAuthConfig.json`）。
- **图片管理**：记录图片元数据（尺寸、格式、标签、主色调等），支持原图、缩略图、多分类标签及逻辑删除。
- **空间与配额**：支持私有/团队空间、容量与数量配额控制，并为空间成员提供角色权限隔离。
- **审核流程**：预留 AI 审核能力（`reviewStatus`、`reviewMessage` 等字段），可接入阿里云等外部审核服务。
- **对象存储**：集成腾讯云 COS SDK，可将图片托管在云存储。
- **接口体验**：Knife4j 提供在线 API 文档，便于调试与对接。

## 技术栈

- Spring Boot 2.7.x、Spring MVC、Spring AOP
- MyBatis-Plus + MySQL（`src/sql/create_table.sql` 提供建表脚本）
- Redis（Spring Session 持久化登录态）+ Caffeine 本地缓存
- Sa-Token 权限认证、Knife4j OpenAPI 文档
- 腾讯云 COS SDK（可选，默认配置注释，可按需开启）
- ShardingSphere（默认在启动类中排除）
  - 启用方式：在 `Qiu01PictureBackendApplication` 上移除 `exclude = {ShardingSphereAutoConfiguration.class}`。
  - 注解示例：将 `@SpringBootApplication(exclude = {ShardingSphereAutoConfiguration.class})` 改为 `@SpringBootApplication`。
  - 配置方式：在 `application.yml` 中添加 `spring.shardingsphere.*` 的数据源与分片规则，示例参考官方文档：https://shardingsphere.apache.org/document/current/cn/user-manual/shardingsphere-jdbc/spring-boot-starter/
  - 最小示例（仅供参考）：
    ```yaml
    spring:
      shardingsphere:
        datasource:
          names: ds0
          ds0:
            type: com.zaxxer.hikari.HikariDataSource
            jdbc-url: jdbc:mysql://localhost:3306/qiu_picture
            username: <mysql-user>
            password: <mysql-password>
        rules:
          sharding:
            tables:
              picture:
                actual-data-nodes: ds0.picture
    ```

## 目录速览

- `src/main/java/com/qiushui/qiu01picturebackend/Qiu01PictureBackendApplication.java`：应用入口。
- `src/main/resources/application.yml`：核心配置（端口、上下文路径、登录态、接口文档等）。
- `src/main/resources/mapper/*.xml`：MyBatis-Plus 自定义映射。
- `src/main/resources/biz/spaceUserAuthConfig.json`：空间成员权限与角色配置。
- `src/sql/create_table.sql`：数据库初始化脚本。
- `src/main/resources/static/index.html`：示例静态页。

## 本地快速开始

1. 准备环境：JDK 8+、Maven、MySQL、Redis（会话存储）。
2. 初始化数据库：执行 `src/sql/create_table.sql`，并在 `application.yml` 中填写 MySQL 与 Redis 连接信息（示例）：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/qiu_picture?useUnicode=true&characterEncoding=utf-8&serverTimezone=UTC
       username: <mysql-user>
       password: <mysql-password>
     redis:
       host: localhost
       port: 6379
   ```
3. 配置外部服务：
   - 对象存储：在 `application.yml` 或环境变量中补充 COS `secretId/secretKey/bucket/region` 等信息。
   - AI 审核：在配置中补充 `aliYunAi.apikey`、`aliYunAi.task.create.url`、`aliYunAi.task.query.url` 等审核服务所需的实际密钥参数，可在 `application.yml` 中按以下形式填写（也可通过环境变量注入）：
     ```yaml
     aliYunAi:
       apikey: <your-key>
       task:
         create:
           url: <create-url>
         query:
           url: <query-url>
     ```
4. 启动应用：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```
   默认地址 `http://localhost:8080/api`，API 文档位于 `http://localhost:8080/api/doc.html`。

## 测试说明

测试注意事项：
- `Qiu01PictureBackendApplicationTests#contextLoads` 会启动完整应用上下文，并依赖 `aliYunAi.apikey` 及任务 URL 等外部配置；未提供密钥时执行 `mvn test` 会失败。
- 如需运行测试，请先在环境变量或 `application.yml` 中补充对应密钥。
- 暂无法提供外部依赖时，可使用 `-DskipTests` 跳过测试阶段。
