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
- 腾讯云 COS SDK、ShardingSphere（已在启动类中排除，便于按需启用）

## 目录速览

- `src/main/java/com/qiushui/qiu01picturebackend/Qiu01PictureBackendApplication.java`：应用入口。
- `src/main/resources/application.yml`：核心配置（端口、上下文路径、登录态、接口文档等）。
- `src/main/resources/mapper/*.xml`：MyBatis-Plus 自定义映射。
- `src/main/resources/biz/spaceUserAuthConfig.json`：空间成员权限与角色配置。
- `src/sql/create_table.sql`：数据库初始化脚本。
- `src/main/resources/static/index.html`：示例静态页。

## 本地快速开始

1. 准备环境：JDK 8+、Maven、MySQL、Redis（会话存储）。
2. 初始化数据库：执行 `src/sql/create_table.sql`，并在 `application.yml` 中填写 MySQL 与 Redis 连接信息。
3. 配置外部服务：
   - 对象存储：在 `application.yml` 或环境变量中补充 COS `secretId/secretKey/bucket/region` 等信息。
   - AI 审核：提供 `aliYunAi.apikey` 等审核服务所需的密钥占位符。
4. 启动应用：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```
   默认地址 `http://localhost:8080/api`，API 文档位于 `http://localhost:8080/api/doc.html`。

## 测试说明

项目自带的 Spring Boot 启动类测试依赖外部配置（如 `aliYunAi.apikey`）。在未提供相关密钥时执行 `mvn test` 会启动失败；如需运行测试，请先在本地配置所需的环境变量或配置项。
