# 当前状态

- 最后更新时间：2026-08-09
- 当前分支：`main`
- 最近同步基线：M8 提交创建前，本地与 `origin/main` 均为 `5afa4e0bac51258a2798609dadba22086033fc08`
- 当前里程碑：M8 工程化完善（完成、验证并已推送）
- 当前子任务：M8 已完成；继续推进 M9 数据管理与发布准备

## 工作区

本轮 M8 功能提交包含 Flyway 正式迁移脚本（V1–V3）、独立测试配置、README 与本文档；提交后应为干净工作区。本文件无法在同一提交内记录自身 Commit ID，恢复时必须以 `git status`、`git log` 和远程引用校准准确 HEAD。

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

## 最近验证

- 2026-08-09：重新创建空测试库后执行 `.\mvnw.cmd clean test`：Flyway 从零迁移 V1–V3 成功，Hibernate `validate` 通过；74 个测试，0 失败、0 错误。
- 2026-08-09：相同进程级 URL 覆盖下 `.\mvnw.cmd package` 通过并生成可执行 JAR。
- 2026-08-09：打包应用连接已有开发库启动成功，Flyway 自动基线 V1、V2/V3 幂等执行成功，首页 HTTP 200；各表数据行数与迁移前一致（当前开发库 0 行）。
- M1 至 M7 验证数据均已回滚或删除，未残留验收条目；详细证据见 [VERIFICATION.md](VERIFICATION.md)。

## 数据库与迁移状态

- MySQL 8.4；开发库 `media_game_collection`，独立测试库 `media_game_collection_test`。
- 数据库结构由 Flyway V1–V3 管理；`spring.jpa.hibernate.ddl-auto=validate` 只校验不自动改表；`spring.flyway.baseline-on-migrate=true` 兼容已有非空库。
- 开发库已写入 `flyway_schema_history`（基线 V1 + V2/V3 成功记录）；测试库从零迁移验证后保持 V1–V3 正常状态。
- 数据库密码仍通过 `MYSQL_PASSWORD` 注入，仓库中不保存真实值。
- 已知限制见 [KI-002](KNOWN_ISSUES.md#ki-002自动测试依赖本机-mysql)、[KI-005](KNOWN_ISSUES.md#ki-005本机-mysql-公钥检索认证要求) 和 [KI-006](KNOWN_ISSUES.md#ki-006体验记录内容列目前为-tinytext)。

## 正在进行与未完成

- M9 数据管理与发布准备尚未开始：JSON/CSV 导入导出、版本与冲突结果、备份说明、Dockerfile/Docker Compose、环境变量示例、功能说明或截图、最终 18 项验收矩阵。
- M10 为暂缓的可选增强。

## 当前阻塞与风险

- 当前没有阻止交接或后续开发的外部阻塞；先前 GitHub 网络问题已解决，见 [KI-004](KNOWN_ISSUES.md#ki-004github-https-连接暂时不可用)。
- 自动测试仍依赖本机 MySQL；运行前只确认 `MYSQL_PASSWORD` 已设置，不输出其值。
- 当前本机默认 JDBC URL 存在公钥检索认证差异（KI-005）；测试与启动验收需按文档使用仅限 `127.0.0.1` 的进程级临时 URL，不得写入公共或远程配置。
- `experience_logs.content` 为 TINYTEXT（最长 255 字节），与现有库/实体一致；后续如需长文本必须走 V4+ 迁移（KI-006）。
- 数据库结构由 Flyway 管理，禁止清空或重建用户现有数据库，禁止改回 `ddl-auto=update`。

## 下一步准确操作

1. 新智能体接手时按 `HANDOFF_GUIDE.md` 先执行只读核验，不立即修改文件。
2. 核对实际 HEAD、`origin/main` 和工作区；如果与本文件记录的交接边界不一致，先报告并校正文档。
3. 将 M9 标记为 `IN_PROGRESS`。
4. M9 只实现 JSON/CSV 导入导出、版本与冲突结果、备份说明、Docker 与最终验收准备；数据库结构变化必须新增 V4+ 迁移脚本。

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
