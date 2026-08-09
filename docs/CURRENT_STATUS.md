# 当前状态

- 最后更新时间：2026-08-09
- 当前分支：`main`
- 最近同步基线：`af872c4a0e533aacbe65d52064e659b345d5c26d`
- 远程关系：M7 功能提交创建前，`main` 与 `origin/main` 均为 `af872c4`
- 当前里程碑：M7 仪表盘与统计（完成、验证并已推送）
- 当前子任务：M7 已完成；继续推进 M8 工程化完善

## 工作区

本轮 M7 功能提交包含聚合查询、`StatsService` 仪表盘统计、首页收藏概览（类型/状态/评分/平台/年度趋势/最近动态）、空数据状态、对应测试和本文档；提交后应为干净工作区。本文件无法在同一提交内记录自身 Commit ID，恢复时必须以 `git status`、`git log` 和远程引用校准准确 HEAD。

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

## 最近验证

- 2026-08-09：按 KI-005 记录的本机进程级临时 URL 覆盖执行 `.\mvnw.cmd test` 通过，74 个测试，0 失败、0 错误；相同覆盖下 `.\mvnw.cmd package` 通过并生成可执行 JAR。
- 2026-08-09：真实 HTTP 验收通过：新增表单 200；非法新增 200 且保留输入并显示错误汇总；合法新增重定向到详情；不存在条目返回 404 友好页；畸形 ID 返回 400 友好页；非法更新 200 且保留输入；删除后详情 404；列表无验收残留。
- 2026-08-09：M4 真实 HTTP 验收通过：创建 13 条临时条目后，关键词搜索返回结果并显示分页；第 2 页保留关键词与排序；类型/状态组合筛选生效；无结果显示空态与清除条件；非法枚举和非法页码返回 400 友好页；验收后 13 条全部删除。
- 2026-08-09：M5 真实 HTTP 验收通过：书籍、剧集、游戏三类详情均可创建并展示；编辑表单回显类型专属字段且面板正确激活；书籍切换为游戏后游戏信息展示且旧书籍信息消失；验收条目已全部删除。
- 2026-08-09：M6 真实 HTTP 验收通过：标签创建/重名错误/删除、条目打标签与展示、进度回显、体验记录添加与删除、按标签筛选；验收条目与标签已全部清理。
- 2026-08-09：M7 真实 HTTP 验收通过：创建三条不同类型/状态/评分/平台/完成日期的临时条目并添加体验记录后，首页显示仪表盘、统计卡片、最近条目、年度完成年份和最近体验记录；清理后页面恢复正常空态/概览。
- 2026-08-08：打包 JAR 使用真实 MySQL 启动，首页、列表、新增表单、CSS、创建、详情、编辑、更新、删除和删除后 404 均通过 HTTP 验收。
- M1 至 M7 验证数据均已回滚或删除，未残留验收条目。
- 详细证据见 [VERIFICATION.md](VERIFICATION.md)。

## 数据库与迁移状态

- 数据库：MySQL 8.4，开发库名称为 `media_game_collection`。
- 已存在由 Hibernate 创建的 `collection_items`、`book_details`、`screen_details`、`game_details`、`tags`、`collection_item_tags`、`experience_logs` 表。
- M2、M3、M4 没有修改数据库结构；M5 新增三张类型专属详情表并准备 V5 迁移 SQL；M6 新增标签、关联和体验记录表及详情进度列并准备 V6 迁移 SQL。
- 当前使用 `spring.jpa.hibernate.ddl-auto=update`；Flyway 尚未引入。
- 数据库密码仍通过 `MYSQL_PASSWORD` 注入，仓库中不保存真实值。
- 已知限制见 [KI-002](KNOWN_ISSUES.md#ki-002自动测试依赖本机-mysql)、[KI-003](KNOWN_ISSUES.md#ki-003数据库结构仍由-ddl-autoupdate-管理) 和 [KI-005](KNOWN_ISSUES.md#ki-005本机-mysql-公钥检索认证要求)。

## 正在进行与未完成

- 交接检查点：文档、自动验证、差异与敏感信息检查已完成；提交和推送结果必须用实际 Git 状态核验。
- 尚未开始：M8 工程化完善（Flyway 收敛、独立测试配置、日志与 README）。
- M8 与 M9 尚未开始；M10 为暂缓的可选增强。

## 当前阻塞与风险

- 当前没有阻止交接或后续开发的外部阻塞；先前 GitHub 网络问题已解决，见 [KI-004](KNOWN_ISSUES.md#ki-004github-https-连接暂时不可用)。
- 自动测试仍依赖本机 MySQL；运行前只确认 `MYSQL_PASSWORD` 已设置，不输出其值。
- 当前本机默认 JDBC URL 存在公钥检索认证差异。临时诊断命令和安全边界见 KI-005；不得未经评估把 `allowPublicKeyRetrieval=true` 写入公共或远程数据库配置。
- 数据库尚无 Flyway 迁移，新增表前需要先复核迁移引入时机，禁止清空或重建现有数据库。

## 下一步准确操作

1. 新智能体接手时按 `HANDOFF_GUIDE.md` 先执行只读核验，不立即修改文件。
2. 核对实际 HEAD、`origin/main` 和工作区；如果与本文件记录的交接边界不一致，先报告并校正文档。
3. 将 M8 标记为 `IN_PROGRESS`。
4. M8 只实现 Flyway 安全基线/兼容迁移、独立测试配置、日志与异常整理、README 安装/运行/测试说明，并验证空库迁移与已有库兼容。

## 恢复入口与命令

恢复时依次读取：`AGENTS.md`、`HANDOFF_GUIDE.md`、本文件、`PROJECT_PLAN.md`、`DEVELOPMENT_LOG.md`、`KNOWN_ISSUES.md`、相关技术决策和 `VERIFICATION.md`。

```powershell
git status --short --branch
git log -5 --oneline
.\mvnw.cmd test
.\mvnw.cmd package
```

如果默认测试出现 `Public Key Retrieval is not allowed`，先阅读 KI-005 并确认目标确实是本机回环 MySQL；不得为了让测试通过而擅自永久修改公共配置。
