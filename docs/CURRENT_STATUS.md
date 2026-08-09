# 当前状态

- 最后更新时间：2026-08-09
- 当前分支：`main`
- 最近同步基线：M9 提交创建前，本地与 `origin/main` 均为 `ba09940e65c19f6cf35576ca99c8978e1454af68`
- 同步状态：M9 提交 `608aa0cf497c0f451261a55d78cd3956b2e711f6` 已本地创建；推送因 GitHub 连接失败暂未完成，`origin/main` 仍为 `ba09940`（见 KI-004）
- 当前里程碑：M9 数据管理与发布准备（完成并验证；已提交，推送待网络恢复）
- 当前子任务：M0 至 M9 全部完成；剩余最终人工验收与可选外部验证

## 工作区

本轮 M9 功能提交包含 JSON/CSV 导入导出、数据管理页、Docker 配置、使用说明与本文档；提交后应为干净工作区。本文件无法在同一提交内记录自身 Commit ID，恢复时必须以 `git status`、`git log` 和远程引用校准准确 HEAD。

## 最近完成

- M0 基础工程、MySQL 环境变量配置、测试首页和协作规范已完成并推送。
- M1 的 `MediaType`、`CollectionStatus`、`CollectionItem`、Repository 和事务回滚持久化测试已完成。
- M1 提交 `74d8579 feat: add collection item persistence model` 已推送到 `origin/main`。
- 产品设计与断点恢复文档已通过验证，并提交为 `99b0a66 docs: define product design and recovery workflow`。
- GitHub 连接中断检查点 `b28eee9 docs: record GitHub connectivity checkpoint` 与其前置文档提交均已正常快进推送至 `origin/main`。
- M2 已完成 Service、Form DTO、Controller、响应式 Thymeleaf CRUD 页面、中文枚举显示及分层测试。
- M2 功能提交 `52045d5` 已创建；正常推送多次因 GitHub DNS/443 连接失败而未完成，没有发生认证失败、远程冲突、合并或强推。
- 2026-08-09 网络恢复后，`52045d5` 与 `925e84d` 已正常快进推送到 `origin/main`。
- 新增跨平台交接指南，明确文档读取顺序、核验命令、代码入口、验证基线、M3 边界和里程碑交接要求。
- M3 已完成：引入 `spring-boot-starter-validation`，为 `CollectionItemForm` 添加标题、枚举、长度、URL、评分和完成/开始日期跨字段规则。
- Controller 使用 `@Valid` 与 `BindingResult`，校验失败时保留输入并重渲染表单；表单顶部汇总全部错误。
- 新增统一异常处理和 400/404/500 友好错误页；服务层对日期范围增加防御性复核。
- M3 新增 5 个表单校验测试、4 个 Controller 错误回显/错误页测试和 2 个 Service 日期规则测试。
- M4 已完成：Repository 支持 `JpaSpecificationExecutor` 动态组合查询，Service 提供关键词、类型、状态、排序和分页的 `search` 方法。
- 收藏列表页新增关键词搜索、类型/状态筛选、排序选择、分页导航和查询条件保留。
- 无匹配结果时显示“没有找到匹配的收藏”和清除条件入口；非法枚举或页码返回 400 友好页而不是 500。
- M4 新增 3 个 Repository 查询测试、2 个 Service 分页测试和 4 个 Controller 搜索/非法参数测试。
- M5 已完成：新增 `BookDetail`、`ScreenDetail`、`GameDetail`，与 `CollectionItem` 建立一对一关联，级联保存并在类型切换时孤儿删除旧详情。
- 表单新增类型专属面板，根据媒体类型动态显示书籍/影视/游戏字段；详情页按类型展示专属信息。
- 服务层按媒体类型应用对应详情并清除无关详情；全部字段留空时不创建详情记录。
- 新增三张详情表的迁移准备 SQL（`src/main/resources/db/migration/V5__add_type_detail_tables.sql`），Flyway 收敛仍按计划在 M8 完成。
- M5 新增 1 个 Repository 级联/孤儿删除测试、5 个 Service 类型详情测试、3 个 Controller 详情/表单测试和 1 个表单数字校验测试。
- M6 已完成：`Tag` 实体与 `CollectionItem` 多对多关联，标签管理（新建、编辑、删除、重名校验），条目表单可勾选标签。
- 收藏库列表支持按标签筛选，翻页保留标签条件；详情页展示标签。
- `ExperienceLog` 体验记录时间线：详情页可添加、删除记录，删除条目时级联清理。
- 进度字段与规则：书籍当前页数 ≤ 总页数、剧集当前集数 ≤ 总集数、游戏进度 0–100%，表单与服务层双重校验。
- 新增 V6 迁移准备 SQL（标签、关联表、体验记录表、进度列）；`getById` 使用 EntityGraph 显式抓取标签与体验记录，避免懒加载异常。
- M6 新增 Repository 标签/日志级联测试 1 个、Service 标签/日志/进度测试 9 个、Controller 标签/日志/筛选测试 10 个、TagController/TagService 测试 10 个和表单进度校验测试 1 个。
- M7 已完成：`StatsService` 聚合统计（总数、类型/状态计数、评分分桶、常用平台、年度完成趋势、最近添加/完成/体验记录）。
- 首页新增“收藏概览”仪表盘，全部数值来自数据库真实聚合；空收藏时显示引导空态；图表使用纯 CSS 条形，不引入前端框架。
- M7 新增 Repository 聚合查询测试 1 个、StatsService 测试 2 个和 HomeController 仪表盘测试 1 个。
- M8 已完成：引入 `spring-boot-starter-flyway` 与 `flyway-mysql`（Spring Boot 4 需要 starter 才能触发自动配置）。
- `application.properties` 切换为 `spring.jpa.hibernate.ddl-auto=validate`，新增 `spring.flyway.locations=classpath:db/migration` 与 `spring.flyway.baseline-on-migrate=true`。
- 新增正式迁移脚本 V1（`collection_items`）、V2（类型详情表）、V3（标签/关联/体验记录），删除旧的 V5/V6 准备脚本；空库可从零迁移，已有库自动基线并幂等兼容。
- 新增独立测试配置 `src/test/resources/application-test.properties`（`media_game_collection_test`），应用上下文与 Repository 测试启用 `test` profile。
- 新增 README.md 安装/运行/测试/安全说明。
- M9 已完成：`BackupService` 支持 JSON/CSV 导出与导入；JSON 为带版本标识的完整备份，CSV 为扁平表格（标签与体验记录以 JSON 单元格保存）。
- 导入只创建新条目、不覆盖；同类型且标题相同的重复行跳过；每行独立校验并给出导入/跳过/失败明细；JSON 版本不支持时拒绝整个文件。
- 新增 `DataController` 与 `data/manage.html`：`GET /data`、JSON/CSV 附件下载、`POST /data/import` 上传导入与结果展示；导航新增“数据”。
- 新增 `commons-csv` 依赖、`Dockerfile`、`docker-compose.yml`、`.env.example`、`docs/USER_GUIDE.md`，README 增加 Docker 运行与数据管理说明。
- M9 未修改数据库结构；决策见 TD-013（备份格式与冲突策略）与 TD-014（Docker 方案）。

