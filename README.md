# MediaShelf · 个人媒体收藏库

MediaShelf 是面向个人长期使用的书籍、电影、剧集与游戏统一收藏库。第一版为服务端渲染的单体 Web 应用，支持条目管理、类型专属详情、标签、进度、体验记录、创作者搜索、三种收藏视图、首页统计、JSON/CSV 备份与 Docker 本地运行；后续增强提供外部资料预填、离线粘贴自动填写、站内帮助、全站 Spotlight、昼夜主题、年度回顾、今日策展、收藏星图、主题展厅、典藏年轮、作品对照，以及集中整理未完进度的体验航程台。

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

### Windows 一键启动（推荐）

完成数据库准备并设置 `MYSQL_PASSWORD` 后，直接双击项目根目录的 `start.cmd`，或在 PowerShell 中执行：

```powershell
.\start.cmd
```

启动入口会检查 Java 与密码环境变量，确认本机 `127.0.0.1:3306` 是否可连接，并在需要时尝试启动已安装的 MySQL/MariaDB Windows 服务。随后它会使用仅对当前进程有效的本机连接配置启动 Spring Boot，并在应用就绪后打开 `http://127.0.0.1:8080/`。真实密码不会写入项目文件；在启动窗口按 `Ctrl+C` 可停止应用。

如果数据库服务需要管理员权限，入口会提示先以管理员身份启动该服务。若 8080 端口已经有可访问的 MediaShelf，入口会直接打开现有页面，不重复启动。

### 手动启动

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
- `GET /items`：收藏库（支持创作者关键词、类型/状态/标签、排序、分页及 `view=grid|list`）。
- `GET /items/new`、`POST /items`、`GET /items/{id}`、`GET /items/{id}/edit`、`POST /items/{id}`、`POST /items/{id}/delete`：条目管理。
- `POST /items/smart-fill`：M11 离线解析“字段名：内容”文本并回填新增表单；不直接保存条目。
- `POST /items/{id}/logs`、`POST /items/{id}/logs/{logId}/delete`：体验记录。
- `GET /tags` 及 `/tags/new`、`/tags/{id}/edit`、`/tags/{id}/delete`：标签管理。
- `GET /data`：数据管理（JSON/CSV 导出、备份导入）；`GET /data/export/json`、`GET /data/export/csv` 下载备份；`POST /data/import` 上传导入。
- `GET /metadata`：M10 外部资料入口。
- `GET /metadata/books`：Open Library 书籍资料搜索；`GET /metadata/series`：TVmaze 剧集资料搜索。候选结果只预填新增表单，需用户确认后保存。
- `GET /help`：面向站内操作的三步引导、自动填写格式、页面地图和常见问题。
- `GET /review`：M15 年度时光回廊；可用 `year` 参数切换年份，展示真实入藏/完成/记录摘要、月份节奏、类型分布、精选作品和合并时间线。
- `GET /chronicle`：M19 典藏年轮；汇总全部年份的入藏、完成和体验记录，提供年份章节、四媒体构成与最近 96 个可筛选事件节点。
- `GET /discover`：M16 今日策展；按日期和可选 `seed` 从现有收藏生成继续体验、久别重逢、待评分和随机书架，不调用外部服务，也不修改收藏。
- `GET /constellation`：M17 收藏星图；展示最近更新的最多 24 件作品，以共同标签和同媒体关系生成可筛选星图，并保留完整文字索引。
- `GET /exhibitions`：M18 主题展厅大厅；把全部既有标签组织为展厅卡片，展示去重作品数与标签连接数。
- `GET /exhibitions/{tagId}`：单个标签展厅；展示焦点作品、媒体构成、可筛选画廊和完整目录，不复制或修改收藏数据。
- `GET /compare?leftId=&rightId=`：M20 作品对照室；从现有收藏选择两件不同作品，查看公共刻度、类型专属档案及标签交集/差集，不创建对照副本。
- `GET /journeys`：M21 体验航程台；从进行中与已搁置作品生成页数、集数、游戏百分比和无刻度状态的只读航程视图，可按状态或媒体类型筛选。

## 项目结构

```text
src/main/java/com/betheone8/mediagamecollection
├── controller        # 页面控制器
├── domain            # 实体与枚举
├── repository        # Spring Data JPA 仓库
├── service           # 业务、统计、回顾、策展、关系图、作品对照与体验航程服务
├── metadata          # M10 可选外部资料查询
├── web/form          # 表单 DTO
└── web/error         # 统一异常处理
src/main/resources
├── db/migration      # Flyway 迁移脚本
├── templates         # Thymeleaf 页面
└── static            # 全站样式、渐进增强脚本、主题初始化与站点图标
docs/                 # 项目计划、状态、交接、验证等文档
Dockerfile            # 应用构建镜像
docker-compose.yml    # MySQL + 应用本地编排
.env.example          # 环境变量示例（真实 .env 不提交）
```

完整功能与备份说明见 `docs/USER_GUIDE.md`；日常操作优先使用站内“帮助”和页面内提示，无需先通读外部说明书。

需要把项目交给其他开发者、设计人员或大模型继续精修时，从 `docs/HANDOFF_GUIDE.md` 开始。该文档包含项目梗概、代码与用户数据的分离交付方式、固定阅读顺序、逐目录文件职责、首次核验命令、已知问题和可直接复制的接手提示词。

## 安全说明

- 数据库密码只通过 `MYSQL_PASSWORD` 环境变量注入。
- 禁止提交 `.env`、`application-local.properties`、`target/`、日志和 IDE 文件。
- 更多协作与交接规范见 `AGENTS.md` 和 `docs/HANDOFF_GUIDE.md`。
