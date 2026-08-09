# MediaShelf · 个人媒体收藏库

MediaShelf 是面向个人长期使用的书籍、电影、剧集与游戏统一收藏库。第一版为服务端渲染的单体 Web 应用，支持条目管理、类型专属详情、标签、进度、体验记录、搜索筛选分页、首页统计、JSON/CSV 备份与 Docker 本地运行。

## 技术栈

- Java 21
- Spring Boot 4.1.0（Spring MVC、Thymeleaf、Spring Data JPA、Validation）
- MySQL 8.4
- Flyway（数据库迁移）
- Apache Commons CSV（导入导出）
- Maven Wrapper、JUnit / Spring Boot Test

## 环境要求

- JDK 21
- MySQL 8.4（本机 `127.0.0.1:3306`）
- 环境变量 `MYSQL_PASSWORD`（数据库 root 密码，不写入仓库）

## 数据库准备

首次使用前创建两个数据库（开发库与独立测试库）：

```sql
CREATE DATABASE IF NOT EXISTS media_game_collection
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS media_game_collection_test
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

表结构由 Flyway 从 `src/main/resources/db/migration` 自动创建：

- `V1__create_collection_items.sql`：收藏条目公共表。
- `V2__create_type_details.sql`：书籍/影视/游戏专属详情表（含进度列）。
- `V3__create_tags_and_experience.sql`：标签、条目标签关联和体验记录表。

所有建表语句使用 `CREATE TABLE IF NOT EXISTS`，因此对已有开发库安全；`spring.flyway.baseline-on-migrate=true` 会让已有非空库自动建立基线（`flyway_schema_history`），空库则直接从 V1 开始迁移。`ddl-auto=validate` 只校验结构，不再由 Hibernate 自动改表；后续结构变化必须新增 V4+ 迁移脚本。

## 运行

```powershell
$env:MYSQL_PASSWORD='你的数据库密码'
.\mvnw.cmd spring-boot:run
```

或打包后运行：

```powershell
.\mvnw.cmd package
java -jar target\media-game-collection-0.0.1-SNAPSHOT.jar
```

访问 `http://127.0.0.1:8080/`。

如果本机 MySQL 报 `Public Key Retrieval is not allowed`（见 `docs/KNOWN_ISSUES.md` KI-005），可仅在当前 PowerShell 进程对 `127.0.0.1` 覆盖连接 URL：

```powershell
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
```

不要把该临时 URL 写入公共或远程数据库配置。

## Docker 运行（可选）

需要已安装 Docker 与 Docker Compose。先准备环境变量文件：

```powershell
Copy-Item .env.example .env
# 编辑 .env，把 MYSQL_PASSWORD 改成实际数据库密码
```

然后构建并启动（首次会自动下载 MySQL 8.4 与应用构建镜像）：

```powershell
docker compose up --build
```

访问 `http://127.0.0.1:8080/`。MySQL 数据保存在 Docker 卷 `mysql_data` 中：

- `docker compose down`：停止服务，保留数据。
- `docker compose down -v`：停止并删除卷数据，无法恢复，仅在确认不需要时使用。

应用内的 Flyway 会在 MySQL 首次启动后自动创建完整表结构；数据库密码只通过 `.env` 注入容器，`.env` 不会提交到 Git。

## 测试

自动测试使用独立的 `media_game_collection_test` 数据库（`src/test/resources/application-test.properties`），Flyway 会在空测试库上从零迁移；建议使用 `clean test` 避免 `target/` 残留旧资源：

```powershell
$env:MYSQL_PASSWORD='你的数据库密码'
.\mvnw.cmd clean test
.\mvnw.cmd package
```

如遇 KI-005 公钥检索差异，同样可用进程级 `SPRING_DATASOURCE_URL` 覆盖测试库地址（仅限 `127.0.0.1`）。

## 主要页面

- `GET /`：首页与收藏概览统计。
- `GET /items`：收藏库（支持 `keyword`、`mediaType`、`collectionStatus`、`tagId`、`sort`、`page`）。
- `GET /items/new`、`POST /items`、`GET /items/{id}`、`GET /items/{id}/edit`、`POST /items/{id}`、`POST /items/{id}/delete`：条目管理。
- `POST /items/{id}/logs`、`POST /items/{id}/logs/{logId}/delete`：体验记录。
- `GET /tags` 及 `/tags/new`、`/tags/{id}/edit`、`/tags/{id}/delete`：标签管理。
- `GET /data`：数据管理（JSON/CSV 导出、备份导入）；`GET /data/export/json`、`GET /data/export/csv` 下载备份；`POST /data/import` 上传导入。

## 项目结构

```text
src/main/java/com/betheone8/mediagamecollection
├── controller        # 页面控制器
├── domain            # 实体与枚举
├── repository        # Spring Data JPA 仓库
├── service           # 业务与统计服务
├── web/form          # 表单 DTO
└── web/error         # 统一异常处理
src/main/resources
├── db/migration      # Flyway 迁移脚本
├── templates         # Thymeleaf 页面
└── static/css        # 样式
docs/                 # 项目计划、状态、交接、验证等文档
Dockerfile            # 应用构建镜像
docker-compose.yml    # MySQL + 应用本地编排
.env.example          # 环境变量示例（真实 .env 不提交）
```

完整功能与备份说明见 `docs/USER_GUIDE.md`。

## 安全说明

- 数据库密码只通过 `MYSQL_PASSWORD` 环境变量注入。
- 禁止提交 `.env`、`application-local.properties`、`target/`、日志和 IDE 文件。
- 更多协作与交接规范见 `AGENTS.md` 和 `docs/HANDOFF_GUIDE.md`。