## 最近验证

- 2026-08-09（M9）：`.\mvnw.cmd clean test` 通过，87 个测试，0 失败、0 错误；`.\mvnw.cmd package` 通过。
- 2026-08-09（M9）：真实 HTTP 往返验收通过：JSON/CSV 导出完整、重复导入跳过、删除后 JSON/CSV 导入恢复、验收数据全部清理，开发库最终 0 行。
- 2026-08-09（M9）：Docker 配置与说明已提供；本机未安装 Docker，构建/启动实测留待外部环境。
- M1 至 M9 验证数据均已回滚或删除，未残留验收条目；详细证据见 [VERIFICATION.md](VERIFICATION.md)。

## 数据库与迁移状态

- MySQL 8.4；开发库 `media_game_collection`，独立测试库 `media_game_collection_test`。
- 数据库结构由 Flyway V1–V3 管理；`spring.jpa.hibernate.ddl-auto=validate` 只校验不自动改表；`spring.flyway.baseline-on-migrate=true` 兼容已有非空库。
- 开发库已写入 `flyway_schema_history`（基线 V1 + V2/V3 成功记录）；测试库从零迁移验证后保持 V1–V3 正常状态。
- M9 未新增或修改表结构，未新增迁移脚本；后续结构变化必须新增 V4+ 迁移。
- 数据库密码仍通过 `MYSQL_PASSWORD` 注入，仓库中不保存真实值。
- 已知限制见 [KI-002](KNOWN_ISSUES.md#ki-002自动测试依赖本机-mysql)、[KI-005](KNOWN_ISSUES.md#ki-005本机-mysql-公钥检索认证要求) 和 [KI-006](KNOWN_ISSUES.md#ki-006体验记录内容列目前为-tinytext)。

## 正在进行与未完成

- M0 至 M9 全部完成。剩余：用户参与的浏览器观感与最终人工验收；可选外部验证（Docker 构建/启动、CI 数据库方案）。
- M10（第三方元数据 API、AI 推荐）为暂缓的可选增强。

## 当前阻塞与风险

- 当前没有阻止交接或后续开发的外部阻塞；先前 GitHub 网络问题已解决，见 [KI-004](KNOWN_ISSUES.md#ki-004github-https-连接暂时不可用)。
- 自动测试仍依赖本机 MySQL；运行前只确认 `MYSQL_PASSWORD` 已设置，不输出其值。
- 当前本机默认 JDBC URL 存在公钥检索认证差异（KI-005）；测试与启动验收需按文档使用仅限 `127.0.0.1` 的进程级临时 URL，不得写入公共或远程配置。
- `experience_logs.content` 为 TINYTEXT（最长 255 字节），与现有库/实体一致；后续如需长文本必须走 V4+ 迁移（KI-006）。
- Docker 配置未在本机实测（本机未安装 Docker），需在有 Docker 的环境验证 `docker compose up --build`。
- 数据库结构由 Flyway 管理，禁止清空或重建用户现有数据库，禁止改回 `ddl-auto=update`。

## 下一步准确操作

1. 新智能体接手时按 `HANDOFF_GUIDE.md` 先执行只读核验，不立即修改文件。
2. 核对实际 HEAD、`origin/main` 和工作区；如果与本文件记录的交接边界不一致，先报告并校正文档。
3. 第一版功能已完成；剩余工作为最终人工验收（主要中文页面浏览器观感）与可选外部验证（Docker、CI 数据库）。
4. 如继续开发，只评估 M10 可选增强或用户提出的新需求；数据库结构变化必须新增 V4+ 迁移脚本。
5. 网络恢复后执行 `git push origin main` 将本地 `608aa0c` 快进推送，然后核对 `git rev-parse HEAD` 与 `git rev-parse origin/main` 一致；不得强推或改写历史。

## 恢复入口与命令

恢复时依次读取：`AGENTS.md`、`HANDOFF_GUIDE.md`、本文件、`PROJECT_PLAN.md`、`DEVELOPMENT_LOG.md`、`KNOWN_ISSUES.md`、相关技术决策和 `VERIFICATION.md`。

```powershell
git status --short --branch
git log -5 --oneline
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
.\mvnw.cmd clean test
.\mvnw.cmd package
```

如果默认测试出现 `Public Key Retrieval is not allowed`，先阅读 KI-005 并确认目标确实是本机回环 MySQL；临时 URL 仅限当前进程且只针对 `127.0.0.1`，不得写入公共或远程配置。
