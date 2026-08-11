# 开发日志

## 当前仓库状态

- 实时分支、HEAD、工作区、数据库状态和准确下一步统一维护在 [CURRENT_STATUS.md](CURRENT_STATUS.md)。
- 本日志只保留已经实际发生的历史，不把计划中的工作写成已完成。

## 技术决策索引

原先记录在此处的技术选择已迁移并编号到 [TECHNICAL_DECISIONS.md](TECHNICAL_DECISIONS.md)。本日志后续只记录决策产生或被替代的历史，不复制决策全文。

## 开发记录

### 2026-08-08：项目初始化与安全配置

修改内容：

- 建立 Java 21、Spring Boot、Maven Wrapper 基础工程。
- 配置 Spring MVC、Thymeleaf、Spring Data JPA、MySQL、Lombok、DevTools 和测试依赖。
- 新增最小首页控制器和 Thymeleaf 中文测试首页。
- 将数据库密码改为 `MYSQL_PASSWORD` 环境变量占位符。
- 补充 `.env`、`application-local.properties`、`target/` 和 IDE 文件忽略规则。
- 创建并推送首次提交 `564ce5c`。

测试结果：

- `mvnw.cmd test` 通过：1 个测试，0 失败。
- Spring Boot 启动成功，JPA/Hikari 成功连接 `media_game_collection`。
- `GET /` 返回 HTTP 200，Thymeleaf 正确显示指定中文内容。

后续任务：

- 建立项目协作规范、项目计划和持续开发日志。

### 2026-08-08：建立项目规范与开发计划

修改内容：

- 新增根目录 `AGENTS.md`，定义任务边界、安全、测试、文档和 Git 规则。
- 新增 `docs/PROJECT_PLAN.md`，明确第一版范围、领域模型和 M0 至 M8 路线。
- 新增 `docs/DEVELOPMENT_LOG.md`，记录初始化结果和后续开发历史。
- 未创建或修改收藏管理业务代码。

测试结果：

- `.\mvnw.cmd test` 通过：1 个测试，0 失败、0 错误。
- `.\mvnw.cmd package` 通过，成功生成可执行 JAR。
- 测试和构建期间 JPA/Hikari 成功连接 MySQL 8.4 的 `media_game_collection`。
- 仅出现 Mockito/Byte Buddy 关于未来 JDK 动态代理加载策略的非阻塞警告，本轮不为消除警告调整依赖。

后续任务：

- M1 最小持久化切片：实现领域枚举、`CollectionItem`、Repository 和 JPA 测试，不开发业务页面。

### 2026-08-08：M1 最小持久化切片

修改内容：

- 新增 `MediaType` 和 `CollectionStatus` 枚举。
- 新增统一核心实体 `CollectionItem`，明确必填列、字符串长度、长文本、日期和时间戳映射。
- 枚举以字符串形式存储；评分使用 `DECIMAL(3,1)`，并限制为 0.0～10.0。
- 使用 JPA 生命周期回调自动生成 `createdAt`，并在更新时维护 `updatedAt`。
- 新增 `CollectionItemRepository`。
- 新增事务回滚的持久化测试，未向数据库保留测试数据。
- 未实现 Service、Controller、页面、搜索、分页或删除功能。

测试结果：

- `.\mvnw.cmd test` 通过：3 个测试，0 失败、0 错误。
- `.\mvnw.cmd package` 通过，成功生成可执行 JAR。
- 持久化测试验证保存、自增 ID、枚举读取、评分校验、创建时间和更新时间。
- MySQL 实际创建 `collection_items` 表；测试结束后表中记录数为 0。
- 保留既有 Mockito/Byte Buddy 非阻塞警告；本轮新增代码没有编译警告。

后续任务：

- M1 已使用 `feat: add collection item persistence model` 提交，完整 Commit ID 为 `74d8579619b96de76eed9cda08f73ac0c94a95ab`，并成功推送至 `origin/main`。
- 下一阶段进入 M2 基础 CRUD；在业务实现前先建立产品设计和断点恢复文档。

### 2026-08-08：建立产品设计与断点恢复文档体系

修改内容：

- 兼容补充 `AGENTS.md`，增加文档职责、真实性、连续开发、断点恢复和里程碑提交规则。
- 新增产品设计、当前状态、技术决策、已知问题和验证记录文档，且为每类信息指定唯一来源。
- 将 `PROJECT_PLAN.md` 扩展为 M0 至 M9 正式路线及 M10 可选增强，补充状态、依赖、阶段验收、完成度和变更原因。
- 将本日志中的实时状态和技术决策迁移至对应文档，同时保留历史事件。
- 未修改业务代码、数据库配置或数据库结构。

验证结果：

- 本次为纯 Markdown 文档变更，未改变业务代码、依赖或数据库结构。
- `.\mvnw.cmd test` 通过：3 个测试，0 失败、0 错误。
- `.\mvnw.cmd package` 通过并成功生成可执行 JAR；详情见 `VERIFICATION.md`。
- 本轮文档尚未提交或推送；集成前仍需检查完整差异、暂存清单和敏感信息。

后续任务：

- 文档已提交为 `99b0a66754d6277d3c1db1f5b5a3d6ef9f9a7886`；向 `origin/main` 推送时连续发生 GitHub HTTPS 超时或连接重置，远程暂未收到该提交。
- 创建 `b28eee9 docs: record GitHub connectivity checkpoint` 保存外部中断事实；网络恢复窗口内正常重试成功，`74d8579..b28eee9` 已快进推送至 `origin/main`，没有强推、改写历史或合并。
- 按用户要求在本阶段完成后暂停，未开始 M2 业务代码。
- 恢复后实现 M2 的 Service、Form/DTO、Controller、Thymeleaf CRUD 模板和对应测试。

### 2026-08-08：M2 基础 CRUD

修改内容：

- 新增 `CollectionItemForm`，仅承载 11 个公共可编辑字段，不暴露 ID 和时间戳。
- 新增事务化 `CollectionItemService` 和 404 业务异常；更新时先加载原实体，保留主键与创建时间。
- 新增 `/items` 下的列表、新增、详情、编辑、更新和删除 Controller 路由。
- 为媒体类型和收藏状态增加中文显示名称，数据库仍保存原英文枚举值。
- 新增响应式首页、公共导航、收藏卡片、空状态、详情、共用表单、删除确认和样式。
- 新增 6 个纯 Mockito Service 测试和 8 个 `@WebMvcTest` Controller/模板测试。
- 本阶段未改变数据库表、列或约束，也未引入 M3 校验、搜索、分页或类型专属模型。

验证结果：

- `.\mvnw.cmd test` 通过：17 个测试，0 失败、0 错误。
- `.\mvnw.cmd package` 通过并生成可执行 JAR。
- 打包应用连接真实 MySQL 后，首页、收藏列表、新增表单、CSS、创建、详情、编辑、更新、删除和删除后 404 全部通过 HTTP 验收。
- 两次早期验收脚本分别因 PowerShell 保留变量名和 Servlet URL 重写断言过严而中止；应用进程均已停止，创建的 ID 12 验收条目已通过应用删除。修正脚本后的完整验收通过，最终验收条目也已删除。
- 仅保留 KI-001 记录的 Mockito/Byte Buddy 非阻塞警告和 KI-003 记录的 Hibernate 枚举重复 DDL 输出。

后续任务：

- M2 已完成差异与敏感信息检查，并提交为 `52045d51c8a4a6303cffa738950c4cd22b2a66a8`（`feat: add collection item CRUD workflow`）。
- 向 `origin/main` 正常推送时多次发生 GitHub DNS 解析、443 超时或连接重置；本地当前领先远程，未强推、未改写历史、未合并，也未开始 M3。
- 网络恢复后先推送并核对远程；用户恢复开发时再进入 M3，引入 Bean Validation，实现日期与评分等规则、错误回显、统一异常处理和友好错误页。

### 2026-08-09：M2 远程同步与跨平台交接体系

修改内容：

- GitHub 网络恢复后，将 M2 功能提交 `52045d5` 和交付检查点 `925e84d` 从 `fbf2ec7` 正常快进推送到 `origin/main`。
- 新增 `docs/HANDOFF_GUIDE.md`，详细记录仓库获取方式、文档读取顺序、首轮核验命令、当前代码入口、路由、数据库、验证基线、下一阶段边界和可复制的接手提示词。
- 更新 `AGENTS.md`，要求后续每个阶段性完成都同步维护交接摘要，并明确 `HANDOFF_GUIDE.md`、`CURRENT_STATUS.md` 和 `DEVELOPMENT_LOG.md` 的不同职责。
- 更新当前状态、项目计划和已知问题，记录 M2 已远程同步、GitHub 网络问题已解决以及 M3 尚未开始。
- 本轮没有修改业务代码、测试代码、公共配置或数据库结构。

验证结果：

- 直接执行 `.\mvnw.cmd test` 时，本机 MySQL 返回 `Public Key Retrieval is not allowed`：14 个不连接数据库的 Service/Controller 测试通过，应用上下文 1 个测试和 Repository 2 个测试因数据源初始化错误未完成。
- 已确认 `MYSQL_PASSWORD` 环境变量存在且 MySQL 3306 端口可连接；没有读取或输出密码值。
- 仅在当前 PowerShell 进程临时设置包含 `allowPublicKeyRetrieval=true` 的本机 `SPRING_DATASOURCE_URL` 后，`.\mvnw.cmd test` 通过：17 个测试，0 失败、0 错误。
- 使用同一进程级临时 URL 覆盖执行 `.\mvnw.cmd package` 通过：17 个测试全部通过并成功生成可执行 JAR。
- 没有将临时 URL 写入公共配置；`application.properties` 仍只使用 `spring.datasource.password=${MYSQL_PASSWORD}` 占位符。该环境差异已登记为 KI-005，长期方案留待明确授权的配置或测试工程任务。
- `git diff --check` 通过；检查时仅有 `AGENTS.md` 与 `docs/` 文档变更，未跟踪敏感路径为 0，高置信秘密模式命中为 0，密码占位符精确匹配为 1。

后续任务：

- 本日志所在文档提交创建后应通过普通快进推送同步到 `origin/main`；具体 Commit ID、远程引用和工作区状态由 Git 核验，不用递归文档提交记录自身 SHA。
- 新平台接手时先使用 `HANDOFF_GUIDE.md` 中的只读提示词恢复上下文。
- 用户明确恢复开发后，再从 M3 校验与异常处理开始；不得在本轮继续业务开发。

### 2026-08-09：M3 校验与异常处理

修改内容：

- 在 `pom.xml` 引入 `spring-boot-starter-validation`。
- 为 `CollectionItemForm` 添加 `@NotBlank`、`@Size`、`@NotNull`、`@URL`、`@DecimalMin/Max`、`@Digits` 和跨字段 `@AssertTrue`（完成日期不能早于开始日期）。
- Controller 的创建与更新方法改为 `@Valid` + `BindingResult`，校验失败时保留已填输入并重渲染表单。
- 表单页顶部用 `#fields.allErrors()` 汇总全部错误，并在完成日期字段下展示跨字段错误。
- 新增 `GlobalExceptionHandler`，统一处理 404、参数类型错误、静态资源缺失和未预期异常，返回 400/404/500 友好错误页。
- 新增 `error/400.html`、`error/404.html`、`error/500.html` 和兜底 `error.html`，并补充错误页样式。
- `CollectionItemService` 在创建和更新前对完成日期早于开始日期做防御性复核。
- 新增 `CollectionItemFormValidationTests`（5 个测试）；Controller 测试新增错误回显、跨字段错误、畸形 ID 400 和 404 视图断言（新增 4 个测试）；Service 测试新增 2 个日期规则测试。
- 本阶段未修改数据库表、列或约束，也未实现搜索、分页或类型专属模型。

验证结果：

- 按 KI-005 记录的本机进程级临时 URL 覆盖执行 `.\mvnw.cmd test` 通过：28 个测试，0 失败、0 错误。
- 相同覆盖下 `.\mvnw.cmd package` 通过并成功生成可执行 JAR。
- 真实 HTTP 验收通过：新增表单 200；非法新增 200 且保留输入并显示错误汇总；合法新增重定向到详情；详情 200；不存在条目 404 友好页；畸形 ID 400 友好页；非法更新 200 且保留输入；删除后详情 404；列表无验收残留。
- 验收条目已删除；`collection_items` 未新增残留数据。
- 仅保留 KI-001 记录的 Mockito/Byte Buddy 警告和 KI-003 记录的 Hibernate 枚举重复 DDL 输出。

后续任务：

- M3 已完成差异与敏感信息检查，功能提交与本文档一起创建并推送；Commit ID、远程引用和工作区状态由 Git 核验。
- 下一个开发单元是 M4：标题与创作者关键词搜索、类型/状态筛选、排序、分页和条件保留，并补充 Repository、Service、Web 测试。

### 2026-08-09：M4 搜索、筛选、排序与分页

修改内容：

- `CollectionItemRepository` 增加 `JpaSpecificationExecutor<CollectionItem>`，支持动态组合查询。
- `CollectionItemService` 新增 `search(keyword, mediaType, collectionStatus, sort, page)`：关键词匹配标题/原始标题，类型与状态等值筛选，白名单排序（评分、标题、创建/更新时间、完成日期），每页 12 条，负数页码收敛为 0。
- `CollectionItemController.list` 改为接收 `keyword`、`mediaType`、`collectionStatus`、`sort`、`page` 查询参数并返回分页模型。
- 收藏列表页新增筛选表单（关键词、类型、状态、排序）、结果数量、分页导航和查询条件保留；翻页链接携带全部当前条件。
- 无匹配结果时显示“没有找到匹配的收藏”和清除条件入口；非法枚举或非法页码由统一异常处理返回 400 友好页。
- 新增 Repository 搜索/组合筛选/分页测试 3 个、Service 分页与排序测试 2 个、Controller 搜索条件与非法参数测试 4 个。
- 本阶段未修改数据库表、列或约束，也未实现类型专属详情、标签、统计或导入导出。

验证结果：

- 按 KI-005 记录的本机进程级临时 URL 覆盖执行 `.\mvnw.cmd test` 通过：36 个测试，0 失败、0 错误。
- 相同覆盖下 `.\mvnw.cmd package` 通过并成功生成可执行 JAR。
- 真实 HTTP 验收通过：创建 13 条临时条目后，`keyword=M4&sort=ratingDesc` 返回结果并显示分页，第 2 页保留关键词与排序；`mediaType=BOOK&collectionStatus=COMPLETED` 组合筛选生效；无结果显示空态与清除条件；非法枚举和非法页码返回 400 友好页；验收后 13 条全部删除，列表无残留。
- `collection_items` 未新增残留数据；仅保留 KI-001 和 KI-003 记录的已知警告。

后续任务：

- M4 已完成差异与敏感信息检查，功能提交与本文档一起创建并推送；Commit ID、远程引用和工作区状态由 Git 核验。
- 下一个开发单元是 M5：实现 `BookDetail`、`ScreenDetail`、`GameDetail`、动态表单与详情展示，并补充关系与业务测试；新增表结构前先复核迁移引入时机。

### 2026-08-09：M5 类型专属详情

修改内容：

- 新增 `BookDetail`（作者、出版社、ISBN、出版日期、总页数）、`ScreenDetail`（导演、主要创作者、上映/首播日期、片长、总集数）和 `GameDetail`（开发商、发行商、发售日期、游玩时长、是否通关、是否全成就）。
- `CollectionItem` 与三类详情建立一对一关联：详情表持有 `collection_item_id` 唯一外键，`CollectionItem` 侧使用 `cascade = ALL` 与 `orphanRemoval = true`。
- `CollectionItemForm` 增加 15 个类型专属可选字段及长度/数值校验；`from(item)` 回填已有详情。
- `CollectionItemService` 按媒体类型应用对应详情并清除无关详情；全部类型字段留空时不创建详情记录。
- 表单新增“类型专属信息”面板，按媒体类型显示书籍/影视/游戏字段，并用少量原生 JavaScript 做选择切换增强；详情页按类型展示专属信息。
- 新增 `src/main/resources/db/migration/V5__add_type_detail_tables.sql` 记录三张详情表的目标结构；当前仍由 Hibernate `ddl-auto=update` 建表，Flyway 收敛按计划在 M8 完成。
- 新增 Repository 级联/孤儿删除测试 1 个、Service 类型详情测试 5 个、Controller 详情展示/回显测试 3 个和表单数字校验测试 1 个。

验证结果：

- 按 KI-005 记录的本机进程级临时 URL 覆盖执行 `.\mvnw.cmd test` 通过：46 个测试，0 失败、0 错误。
- 相同覆盖下 `.\mvnw.cmd package` 通过并成功生成可执行 JAR。
- 真实 HTTP 验收通过：书籍（作者/ISBN/页数）、剧集（导演/主演/集数）、游戏（开发商/游玩时长/通关）均可创建并展示；编辑表单回显类型字段且面板正确激活；书籍条目切换为游戏后展示游戏信息且旧书籍信息消失；验收条目已全部删除，列表无残留。
- Hibernate 自动创建 `book_details`、`screen_details`、`game_details` 三张表；Repository 测试验证级联保存与类型切换时的孤儿删除。
- 仅保留 KI-001 和 KI-003 记录的已知警告；KI-003 已补充 M5 新增表与 V5 准备脚本说明。

后续任务：

- M5 已完成差异与敏感信息检查，功能提交与本文档一起创建并推送；Commit ID、远程引用和工作区状态由 Git 核验。
- 下一个开发单元是 M6：标签管理与关联、按标签筛选、体验记录时间线，以及阅读页数/观看集数/游戏进度规则；新增表结构继续准备 V6 迁移脚本。

### 2026-08-09：M6 标签、进度与体验记录

修改内容：

- 新增 `Tag` 实体（名称唯一约束）和 `ExperienceLog` 实体（内容与记录时间），`CollectionItem` 增加多对多标签关联和一对多体验记录（级联、孤儿删除、按时间倒序）。
- 新增 `TagRepository`、`TagService`、`TagNotFoundException`、`TagController` 和标签管理页面（列表、新建、编辑、删除、重名表单错误）。
- 条目表单新增标签勾选区；`CollectionItemService` 保存时按选中 ID 映射标签，未选时清空。
- 收藏库列表新增 `tagId` 筛选参数，Specification 通过标签关联过滤并去重，翻页保留标签条件。
- 详情页新增标签展示、体验记录时间线（添加/删除）和进度展示；新增 `/items/{id}/logs` 与 `/items/{id}/logs/{logId}/delete` 路由。
- `BookDetail` 增加当前页数、`ScreenDetail` 增加当前集数、`GameDetail` 增加进度百分比；表单和服务层双重校验“进度不为负且不超过总量/100%”。
- `CollectionItemRepository` 新增 `findWithDetailsById`（EntityGraph 抓取标签与体验记录），避免 `open-in-view=false` 下的懒加载异常。
- 新增 `src/main/resources/db/migration/V6__add_tags_progress_experience.sql` 记录标签、关联表、体验记录表和进度列的目标结构。
- 新增 Repository 标签/日志级联测试 1 个、Service 标签/日志/进度测试 9 个、Controller 标签筛选/日志测试 10 个、TagController 测试 6 个、TagService 测试 4 个和表单进度校验测试 1 个。

验证结果：

- 按 KI-005 记录的本机进程级临时 URL 覆盖执行 `.\mvnw.cmd test` 通过：70 个测试，0 失败、0 错误。
- 相同覆盖下 `.\mvnw.cmd package` 通过并成功生成可执行 JAR。
- 真实 HTTP 验收通过：标签创建、重名错误、删除及条目标签展示；条目进度回显；体验记录添加与删除；按标签筛选；删除标签后条目关联同步移除；验收条目与标签已全部清理。
- Hibernate 自动创建 `tags`、`collection_item_tags`、`experience_logs` 并为三张详情表补充进度列；Repository 测试验证标签/日志随条目级联清理。
- 仅保留 KI-001 和 KI-003 记录的已知警告；KI-003 已补充 M6 新增表与 V6 准备脚本说明。

后续任务：

- M6 已完成差异与敏感信息检查，功能提交与本文档一起创建并推送；Commit ID、远程引用和工作区状态由 Git 核验。
- 下一个开发单元是 M7：首页仪表盘与统计（类型/状态/评分/平台分布、年度完成趋势、最近动态），所有展示值来自数据库真实聚合，并补充聚合查询与页面测试。

### 2026-08-09：M7 仪表盘与统计

修改内容：

- `CollectionItemRepository` 新增聚合方法：按类型/状态计数、评分与平台列表查询、按年完成计数、最近添加/最近完成 Top 5。
- 新增 `ExperienceLogRepository`（`findTop5ByOrderByRecordedAtDesc` 并用 EntityGraph 抓取条目）。
- 新增 `StatsService` 和 `DashboardStats`、`RatingBucket`、`PlatformCount`、`YearlyCount` 统计模型；评分按五档分桶，平台按出现次数排序取 Top 6，年度完成按年排序。
- `HomeController` 注入 `StatsService`，为首页提供仪表盘模型（含条形高度基准）。
- 首页新增“收藏概览”仪表盘：统计卡片、类型/状态/评分分布、常用平台、年度完成趋势、最近添加/完成/体验记录；空收藏显示引导空态；图表使用纯 CSS，无前端框架。
- 新增 Repository 聚合测试 1 个、StatsService 测试 2 个、HomeController 仪表盘测试 1 个。
- 本阶段未修改数据库表、列或约束。

验证结果：

- 按 KI-005 记录的本机进程级临时 URL 覆盖执行 `.\mvnw.cmd test` 通过：74 个测试，0 失败、0 错误。
- 相同覆盖下 `.\mvnw.cmd package` 通过并成功生成可执行 JAR。
- 真实 HTTP 验收通过：创建书籍/游戏/电影三条临时条目（含评分、平台、完成日期）并添加体验记录后，首页显示仪表盘、统计卡片、最近条目、年度完成年份和最近体验记录；清理后页面恢复正常空态/概览。
- `collection_items` 等表未新增残留数据；仅保留 KI-001 和 KI-003 记录的已知警告。

后续任务：

- M7 已完成差异与敏感信息检查，功能提交与本文档一起创建并推送；Commit ID、远程引用和工作区状态由 Git 核验。
- 下一个开发单元是 M8：盘点已有数据库并引入 Flyway 安全基线/兼容迁移、建立独立测试配置、整理日志/异常/README，并验证空库迁移与已有库兼容。

### 2026-08-09：M8 工程化完善

修改内容：

- `pom.xml` 新增 `spring-boot-starter-flyway` 与 `flyway-mysql`。Spring Boot 4 已模块化，仅引入 `flyway-core` 不会触发 Flyway 自动配置，必须使用 starter。
- `application.properties`：`spring.jpa.hibernate.ddl-auto` 由 `update` 改为 `validate`，关闭 SQL 日志；新增 `spring.flyway.locations=classpath:db/migration` 与 `spring.flyway.baseline-on-migrate=true`。
- 新增正式迁移脚本 `V1__create_collection_items.sql`（含评分 CHECK）、`V2__create_type_details.sql`（书籍/影视/游戏详情表，含进度列）、`V3__create_tags_and_experience.sql`（标签、条目标签关联、体验记录），删除旧的 V5/V6 准备脚本；脚本均使用 `CREATE TABLE IF NOT EXISTS`，空库可完整从零迁移。
- `V3` 的 `experience_logs.content` 使用 `TINYTEXT`：实测实体 `@Lob` + 显式 `@Column` 在 Hibernate 7/MySQL 映射为 `TINYTEXT`，与既有开发库实际列一致，避免 `validate` 校验失败（见 KI-006）。
- 新增 `src/test/resources/application-test.properties`：独立测试库 `media_game_collection_test`、`ddl-auto=validate`、Flyway 开启；`MediaGameCollectionApplicationTests` 与 `CollectionItemRepositoryTests` 启用 `@ActiveProfiles("test")`，测试不再复用开发库。
- 新增 `README.md`：技术栈、数据库准备（开发库与独立测试库）、运行/测试命令、主要页面、项目结构与安全说明。
- 新增决策 [TD-012](TECHNICAL_DECISIONS.md#td-012数据库结构由-flyway-管理测试使用独立测试库)。

验证结果：

- 空测试库 `media_game_collection_test`（重新创建后）执行 `.\mvnw.cmd clean test`：Flyway 从零迁移 V1–V3 成功，Hibernate `validate` 通过，74 个测试，0 失败、0 错误。
- 相同覆盖下 `.\mvnw.cmd package` 通过并成功生成可执行 JAR。
- 打包应用连接已有开发库 `media_game_collection` 启动成功：Flyway 自动写入基线 V1，V2/V3 以 `IF NOT EXISTS` 幂等执行成功；`GET /` 返回 HTTP 200；各表数据行数与迁移前一致（当前开发库各表 0 行）。
- 首次尝试曾因 `target/` 残留旧 V5/V6 脚本导致 Flyway 执行到旧 V6 失败；`clean` 后恢复正常，后续统一使用 `clean test` 规避陈旧产物。
- 开发库已建立 `flyway_schema_history`（基线 V1 + V2/V3）；测试库验证后保留 V1–V3 正常状态，无验收数据残留。
- KI-003 标记为 `RESOLVED`；新增 KI-006 跟踪 `experience_logs.content` 的 TINYTEXT 限制。

后续任务：

- M8 已完成差异与敏感信息检查，功能提交与本文档一起创建并推送；Commit ID、远程引用和工作区状态由 Git 核验。
- 下一个开发单元是 M9：JSON/CSV 导入导出、版本与冲突结果、备份说明、Dockerfile/Docker Compose、环境变量示例、功能说明或截图，以及最终 18 项验收矩阵；数据库结构变化必须新增 V4+ 迁移脚本。

### 2026-08-09：M9 数据管理与发布准备

修改内容：

- 新增 `BackupService`：JSON/CSV 导出与导入。JSON 使用 `mediashelf-backup` v1 信封（`format`、`version`、`exportedAt`、`items`）；CSV 为扁平表格，标签与体验记录以 JSON 文本单元格保存。
- 新增备份模型：`BackupEnvelope`、`BackupItemRecord`（含 Book/Screen/Game 详情与体验记录子记录）、`ImportResult`、`ImportRowResult`、`ImportOutcome`。
- 导入规则：只创建新条目，不覆盖或删除；重复判定为“同媒体类型且标题相同”（数据库排序规则不区分大小写），重复行跳过；每行独立校验（枚举、长度、评分、日期范围、进度、标签 50 字符、体验记录 255 字节），失败行记入结果并继续；JSON 版本不支持时拒绝整个文件。
- 新增 `DataController` 与 `data/manage.html`：`GET /data` 数据管理页，`GET /data/export/json`、`GET /data/export/csv` 附件下载，`POST /data/import` 上传导入（PRG 重定向并展示结果）。JSON 下载响应带 `charset=UTF-8`，避免客户端按 Latin-1 解码中文乱码。
- `CollectionItemRepository` 新增 `existsByMediaTypeAndTitle`；`ExperienceLog` 新增带 `recordedAt` 的构造器，导入可保留原始记录时间。
- `pom.xml` 新增 `org.apache.commons:commons-csv:1.14.0`。
- 新增 `Dockerfile`（maven 构建 + eclipse-temurin 运行的多阶段）、`docker-compose.yml`（mysql:8.4 + app，healthcheck 与 `mysql_data` 卷）、`.env.example`（`MYSQL_PASSWORD`）。
- 新增 `docs/USER_GUIDE.md`（功能说明、数据管理与备份建议、Docker 说明）并更新 README（Docker 运行、数据管理路由、项目结构）。
- 新增决策 [TD-013](TECHNICAL_DECISIONS.md#td-013jsoncsv-备份格式与导入冲突策略) 与 [TD-014](TECHNICAL_DECISIONS.md#td-014docker-本地发布方案)。

验证结果：

- `.\mvnw.cmd clean test`：87 个测试（新增 `BackupServiceTests` 5 个、`DataControllerTests` 8 个），0 失败、0 错误；Flyway 校验正常。
- `.\mvnw.cmd package` 通过并生成可执行 JAR。
- 真实 HTTP 往返验收：创建书籍（含详情与体验记录）与电影；JSON/CSV 导出内容完整；重复导入被跳过；删除后 JSON/CSV 导入分别恢复条目与体验记录；验收条目全部删除，开发库最终 0 行。
- 首次验收发现 PowerShell 5.1 对缺少 `charset` 的 JSON 响应按 Latin-1 解码导致中文乱码；为 JSON 下载响应补充 `charset=UTF-8` 后重新验收通过。
- Docker：本机未安装 Docker，未执行镜像构建与 Compose 启动实测；已在验证记录中列为外部环境待验证项，配置与说明完整。
- 数据库结构未变化（仍为 Flyway V1–V3），未新增迁移脚本。

后续任务：

- M9 已完成差异与敏感信息检查；功能提交 `608aa0c` 与推送状态修正文档 `33dbfb0` 已创建，推送在第 7 次有限重试后成功（`ba09940..33dbfb0`，见 KI-004）；Commit ID、远程引用和工作区状态由 Git 核验。
- 第一版正式功能已完成；剩余为最终人工验收（主要中文页面浏览器观感）与可选外部验证（Docker 构建/启动、CI 数据库方案）。M10 暂缓。

### 2026-08-09：完善使用说明书

修改内容：

- 将 `docs/USER_GUIDE.md` 从简明功能说明扩展为完整使用说明书，新增：本机/Docker 启动步骤、首页与收藏库操作说明、条目字段与业务规则表（媒体类型、收藏状态、公共字段、类型专属字段）、标签与体验记录操作、数据导出/导入与备份恢复建议、常见问题与安全说明。
- 说明书面向最终使用者，安装细节仍以根目录 `README.md` 为准；未修改代码、配置或数据库结构。

验证结果：

- 纯文档变更，不涉及构建与测试；交接文档与代码状态保持一致，工作区在提交后应干净。

后续任务：

- 使用说明书随本文档一起提交并推送；Commit ID、远程引用和工作区状态由 Git 核验。

### 2026-08-09：Windows 一键启动入口与完成性状态校正

修改内容：

- 新增根目录 `start.cmd`，作为 Windows 双击与命令行均可使用的一键启动入口。
- 新增 `scripts/start-mediashelf.ps1` 承载可靠的启动逻辑：检查 Maven Wrapper、Java、`MYSQL_PASSWORD` 和应用端口；确认 `127.0.0.1:3306`，必要时尝试启动已安装的 MySQL/MariaDB Windows 服务；使用仅当前进程有效的本机 JDBC 兼容 URL 启动 Spring Boot；应用就绪后自动打开浏览器。
- 支持 `MEDIASHELF_PORT` 覆盖端口，以及用于自动验证的 `MEDIASHELF_NO_BROWSER=1`、`MEDIASHELF_NO_PAUSE=1`；普通用户无需设置这些辅助变量。
- README 与使用说明新增一键启动步骤；项目计划、当前状态、交接指南和已知问题同步记录入口、验证结果与准确剩余工作。
- 完成性复核发现但未在本任务修复：KI-007 重复导入可能创建未关联标签；KI-006 的详情页直接录入缺少 255 字节前置校验；产品设计中的相关创作者搜索和紧凑列表视图尚未实现。
- 本轮未修改 Java 业务代码、Thymeleaf 页面、数据库公共配置、迁移脚本或数据库结构。

验证结果：

- PowerShell 语法解析通过：`scripts/start-mediashelf.ps1` 为 0 个解析错误。
- 清除 `MYSQL_PASSWORD` 后运行根入口，脚本给出不保存真实密码的明确提示并返回退出码 1，没有启动应用。
- 使用 `MEDIASHELF_PORT=18082` 和禁用自动浏览器/暂停的验证模式，根入口成功识别正在运行的 MySQL84 并启动 MediaShelf；`/`、`/items`、`/tags`、`/data` 均返回 HTTP 200。
- 验证结束后完整停止启动器、Maven 与 Java 进程树，18082 端口无残留监听。
- 按 KI-005 的本机进程级测试库 URL 执行 `.\mvnw.cmd clean test`：87 个测试，0 失败、0 错误；执行 `.\mvnw.cmd package`：87 个测试全部通过并成功生成可执行 JAR。
- 仅保留既有 Mockito/Byte Buddy 动态 agent 警告和测试代码 unchecked 编译提示；均不阻塞当前 Java 21 构建。

后续任务：

- 本轮脚本与文档暂不提交、不推送，等待用户验收和明确 Git 授权。
- 下一业务收尾任务应按独立单元依次处理 KI-007、体验记录长度校验、创作者搜索和紧凑列表视图，再进行最终浏览器与 Docker 验收。
### 2026-08-10：第一版收尾修复并启动 M10 书籍资料获取

开发范围：

- 修复 KI-007：`BackupService.importItem` 先解析标准化标题与媒体类型并执行重复检查，只有确认需要导入后才构造 Form、解析或创建标签。新增“重复条目携带未知标签”集成测试，确认标签数不变且不会出现孤立标签。
- 修复 KI-006 的网页直接录入缺口：`ExperienceLog` 与 `CollectionItemService` 按 UTF-8 校验 255 字节；Controller 将非法长度转换为详情页 Flash 提示；输入框增加 `maxlength`、辅助说明和对应 Service/Web 测试。数据库仍保留 TINYTEXT，没有迁移。
- 完成产品设计缺口：`CollectionItemService` 的 Specification 用 LEFT JOIN 搜索书籍作者、影视导演/主创、游戏开发商/发行商；真实 MySQL 集成测试覆盖 4 类创作者字段。影视主创为 CLOB，Hibernate 7 不允许 `lower(CLOB)`，最终在 MySQL 不区分大小写排序规则下使用直接 `LIKE`。
- 收藏库增加 `view=grid|list`；Controller 规范化参数，模板的筛选、清除、视图切换与分页链接保留视图，CSS 提供响应式紧凑布局，Web 测试验证模型、类名和链接。

M10 首个单元：

- 依据 Open Library 官方 Search API，实现无需 API Key 的 `OpenLibraryMetadataService`，只请求 `key/title/author_name/first_publish_year/isbn/cover_i`，最多返回 6 条。
- 新增 `/metadata/books` 页面；用户按书名、作者或 ISBN 搜索，查看来源并选择候选。候选只通过 URL 参数预填新增书籍表单（标题、作者、ISBN、封面），默认状态为“想要体验”；未点击正常保存前不写入数据库。
- 对外部响应做长度收敛和 HTML 转义边界；外部错误显示友好提示，不暴露技术细节，不影响本地页面。
- JDK HTTP 客户端设置连接超时 5 秒、读取超时 8 秒。当前本机 Java 网络路径未返回 Open Library 结果，但由最初约 42 秒等待收敛为约 5.1 秒友好降级；同机 PowerShell 请求官方接口 HTTP 200。该环境差异记录为 KI-008。
- 新增元数据客户端 Mock HTTP 测试、Controller 页面/降级测试，以及书籍表单预填 Web 测试。没有增加 Maven 依赖、密钥、数据库表或 Flyway 迁移。

调试过程：

- 第一次完整测试发现 `RestClient.Builder` 不存在自动配置 Bean；改为服务内部构建客户端。
- 第二次完整测试发现双构造器导致 Spring 未选择注入构造器；为 `ObjectMapper` 构造器显式添加 `@Autowired`。
- 编译器指出 Jackson 3 的 `JsonNode.asText(default)` 已弃用，改用 `stringValue(default)` 后消除新增弃用警告。
- 两次失败均来自新 M10 上下文装配，定位并修复后重新运行完整测试；未降低测试标准。

验证结果：

- 定向测试：`BackupServiceTests` 6/6；Service/Controller 47/47；Repository 9/9；双视图 Controller 25/25；M10 相关 30/30，均通过。
- 最终 `.\mvnw.cmd clean test`：97 个测试，0 失败、0 错误。
- 最终 `.\mvnw.cmd package`：97 个测试全部通过并成功生成可执行 JAR。
- 独立测试库、端口 18083 HTTP 验收：创作者搜索命中临时书籍、紧凑列表和 `view=list` 保留正常、86 个汉字体验记录显示 255 字节提示。
- 临时验收条目 ID 289 已删除，删除后详情 404；应用 PID 已停止，18083 无监听；开发库个人数据未触碰。
- M10 入口 HTTP 200；成功响应映射和 503 降级由 Mock HTTP 自动测试证明；本机真实 Java 外部结果尚未验证通过，按 KI-008 如实记录。

Git 与后续：

- 当前 HEAD 仍为 `ff8bab5d5c8765e0447c24bd0896fbb1b4fa7aa4`，工作区同时保留上一轮一键启动修改、本轮第一版收尾、M10 首单元和全部文档更新。
- 本轮没有明确 Git 提交/推送授权，因此未暂存、未提交、未推送。
- 下一步先由用户浏览器验收；明确授权后再按清晰边界提交和正常推送。继续 M10 时先复核 KI-008，再单独选择下一类媒体资料源；AI 推荐暂不开始。

### 2026-08-10：完成 M10 并关闭第一大部分

开发范围：

- 为 M10 建立 `/metadata` 统一资料入口，保留 Open Library 书籍查询，并新增无需 API Key 的 TVmaze 剧集查询。
- 新增 `TvMazeMetadataService`、`ScreenMetadataSuggestion` 和剧集资料页面；只解析标题、首播日期、单集/平均时长、类型、语言、封面和来源 URL，最多返回 6 条。
- 外部 URL 只接受 HTTP/HTTPS；页面使用 Thymeleaf 转义外部字段并提供 TVmaze 来源链接和 CC BY-SA 署名。
- 扩展新增条目 Controller，使 TVmaze 候选可预填标题、封面、首播日期、时长以及 `SERIES/WISHLIST`；用户点击正常保存前不写数据库。
- 新增 TVmaze 响应映射、不安全 URL 丢弃、429 降级、资料入口、剧集候选、剧集服务不可用和剧集预填测试。
- 评估 M10 剩余方向：TMDB 电影接口需要 API Key；RAWG/IGDB 游戏接口需要 API Key 或 OAuth 客户端凭据；外部 AI 服务需要账号和密钥。依据 M10 安全边界全部标记 `DEFERRED`，没有索要、生成或保存任何凭据。

调试与验证：

- Java 直连 Open Library 仍发生连接超时；强制 IPv4没有改变结果。Java 和打包应用实际访问 TVmaze 成功，因此将 KI-008 收敛为当前 Open Library 网络路径问题，没有关闭 TLS 校验或硬编码 IP。
- 定向元数据/Controller/表单测试通过：37 个测试，0 失败、0 错误。
- 第一次直接执行 `.\mvnw.cmd clean test` 因 KI-005 的本机 MySQL 认证差异失败（`Public Key Retrieval is not allowed`）；未把本机兼容参数写入公共配置。
- 仅在当前进程对 `127.0.0.1` 测试库使用文档规定的 URL 覆盖后，`.\mvnw.cmd clean test` 通过：104 个测试；`.\mvnw.cmd package` 通过：104 个测试并生成可执行 JAR。
- 打包应用连接独立测试库、端口 18084 验收：资料入口 200，TVmaze `Dark` 真实候选和剧集预填页面通过；Open Library 在约 5.0 秒友好降级。没有提交表单或新增数据，应用已停止，端口已释放。
- 没有新增依赖、数据库表、字段或 Flyway 迁移；开发库个人数据未触碰。

阶段结论与 Git：

- M10 标记 `DONE`；M0–M10 和第一版收尾构成的第一大部分已完成本地实现与验证。
- 第二大部分尚未定义。新对话必须先读取交接文档、核验 Git，并由用户重新确定产品目标，不自动继续凭据型外部服务。
- 当前 HEAD 仍为 `ff8bab5d5c8765e0447c24bd0896fbb1b4fa7aa4`；一键启动、第一版收尾、M10 和文档仍在未暂存工作区。本轮没有明确 Git 提交/推送授权，因此未提交、未推送。

### 2026-08-10：第一大部分同步尝试

- 用户明确授权同步后，重新核对 36 个暂存文件、完整差异、密码占位符、禁止文件和高置信敏感信息；检查均通过。
- 使用提交信息 `feat: complete first release and M10 metadata enhancements` 创建本地提交 `85a0a44`，包含一键启动、第一版收尾、M10 与对应文档。
- 提交前最近验证仍为 104 个测试和 Maven 打包通过，提交后没有业务代码变化。
- `git fetch origin main` 超时，`git ls-remote --heads origin main` 与普通 `git push origin main` 均因无法连接 `github.com:443` 失败；没有认证失败、拒绝更新或远程历史冲突提示。
- 未强推、未变基、未修改历史。本地提交完整保留；本条状态记录单独提交后，本地将比 `origin/main` 多两个提交，等待 GitHub 连通恢复后执行 `git push origin main`。
- 后续用户要求再次尝试时，普通 `git push origin main` 成功，将 `ff8bab5..3a70948` 快进同步到 GitHub `main`。随后创建本同步确认文档提交并再次正常推送；最终本地/远程 SHA 以 Git 核验为准。

### 2026-08-10：第二大部分 M11 智能录入与站内引导

开发范围：

- 新增 `SmartFillService` 与 `SmartFillResult`：按“字段名：内容”离线分段，支持中英文常见别名、中文/英文冒号与等号、多行简介/感想/主演、日期、带单位数值、布尔值和已有标签匹配。
- 覆盖全部公共字段和书籍/影视/游戏专属字段；在没有显式类型时按可靠专属线索辅助推断，跨媒体线索冲突时留空并提示，不把低置信度猜测当成分类结果。
- `POST /items/smart-fill` 仅回填新增 `CollectionItemForm`；空状态默认“想要体验”，匹配结果必须由用户检查并手动保存，自动填写本身不写数据库。
- 新增页加入原生粘贴对话框、匹配字段徽章、警告/未识别行、修改原文重试、三步填写顺序、必填/可选标识和字段旁提示；M10 外部资料入口仍保留。
- 新增 `/help` 站内帮助和导航入口：三步上手、自动填写模板/分类边界、页面地图和 FAQ；详细规则按需展开，避免日常操作依赖外部说明书。
- CSS 增加自动填写、帮助页和响应式样式；无头浏览器初次复核发现帮助标题末尾孤行、窄屏导航截断，随后用不换行短语和移动端导航换行修正并复核通过。
- 新增 5 个解析 Service 测试、1 个自动回填且不保存的 Controller 测试和 1 个帮助页测试；更新 README、产品设计、使用说明、计划、决策 TD-017、验证、状态与交接文档。

验证结果：

- 定向 `SmartFillServiceTests,CollectionItemControllerTests,HelpControllerTests`：34 个测试，0 失败、0 错误。
- 按 KI-005 的本机进程级测试库 URL 执行 `.\mvnw.cmd clean test`：111 个测试，0 失败、0 错误；Flyway V1–V3 校验正常。
- 同一覆盖下 `.\mvnw.cmd package`：111 个测试全部通过，生成可执行 JAR。
- 打包应用连接独立测试库、端口 18085：帮助页、新增页、中文书籍粘贴、字段回填和类型推断全部通过；自动填写前后 JSON 备份均为 0 条，未创建收藏；进程停止且端口释放。
- Edge 无头截图复核 1440px 帮助页和 500px 新增页，修正后标题、导航、三步引导与表单层级无可见溢出。
- 首次 HTTP 验收脚本把数值 0 误判为布尔 false；严格布尔判断后重跑通过。首次截图因 Edge 子进程时序在应用停止后访问而得到连接拒绝页；延迟停止后重跑取得有效页面。这两次均为验收脚本问题，不是应用回归。
- 未修改数据库表、列或迁移；未新增 Maven 依赖、外部网络调用、密钥或配置项；测试库和开发库均无验收数据写入。

后续任务：

- M11 已完成本地实现与验证，工作区尚未暂存、提交或推送；只有用户明确授权后才执行 Git 操作。
- 下一里程碑由用户确认，不自动扩展凭据型资料服务或外部 AI；优先收集实际粘贴格式和页面使用反馈。

### 2026-08-11：M11 本地检查点与 M12A 视觉动效底座

阶段边界：

- 用户授权按计划连续开发并要求每个小阶段稳定写入本地；明确增加更华丽、细腻、高级的动画与交互，可在风格相容时参考液态玻璃。本轮按该授权创建本地提交，不执行远程推送。
- 先将已验证的 M11 整理为本地提交 `529cd03 feat: add smart fill and in-app guidance`，随后独立开始 M12A；没有切换分支或改写历史。
- 结合 Apple 官方设计/无障碍资料和现有页面审计，将方向收敛为“私人藏书室内容层 + 暖色展柜玻璃功能层”，拒绝全站卡片/正文玻璃化。

开发范围：

- `app.css` 增加材质、阴影、圆角和 motion token；重做粘性导航、筛选功能层、移动菜单、首页书架、收藏卡片、详情封面、帮助/表单面板，同时保留不透明度和无滤镜回退。
- 新增共享 `static/js/app.js`：移动菜单、滚动进度、IntersectionObserver reveal、统计数字、精细指针高光/轻量倾斜和按钮按压反馈；内容无 JavaScript 默认可见。
- 所有使用公共头部的页面增加 `main-content` 跳转目标；导航增加 skip link、移动菜单按钮、`aria-current` 和共享脚本。移动菜单支持 Escape、点外部关闭、链接后关闭和桌面复位。
- 首页加入私人典藏状态与书架细节；收藏列表加入媒体局部强调、序号、延迟封面和打开提示；收藏列表/详情封面及标题用条目 ID 建立跨文档 View Transition；详情封面桌面端保持粘性。
- 增加全局键盘焦点、对话框焦点归还、`prefers-reduced-motion`、forced-colors、触屏和无滤镜降级；修复 390/500/1024px 首页横向溢出及 460px 以下紧凑列表封面冲突。
- Controller 测试增加新语义、共享资源、当前导航与详情档案元素断言；新增 1 个静态资源测试，测试总数从 111 增至 112。

验证结果：

- 定向 `HomeControllerTests,CollectionItemControllerTests,HelpControllerTests`：31 个测试全部通过。
- 按 KI-005 的本机回环测试库 URL 运行 `.\mvnw.cmd test`：112 个测试全部通过；运行 `.\mvnw.cmd package`：112 个测试全部通过并生成 JAR。
- 真实浏览器矩阵覆盖 1440×1000、1024×768、500×900、390×844 的首页、收藏库、新增表单与帮助页，全部 HTTP 200；移动菜单、对话框打开/焦点/关闭归还、普通和减少动态效果路径均通过。
- 首轮矩阵检测到首页在 1024/500/390px 的伪元素横向溢出和菜单可见性断言时序问题；重新复制资源后确认前者修复为 `scrollWidth - innerWidth = 0`，菜单等待转场后可见。
- 通过 HTTP 创建四类临时视觉条目验证真实封面、占位封面、长标题、卡片和详情布局；普通动效下无控制台错误、无 reveal 隐藏残留，390px 收藏库无横向溢出；ID 541–544 已在 `finally` 清理。
- 最早一次临时条目 ID 540 因验收脚本未兼容 Servlet `;jsessionid` URL 而中断，随后确认删除并返回 404；这是脚本断言问题，不是业务回归。
- 数据库结构和 Flyway 保持 V1–V3；无 Maven 依赖、环境变量、外部 AI/API 或密钥变化，开发库未触碰。

后续任务：

- M12A 完成本地检查点后继续 M12B：第三种沉浸陈列视图和首页真实最近封面展墙；仍不新增数据库或前端框架。
- M12C 负责 320–1440px、200% 缩放、键盘、坏封面、减少动态效果和性能收尾；每个单元测试、清理临时数据、更新文档并独立本地提交。

### 2026-08-11：M12B 首页封面展墙与沉浸陈列

开发范围：

- 收藏库增加 `view=showcase` 第三视图；Controller 将 `grid/list/showcase` 作为视图白名单，未知值继续安全回退到 `grid`。
- 三个视图切换入口完整保留关键词、媒体类型、收藏状态、标签、排序和分页参数；沉浸模式使用展览标题与深墨蓝 12 列错落布局，卡片信息保持实体渐变和清晰对比。
- 首页复用 `stats.recentAdded` 生成最多五个真实条目的扇形封面档案墙；有封面显示图片，无封面显示类型占位，空收藏继续显示原静态书架。
- 首页档案墙和沉浸陈列复用 M12A 的 reveal、精细指针反馈、减少动态效果与跨页封面转场；触屏/窄屏只保留前三张首页封面，避免拥挤和横向溢出。
- 新增 2 个 Controller 测试，分别验证沉浸视图及参数保留、首页真实最近条目的语义结构；未新增数据库结构、Flyway、Maven 依赖、外部请求或密钥。

验证结果：

- 定向 `HomeControllerTests,CollectionItemControllerTests`：31 个测试全部通过。
- 按 KI-005 的本机回环测试库 URL 运行 `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：114 个测试全部通过，成功生成可执行 JAR。
- 真实浏览器复核首页与沉浸陈列：1440×1000、1024×768、390×844 均无横向溢出、控制台错误或页面错误；视图当前项、详情跳转和首页五张封面可见性通过。
- 普通动态效果创建 9 条临时数据验证错落布局、真实封面/占位和详情跳转；减少动态效果创建 6 条复核完整内容与全页截图。ID 620–634 均在 `finally` 清理，8080 端口在测试后释放。

后续任务：

- M12C 只处理坏封面运行时回退、320–1440px/200% 缩放、键盘路径、减少动态效果和最终性能/可读性；不扩展数据库或凭据型服务。
- M12B 稳定后创建单一目的本地提交，不推送。

### 2026-08-11：M12C 响应式、无障碍与运行韧性收尾

开发范围：

- 首页档案墙、收藏三视图、详情页和书籍/剧集资料候选的真实图片统一预置 `data-cover-image` 与 `data-cover-fallback`。共享脚本同时处理后续 `error` 和监听前已失败的图片，失败时隐藏图片、显示稳定类型占位；服务端继续只校验 URL 格式，不主动请求用户 URL。
- 新增表单补齐步骤语义和完成反馈，自动填写触发器/原生 dialog 增加明确关联与可访问名称，关闭目标扩为 44px；脚本可用时底部保存/取消操作在长表单中保持可达。
- 增加无 JavaScript 基础路径：隐藏无效的 dialog 打开与重试触发器，提供普通 `POST /items/smart-fill` 文本表单，显示三类专属面板，并恢复移动端“添加条目”导航。
- 修复紧凑列表在 940/720px 被通用网格覆盖、320px 筛选/视图切换/长文本布局、移动导航目标高度、首页展墙键盘聚焦层级和焦点环；为强制色彩模式恢复系统焦点描边。
- `prefers-reduced-motion` 除压缩时长外，进一步取消按钮、卡片、封面和书架的悬停位移/缩放，同时保留必要的静态错落构图。
- Controller/静态资源测试由装饰 class 断言收敛到 `data-*`、ARIA、无 JavaScript 和 CSS 降级契约；没有引入 Node 测试运行器、前端框架或新依赖。

验证结果：

- Node 语法检查与 `git diff --check` 通过；定向 `HomeControllerTests,CollectionItemControllerTests,MetadataControllerTests,HelpControllerTests` 38 个测试全部通过。
- 按 KI-005 的本机回环测试库 URL 运行 `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：114 个测试全部通过，成功生成可执行 JAR。
- Edge/Chromium 真实应用矩阵覆盖 1440×1000、1024×768、720×900（200% 缩放等效）、390×844、320×640；首页、三种收藏视图、详情、新增表单和帮助页均无横向溢出、控制台错误或页面错误。
- 运行时坏图回退在首页、沉浸陈列和详情通过；移动菜单与 dialog 的 Enter/Escape/焦点归还、表单步骤、无 JavaScript 降级、减少动态效果、键盘展墙焦点和固定保存操作均通过。
- 临时条目 ID 685–690 全部删除并以详情 404 复核；开发库未触碰，测试应用进程已停止，8080 端口释放。截图和日志只在忽略的 `target/` 中用于验收，没有进入提交。
- 首次 HTTP 创建脚本因 Servlet `;jsessionid` 路径断言过严而中断，遗留 ID 685 随后清理；一次语义测试因 HTML 属性顺序断言过严失败，改为顺序无关的模式后重跑通过。两者均为验收/测试实现问题，不是应用回归。
- 首次收尾提交推送后的独立复核发现无 JavaScript 回填结果页仍显示无动作的“修改原文并重试”按钮；补充隐藏规则与静态契约后重新执行定向、完整测试和打包，再以独立小提交同步。
- 无数据库表、列、Flyway、Maven 依赖、环境变量、外部网络服务或密钥变化；远程封面回退保持浏览器端最小安全边界。

收尾与交接：

- 用户明确要求 M12 完成后检查本地代码、文档和运行状态并上传；M12C 代码、测试与交接文档作为同一目的提交保存，随后使用普通 `git push origin main` 同步，不改写历史。
- M12 标记 `DONE`。推送后复核本地 HEAD、`origin/main` 和干净工作区；任务在该检查点暂停，等待后续指令，不自动开始新里程碑。

### 2026-08-11：M13 全站效率与精细交互

阶段边界：

- 用户要求恢复开发并继续提升效率、动效和高级感；M13 选择不改数据库、无外部依赖的全站快捷导航，沿用 M12“玻璃只承载悬浮功能层”的边界。
- Spotlight 初版以 `28047e3 feat: add global spotlight navigation` 保存并同步。用户随后明确：完整 M13、M14 各自才是一个需要暂停的阶段，不再以字母子阶段为等待点。因此 `28047e3` 只作为中间检查点，本轮继续完成整个 M13。

开发范围：

- 公共头部新增“快速前往”按钮与可访问原生 `dialog`，集中提供首页、收藏库、添加条目、外部资料、标签、数据管理和使用帮助七个本地入口。
- `app.js` 新增 `setupCommandPalette`：支持 `Ctrl+K` / `Command+K`、中文/英文关键词、连续与子序列模糊匹配、结果计数、上下方向键、Home/End、单一结果 Enter、Escape/背景/关闭按钮退出和原焦点归还。
- 只有 JavaScript 与 `dialog.showModal()` 可用时才增加 `command-ready` 并显示触发器；无 JavaScript 和旧浏览器继续使用完整主导航，不留下死按钮。
- `app.css` 加入暖色 Spotlight 功能玻璃、实体结果卡、暗化背景、短促入场、移动端布局、44px 操作目标，以及减少动态效果和强制色彩降级。
- 无静态入口命中时显示单一“在收藏库中搜索”命令，将原始查询安全编码到现有 `/items?keyword=` 路由；命中静态入口时仍优先展示确定性命令，避免结果重复。
- `sessionStorage` 在当前浏览器会话内保存最多四个真实条目详情路径和截断标题，面板显示最多三个非当前条目。记录逻辑只在 `page-detail` 生效，兼容 Servlet `;jsessionid` URL 重写，404 页面不会污染最近条目；动态标题全部通过 `textContent` 构造。
- Home/Help WebMvc 测试增加稳定语义、共享 JS/CSS 初始化与降级标记断言；测试总数保持 114。

验证结果：

- JavaScript 语法、`git diff --check` 与定向 `HomeControllerTests,HelpControllerTests` 通过：4 个测试，0 失败、0 错误。
- 按 KI-005 的本机回环测试库 URL 执行 `.\mvnw.cmd test`：114 个测试全部通过；`.\mvnw.cmd package`：114 个测试通过并生成可执行 JAR。
- Edge/Chromium 覆盖 1440×1000、390×844、320×640：快捷键打开、输入聚焦、`bkp` 子序列命令、无命中词收藏直搜、会话最近条目、方向键、单一结果 Enter、Escape/焦点归还、44px 和无横向溢出全部通过。
- 单独验证 `prefers-reduced-motion` 下无面板入场动画，以及禁用 JavaScript 时触发器隐藏、主导航可用。桌面/移动截图在动画结束后目视确认层级、对比度和内容密度正常。
- 浏览器验收最初两次失败来自检查脚本契约：一次误查不存在的 `is-selected` class，另一次因 PowerShell 5.1 管道把中文测试字面量转为问号；改为真实焦点断言和 ASCII 别名后通过。另将自动 favicon 404 与浏览器取消 View Transition 的已知噪声从应用错误中分离，非 favicon 的 HTTP/控制台/页面错误仍为零。
- 最近条目运行验收首次因创建后的 URL 含 `;jsessionid` 而揭示路径未归一化，随后新增 `currentItemPath()` 规范化并用真实创建→详情→首页链路重跑通过。另一次失败来自服务仍缓存修改前静态资源，重启后通过；两次失败所建临时数据均在 `finally` 或显式清理。
- 临时条目 ID 916–919 全部删除并逐一返回 404；开发库未触碰。数据库结构、Flyway、Maven 依赖、环境变量、外部服务和密钥均未变化，应用进程停止且 8080 端口释放。

收尾与交接：

- M13 最终代码、测试和全部相关文档作为完整里程碑提交保存，并按用户授权普通推送到 `origin/main`；禁止强推和历史改写。
- 推送后复核本地/远程 SHA 和干净工作区。M13 标记 `DONE`，任务只在完整里程碑边界暂停，不自动开始 M14。

### 2026-08-11：M14 昼夜档案室主题系统

阶段边界：

- 用户要求继续下一阶段，并保持完整 M13、M14 作为保存、上传和暂停单位；本轮只完成 M14，不拆分字母子阶段，也不自动进入 M15。
- M14 选择不改数据库、无外部依赖的全站主题系统，继续遵守 M12“实体内容层 + 玻璃功能层”的设计边界。

开发范围：

- 新增 CSS 前同步加载的 `static/js/theme-init.js`：读取 `mediashelf.theme`，只接受 `system/light/dark`，在首帧前设置根元素主题、偏好和 `color-scheme`；存储不可用时回退系统偏好。
- 公共头部新增渐进式主题控制，显示跟随系统、日间档案室或夜间档案室；`app.js` 负责三态循环、本地保存、系统偏好实时监听、可访问名称和控制文案。
- 支持原生 View Transition 时，从主题控制中心以圆形短促展开；转场覆盖层不拦截快速连续点击。减少动态效果时直接切换，强制色彩使用系统按钮与焦点轮廓。
- `app.css` 增加夜间 token 和全站组件覆盖：环境光、共享导航、Spotlight、筛选、卡片、表单、固定保存栏、帮助、资料、标签、时间线、错误页、状态和原生控件都保持对比，不使用简单反色或内容卡片全面玻璃化。
- 15 个完整 Thymeleaf 模板统一在主样式前加载主题初始化，并增加本地 `favicon.svg`；无 JavaScript 时主题控制保持隐藏，日间页面与完整导航继续可用。
- `HelpControllerTests` 增加主题控制、初始化脚本、CSS 转场/夜间规则和 SVG 静态资源契约；测试总数保持 114。

验证结果：

- bundled Node 对 `app.js` 与 `theme-init.js` 语法检查通过；模板审计为 15/15；`git diff --check` 通过。
- 定向 `HelpControllerTests` 2 个测试通过；按 KI-005 的本机回环测试库 URL 执行 `.\mvnw.cmd test`：114 个测试全部通过。
- `.\mvnw.cmd package` 运行两轮，最终 CSS 修正后仍为 114 个测试通过并生成可执行 JAR。
- 最终打包 JAR 连接本机开发库只读运行，Edge/Chromium 在 1440×1000、390×844、320×640 覆盖首页、收藏库、新增、标签、数据、资料、帮助和 404；三态初始化、跨页持久化、系统偏好实时变化、快速连续切换、44px 目标和横向溢出全部通过。
- 单独验证减少动态效果、强制色彩和无 JavaScript；桌面/移动截图目视确认夜间实体内容、暖色功能玻璃、表单与固定操作层级正常。非预期控制台/页面错误为零。
- 视觉复核发现夜间固定保存栏选择器把根元素 `.has-js` 误写成后代，修正为同根选择器；快速连点验收发现 View Transition 覆盖层会短暂拦截下一次操作，补充 `pointer-events: none` 后重打包并通过。
- 本阶段不创建或修改收藏、标签、体验记录等持久数据；数据库结构和 Flyway 保持 V1–V3。没有 Maven 依赖、环境变量、外部服务或密钥变化；应用停止且 8080 端口释放。

收尾与交接：

- M14 代码、测试、产品/用户/计划/决策/验证/状态/交接文档作为同一里程碑提交保存，并按用户授权使用普通 `git push origin main` 同步，不改写历史。
- 推送后复核本地/远程 SHA、干净工作区、敏感文件和端口状态。M14 标记 `DONE`，任务在完整里程碑边界暂停，不自动开始 M15。

### 2026-08-11：M15 年度时光回廊

阶段边界：

- 用户要求继续下一阶段，并保持完整 M13/M14 级里程碑作为保存、上传和暂停单位；本轮只完成完整 M15，不拆分字母子阶段，也不自动进入 M16。
- M15 选择复用既有收藏、完成日期和体验记录构建只读年度叙事，不修改数据库、不引入外部服务或前端框架。

开发范围：

- 新增 `AnnualReviewController` 与 `/review?year=`；首页主操作、帮助页地图和 Spotlight 命令均增加年度回顾入口。
- `CollectionItemRepository` 增加年度完成/入藏查询与入藏年份查询，`ExperienceLogRepository` 增加年度记录查询与记录年份查询；查询均限制在单个自然年，体验记录用 `EntityGraph` 同步取得条目。
- 新增 `AnnualReviewService` 和年度模型：安全收敛请求年份，合并可选年份，计算入藏/完成/记录数量、评分均值、四类型计数、12 月节奏、最多 8 件评分优先精选，以及最近 24 个入藏/完成/记录合并时刻。
- 新增完整年度模板与 M15 CSS：深墨蓝年度舞台、轨道年章、叠层指标、月度光柱、类型星图、横向精选胶卷和纵向时间线；日间/夜间、坏封面、320–1440px、减少动态效果、强制色彩与无脚本均有降级。
- 新增 `AnnualReviewServiceTests` 2 个、`AnnualReviewControllerTests` 2 个，并扩展 Home/Help 入口契约，测试总数从 114 增至 118。
- 更新 README、用户说明、产品设计、计划、技术决策 TD-020、验证 V-022、当前状态与跨平台交接。

验证结果：

- 定向 `AnnualReviewServiceTests,AnnualReviewControllerTests,HomeControllerTests,HelpControllerTests`：8 个测试全部通过。
- `.\mvnw.cmd test`：118 个测试全部通过；Spring Boot 上下文、Spring Data 查询解析、MySQL 8.4 和 Flyway V1–V3 正常。
- `.\mvnw.cmd package`：118 个测试全部通过并生成可执行 JAR。
- 打包 JAR 显式连接独立 `media_game_collection_test`，创建四种媒体临时样本与两条体验记录；Edge/Chromium 在 1440×1000、1024×768、390×844、320×640 验证年度指标、月份、类型、精选、时间线、坏图、入口、空年份、主题和根级横向溢出，最终非预期控制台/页面错误为零。
- 日间桌面与 320px 夜间长截图目视通过；减少动态效果下循环动画关闭，无 JavaScript 下年份选择、统计与链接仍可用。
- 首轮打包应用只设置 `test` profile，但测试资源不进入 JAR，因此误连开发库；当轮临时样本已由脚本回收并确认不存在，随后停止进程。最终验收使用显式 `spring.datasource.url` 指向独立测试库。浏览器脚本还修复了 `browser.request` API 误用和 `;jsessionid` ID 解析过严，两者均为验收脚本问题，不是业务回归。
- 最终四条临时收藏及其体验记录全部删除；验收应用停止，8080 端口释放。数据库结构与 Flyway 保持 V1–V3；没有新增依赖、环境变量、外部请求或密钥。

收尾与交接：

- M15 代码、测试和全部相关文档作为完整里程碑提交保存，并按用户授权使用普通 `git push origin main` 同步，不强推、不改写历史。
- 推送后复核本地/远程 SHA、干净工作区、敏感文件和端口状态。M15 标记 `DONE`，任务在完整里程碑边界暂停，不自动开始 M16。

### 2026-08-11：M16 今日策展厅

#### 范围与实现

- 按用户授权开始完整 M16，并允许在里程碑保存同步后继续 M17。
- 新增 `DiscoveryService`/`DiscoveryShelf` 与 `/discover`：使用日期和归一化种子稳定选出主推，并从既有状态、完成日期和评分整理继续、重逢、待评分及随机书架。
- 首页、帮助地图与 Spotlight 增加入口；完整策展模板采用聚光舞台、横向画廊、编辑清单和书脊装置，复用主题、坏图、键盘、强制色彩、无脚本与减少动态效果边界。
- 无数据库、Flyway、依赖、环境变量、外部服务或密钥变化；决策记录为 TD-021。

#### 验证

- 定向 8 个测试通过；`.\mvnw.cmd test` 与 `.\mvnw.cmd package` 均为 122 个测试通过。
- 打包 JAR 显式连接独立测试库，8 件临时样本验证种子稳定/变化、四组策展、坏封面、空收藏、日夜主题、1024/390/320px、减少动态效果、无 JavaScript、控制台与根级溢出；全部通过。
- 临时数据已清理，应用停止，8080 端口释放；桌面日间与 320px 夜间长截图目视通过，未提交截图、日志或本机配置。

#### 保存与后续

- M16 代码、测试和相关文档作为单一里程碑提交并普通推送；完成同步复核后继续 M17 收藏星图。

### 2026-08-11：M17 收藏星图

#### 范围与实现

- 新增 `ConstellationService`、关系模型、`ConstellationController` 与 `/constellation`；Repository 以 `EntityGraph` 读取标签，节点上限 24、航线上限 36、Top 标签上限 8。
- 作品按媒体类型进入稳定四象限，共享标签形成主航线，同媒体形成辅助轨道；服务端渲染 SVG、详情节点和双列文字索引。
- `app.js` 增加媒体筛选、实时数量、悬停/聚焦关系高亮与 Escape 复位；筛选控件仅在脚本增强成功时出现。
- 新增档案宇宙视觉、日夜/窄屏/减少动态效果/强制色彩降级，并在首页、帮助和 Spotlight 增加入口。
- 无数据库、Flyway、依赖、环境变量、外部服务或密钥变化；决策记录为 TD-022。

#### 验证与修正

- 定向 8 个测试通过；`.\mvnw.cmd test` 与 `.\mvnw.cmd package` 均为 126 个测试通过。
- 打包 JAR 显式连接独立测试库，创建 12 件四类型样本和 3 个标签，形成 26 条航线；媒体筛选、数量、聚焦关系、Escape、坏图、索引、Top 标签、1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台与根级溢出全部通过。
- 首轮无脚本 320px 发现断点规则误让筛选控件出现，修正为 `.has-js` 同类选择器后重打包通过；视觉复核后增强航线宽度，再次完整重跑通过。
- 临时条目和标签全部清理，测试应用停止且 8080 释放；截图、日志和浏览器脚本未进入受跟踪文件。

#### 保存与暂停

- M17 代码、测试和全部相关文档作为完整里程碑提交并普通推送；同步复核后暂停，等待用户指令。

### 2026-08-11：M18 主题展厅

#### 范围与实现

- 新增 `ExhibitionService`、`ExhibitionHall`、`ExhibitionRoom`、`TagExhibition`、`ExhibitionMediaCount`、`ExhibitionController` 与 `/exhibitions`、`/exhibitions/{tagId}`；直接从现有标签多对多关系派生只读展览。
- 大厅保留空标签，统计去重作品和标签连接，按展厅提供最多 4 件最近作品、媒体种类与平均分；单展厅提供最多 6 件评分优先焦点作品、四媒体构成、完成数、平均分和完整目录。
- 新增私人博物馆式大厅/详情模板与日夜样式；`app.js` 提供媒体筛选、实时可见数和 Escape 复位，控件仅在脚本增强成功时出现。首页、标签管理、收藏星图、帮助与 Spotlight 增加互通入口。
- Repository 增加按标签 ID 携带标签集合的更新倒序查询；`TagFrequency` 补充标签 ID，让星图 Top 标签可直接进入展厅。
- 无数据库、Flyway、依赖、环境变量、外部服务或密钥变化；决策记录为 TD-023。

#### 验证与修正

- `ExhibitionServiceTests`、`ExhibitionControllerTests` 及 Constellation/Home/Help/Tag 回归共 18 个定向测试通过。
- `.\mvnw.cmd test` 与 `.\mvnw.cmd package` 均为 130 个测试通过，0 失败、0 错误，并生成可执行 JAR；仅保留已知 Mockito/Byte Buddy 非阻塞警告。
- 打包 JAR 显式连接独立测试库，创建 10 件四媒体样本和 3 个标签，形成 12 个标签连接；验证大厅 3/10/12 摘要、空展厅、坏图、单展厅 6 件作品、四媒体构成、BOOK 筛选、实时数量、Escape 复位和星图入口。
- Edge/Chromium 覆盖 1024/390/320px、日间与 320px 夜间、减少动态效果、无 JavaScript、控制台和根级横向溢出。首轮全页截图未滚动触发视口外 reveal，画面出现空白；这是验收脚本取证缺口，增加逐段滚动并断言所有展厅/作品可见后重跑通过，应用代码未依赖脚本才显示初始内容。
- 10 件临时条目和 3 个标签全部清理并通过页面复核无 M18 残留；验收应用停止，8080 端口释放。浏览器脚本、截图和日志均位于忽略的 `target/`，未进入提交。

#### 保存与暂停

- M18 代码、测试和全部相关文档作为完整里程碑提交，并按用户授权普通推送至 `origin/main`；不强推、不改写历史。
- 推送后复核本地/远程 SHA、干净工作区、敏感文件和端口状态。M18 标记 `DONE`，任务在完整里程碑边界暂停，等待下一条指令。

### 2026-08-11：M19 典藏年轮

#### 范围与实现

- 用户要求继续完整阶段；随后明确当前阶段完成后可自动继续，不再等待逐阶段确认。每个 M 阶段仍独立测试、文档、提交和普通推送。
- 新增 `ChronicleService`、`CollectionChronicle`、`ChronicleYear`、`ChronicleController` 与 `/chronicle`，把作品入藏、完成和体验记录合并为跨年份只读生涯档案。
- 全部事件参与精确年份摘要、首末时间、跨度和总数；页面只渲染最近 96 个事件。年份保留三类计数、相对强度和评分优先代表作品，并链接对应年度回顾；四媒体构成按作品去重统计。
- 新增同心年轮、生涯刻度、年份封面册、四媒体轨道和纵向事件线；`app.js` 提供事件筛选、实时数量和 Escape 复位。首页、年度回顾、帮助和 Spotlight 增加入口。
- `ExperienceLogRepository` 增加带 `collectionItem` 的全量倒序查询；无数据库、Flyway、依赖、环境变量、外部服务或密钥变化，决策记录为 TD-024。

#### 验证与修正

- Chronicle Service/Controller 与 AnnualReview/Home/Help 回归共 11 个定向测试通过；完整 `.\mvnw.cmd test` 和 `.\mvnw.cmd package` 均为 135 个测试通过，0 失败、0 错误，并生成 JAR。
- 系统 PATH 没有 Node；改用工作区自带 Node 对 `app.js` 执行 `--check`，语法通过。首次未加引号的 Maven 多类 `-Dtest` 参数被 PowerShell 解析为列表错误，正确加引号后测试通过，未涉及应用修正。
- 打包 JAR 显式连接独立测试库，创建 8 件四媒体样本和 2 条记录，形成 4 个年份、18 个事件；生涯 8/8/2/18 摘要、年份跳转、四媒体各 2、入藏/完成/记录筛选 8/8/2、Escape 和坏图通过。
- Edge/Chromium 覆盖 1024/390/320px、日间与 320px 夜间、减少动态效果、无 JavaScript、控制台和根级溢出；桌面与移动长截图目视通过。前两轮仅发现验收脚本使用错误主题存储键、以及未按消息来源过滤故意坏图的网络错误；修正脚本后完整矩阵通过，应用代码未变。
- 临时条目及级联记录全部清理，页面确认无 M19 残留；应用停止，8080 释放。浏览器脚本、截图和日志均在忽略的 `target/`，未进入提交。

#### 保存与后续

- M19 代码、测试和全部相关文档作为完整里程碑提交，并普通推送到 `origin/main`，不强推、不改写历史。
- 推送后复核同步、工作区、端口与敏感配置；随后直接进入 M20“作品对照室”。

### 2026-08-11：M20 作品对照室

#### 范围与实现

- 新增 `ComparisonService`、`ItemComparison`、`ComparisonProfile`、`ComparisonFact`、`ProfileFact`、`ComparisonController` 与 `/compare`；仅按两个条目 ID 请求时生成只读对照，不保存结果或修改收藏。
- 公共刻度比较媒体类型、状态、评分、平台、开始/完成/入藏日期，跳过两侧都为空的行；书籍、影视、游戏分别映射自然的专属档案字段，避免跨类型空字段堆积。
- 标签在服务端分为共同、左侧独有和右侧独有；页面提供空库、单件、部分选择、重复选择和完整对照状态，未知条目沿用既有 404。
- 新增平行典藏柜视觉：双封面展台、中央轴、公共刻度账册、标签共鸣室和双档案实验台；首页、详情、帮助和 Spotlight 增加入口。
- `app.js` 只提供交换左右选择并重新提交、以及既有 reveal/坏图增强；无 JavaScript 时原生 GET 表单和全部对照内容仍可用。无数据库、Flyway、依赖、环境变量、外部服务或密钥变化；决策记录为 TD-025。

#### 验证与修正

- Comparison Service/Controller 与 CollectionItem/Home/Help 回归共 38 个定向测试通过；完整 `.\mvnw.cmd test` 和 `.\mvnw.cmd package` 均为 140 个测试通过，0 失败、0 错误，并生成 JAR；工作区 Node `--check app.js` 通过。
- 打包 JAR 显式连接独立测试库，创建一件书籍、一款游戏和 3 个标签；验证详情预选、双选择提交、公共刻度、两类专属档案、标签交集/差集、坏封面、一键交换、重复选择、首页/帮助/Spotlight 入口。
- Edge/Chromium 覆盖 1440/1024/390/320px、日间桌面、320px 夜间、减少动态效果、无 JavaScript、根级横向溢出和控制台；全部通过。长时间戳标题同时验证了长标题换行。
- 首轮浏览器命令误用 `browser.request`，异常后 Windows 子进程未随外层超时退出；仅终止命令行明确属于 M20 验收的 Node/Edge 进程。修正为 Playwright `request.newContext()` 后功能矩阵通过。首次截图自动滚动过快导致未触发视口外 reveal，改为逐元素滚动并断言全部 `is-visible` 后重新截图，桌面/移动视觉通过。
- 两件临时条目和 3 个标签由 HTTP 删除并复核无 M20 条目残留；测试应用停止且 8080 端口释放。浏览器脚本删除，截图留在忽略的 `target/`，未进入提交。

#### 保存与项目边界

- M20 的 27 个代码、测试和职责文档文件已精确暂存，`git diff --cached --check` 通过。首次提交尝试曾因受管环境无法创建 `.git/index.lock` 失败；2026-08-11 16:02 权限恢复后，事实校准文档已重新纳入暂存，本文件所在 `feat: complete M20 collection comparison room` 提交负责完成本地保存。
- GitHub 网络仍有独立故障：系统 DNS 返回的 `github.com` 节点对 Git HTTPS 超时或重置；GitHub API 和 SSH-over-443 端口可达，但本机没有 GitHub SSH 公钥。远程因此暂留 M19 `f52649a`，本地提交后预计领先 1；不更改认证方式、不强推、不改写历史，网络恢复后仅执行普通 `git push origin main`，闭合前不开始 M21。
- 本地 M20 提交最终创建为 `004e033`；随后普通 `git push origin main` 在网络恢复窗口成功，将 `f52649a..004e033` 快进同步。另以本同步状态文档提交校准 CURRENT_STATUS、HANDOFF 与 VERIFICATION，并再次普通推送；最终 SHA 与工作区状态以 Git 复核为准。

### 2026-08-11：M21 体验航程台

#### 范围与实现

- 用户在 M20 完整同步后明确要求继续。将 M21 定义为单一只读产品目标：新增 `JourneyService`、`JourneyDashboard`、`JourneyItem`、`JourneyController` 与 `/journeys`，复用既有状态和类型详情，不新增表、迁移、依赖、外部请求或凭据。
- 活动航程只收纳 `IN_PROGRESS`/`ON_HOLD`。书籍当前/总页数、剧集当前/总集数和显式游戏百分比可换算统一刻度；电影、缺少分母和只有游玩时长的记录保留原始文字，不进入可测均值或 75%–99% 临近完成计数。
- 服务端生成四项摘要、最高可测进度焦点、全部活动航程和最近六件完成作品。每张卡片提供更新进度与详情入口；空收藏和无活动航程均有直接下一步。
- 页面采用深海航程控制台、雷达扫描、暖金信号、玻璃仪表、封面焦点、进度环和抵达清单；日夜主题、坏图、减少动态效果、强制色彩、无脚本和窄屏均有降级。
- `app.js` 增加状态/媒体类型可逆筛选、数量播报和 Escape 复位；共享 reveal 覆盖航程首屏与章节。首页、帮助和 Spotlight 增加入口，命令数由 13 增至 14。决策记录为 TD-026。

#### 验证与修正

- Journey Service/Controller 与 Home/Help 回归定向测试 9 个通过；共享 reveal 修正后 Help/Journey 资源与页面回归 4 个通过。工作区自带 Node 对 `app.js` 执行 `--check` 通过。
- 首次完整测试因既有 KI-005 `Public Key Retrieval is not allowed` 失败；仅对当前进程设置指向 `127.0.0.1` 独立测试库的 JDBC URL 后，`.\mvnw.cmd test` 与 `.\mvnw.cmd package` 均为 145 个测试通过，0 失败、0 错误，并生成可执行 JAR。公共配置未修改。
- 打包 JAR 显式连接独立测试库，临时创建书籍 225/300、剧集 3/12、游戏 80%、无刻度电影四条活动航程和一件最近完成作品；摘要 3/1/2/60%、焦点、原始文字、筛选/数量/Escape、入口和坏图全部通过。
- Edge/Chromium 覆盖 1440/1024/390/320px、日间与 320px 夜间、减少动态效果、无 JavaScript、reveal、控制台和根级横向溢出。首次长截图暴露手动 `data-reveal` 区块未进入共享观察器的真实问题，补齐选择器后完整重跑并目视通过；随后仅修正截图脚本对隐藏 Spotlight 和故意坏图的过严断言。
- 临时样本经 HTTP 全部清理，页面复核无 M21 前缀残留；应用停止，8080 释放。临时浏览器脚本删除，截图留在忽略的 `target/`，未进入提交。

#### 保存与后续

- M21 代码、测试和全部相关职责文档由本文件所在 `feat: complete M21 experience journey desk` 里程碑提交统一保存并普通推送；不强推、不改写历史。
- 推送后复核本地/远程 SHA、干净工作区、敏感配置和端口状态。当前没有已定义的 M22；继续时先建立单一范围与验收矩阵。

### 2026-08-11：面向人员与大模型的项目交接增强

#### 范围

- 用户要求为后续转交其他开发者或大模型精修提供项目梗概、文件职责、阅读方式和接收指南。本轮不建立 M22，不修改产品代码、数据库、依赖或业务规则。
- 直接扩展既有 `docs/HANDOFF_GUIDE.md`，避免创建职责重叠的新交接文档。新增项目定位与技术/视觉边界、代码/用户数据/凭据分离交付、推荐交接包、角色化阅读路径，以及根目录、职责文档、Java 分层、只读叙事模型、外部资料、资源模板和全部测试文件的职责地图。
- README 增加明确交接入口；CURRENT_STATUS 校准 M21 实际提交 `1b0bac9` 和准确下一步；KNOWN_ISSUES 补记 M21 Git 直连未继承 Windows 系统代理的复发与安全处理边界。

#### 验证与保存

- 对 Markdown 相对链接、受跟踪文件清单、文档职责和敏感模式执行静态检查：指南覆盖 151 个受跟踪源码/配置/测试文件名，本地相对链接无缺失目标，`git diff --check` 无空白错误，敏感令牌/私钥模式无命中。
- 按仓库规范重新执行 `.\mvnw.cmd test` 与 `.\mvnw.cmd package`，145 个测试全部通过，0 失败、0 错误，JAR 生成成功；仅保留已知 KI-001 警告。
- 文档差异以单一目的提交保存并普通推送；不提交用户数据、`.env`、`target/`、截图、日志或机器专属代理配置。

### 2026-08-11：前端视觉精修（无里程碑编号独立批次）

#### 范围与实现

- 用户要求在 M0–M21 已完成基础上降低"AI 味"，使界面更接近真实产品，策略为"华丽但克制"：私人典藏馆 / 归档室氛围。本轮不新增产品功能、不修改业务逻辑、不变更数据库、不引入外部服务。
- **首页 `index.html`**：footer 由单行文字改为 `.footer-inner` flex 布局 + `.footer-brand` + `.footer-links`（使用帮助 / 数据管理）。
- **`app.css` — 按钮系统**：hover 提升 -2px + 分层阴影，`:active` 按压 `scale(.975)` + 时间缩短至 .08s，各变体（primary / secondary / danger）独立阴影层次。
- **`app.css` — `.hero-explore`**：新增导航芯片组样式（pill、hover 上浮、copper 高亮），含 `data-theme="dark"` patch。
- **`app.css` — `item-card`**：新增 `--card-accent-rgb` 变量，hover 时边框颜色由媒体类型决定；新增顶部 3px `::after` 彩条，随 hover 从左展开。
- **`app.css` — `feature-card`**：新增 hover 过渡（上浮 -3px + 铜色边框 + 阴影），`.feature-icon` 加过渡。
- **`app.css` — `collection-list`**：hover 改为斜向滑动 `translateX(4px) translateY(-1px)`。
- **`app.css` — `view-switcher`**：active pill 加深阴影，hover / active 态分离，最小高度收紧。
- **`app.css` — `detail-cover`**：改为 `position: sticky; top: 98px`，hover 加深阴影；`metadata-list dt` 改为全大写 + 字距排版。
- **`app.css` — `notes-section`**：铜色左边框收为 3px + 圆角右侧，hover 暖色背景。
- **`app.css` — `form-steps li`**：加 `border: 1px solid transparent` + 过渡，`.is-current` 新增阴影提升。

#### 验证与保存

- `.\mvnw.cmd test`：145 个测试，0 失败、0 错误，BUILD SUCCESS；无业务逻辑、数据库结构或 Thymeleaf 属性变更。
- 玻璃态仅用于允许范围（Header、Spotlight、filter-bar、Dialog 等），内容卡与表单区无 `backdrop-filter`。
- 改动以 `style: frontend polish` 提交 `72ab242` 普通推送至 `origin/main`，不强推、不改写历史。

### 2026-08-11：配色重构与鼠标特效清理

#### 范围与实现

- 用户明确：现有配色"AI味太浓"，深色模式蓝绿色调不协调；要求深色模式参照"宁静的书房"、浅色模式参照"明亮的海边别墅"；取消鼠标光晕与卡片 3D 倾斜特效；减少色块应用。
- **配色 token 浅色模式（`:root`）**：`--paper` 改为更中性沙色 `#f8f6f1`，`--surface` 改为纯白 `#ffffff`，`--ink` 改为中性黑 `#18181b`（去蓝绿），`--navy` 改为纯净海洋蓝 `#1b4f6e`，`--copper` 调整为更鲜亮的赤陶 `#b5633a`，`--muted`、`--line` 等同步调整。
- **配色 token 深色模式（`:root[data-theme="dark"]`）**：`--paper` 改为暖棕 `#1a1410`，`--surface` 改为深棕 `#201611`，`--ink` 改为羊皮纸白 `#f0e8d8`（去蓝绿），`--navy` 改为鼠尾草绿 `#6b8f72`（替代冷钢蓝 `#345967`），`--copper` 改为琥珀金 `#c8922a`，`--copper-dark` 改为蜂蜜金 `#e8b86d`，`--line` 改为暖棕 `#3a2e24`，`--glass` / `--glass-strong` 使用暖色底。
- **深色模式组件覆盖**：全部 `data-theme="dark"` 规则中冷色调引用（`rgba(214,229,228,...)`, `rgba(25,40,45,...)`, `#0d171b`, `#34474d`, `#314f58`, `#42565c`, `#111f24`, `rgba(9,24,30,...)` 等）替换为对应暖棕色系；覆盖范围包括 hero、header、nav、panels、filter-bar、form-inputs、buttons、item-card、badges、dialogs、review、discovery、constellation、exhibition 等所有深色区块。
- **`stat-card-primary`**：移除 navy 渐变背景和白色文字，改为白底 + 左边框 navy accent，与其他卡片视觉层次一致。
- **Badges**：`badge-type` 由填充型改为极浅底色 + 彩色边框；各媒体类型 badge 由重色块改为半透明底 + 细边框。
- **`item-card` 光晕/倾斜**：CSS 端 `::before` spotlight 设为 `display:none`，移除 `.can-tilt` 倾斜变换，hover 改为简洁阴影提升。
- **鼠标特效 JS 清理**：删除 `setupPointerLight()`（`--pointer-x/y` 追踪）和 `setupTiltCards()`（3D tilt + `--card-light-x/y`）函数体及其在 `init()` 中的调用，函数不再存在于 `app.js`。
- **`body::before` 深色模式**：从动态鼠标跟踪渐变改为静态双角暖光（顶左琥珀、底右鼠尾草），与浅色模式静态渐变保持一致。
- **零散硬编码**：`archive-volume` 背景 `#314f58` 改为暖棕 `#3d2c1e`；review ambient 深色引用 `rgba(9,24,30,.12)` 改为 `rgba(20,12,8,.12)`。

#### 验证与保存

- `.\mvnw.cmd test`：**145 个测试，0 失败、0 错误，BUILD SUCCESS**；纯 CSS/JS 变更，无业务逻辑、数据库结构或 Thymeleaf 属性变更。
- 改动以 `style: dark mode warm study palette + remove mouse glow/tilt effects` 提交 `ce39d3d` 普通推送至 `origin/main`，不强推、不改写历史。

### 2026-08-11：页面切换动效与主题白闪修复

#### 范围与实现

- 用户要求站内页面切换不再直接闪过，并指出切页时可能短暂露出白底。本轮保持 Spring MVC/Thymeleaf 普通导航，不改业务路由、数据库、依赖或表单行为。
- 保留既有 `@view-transition { navigation: auto; }` 和条目封面/标题具名转场，重新设计根页面节奏：旧页 0.26 秒淡出并轻微上移，新页 0.52 秒从下方淡入归位。
- 为 `html`、`::view-transition` 和根过渡组设置当前主题的 `--paper` 背景；主题初始化与运行时切换同步写入根背景色，避免根快照透明时露出浏览器默认白色画布。
- `theme-init.js` 使用 `pageswap` 能力检测标记降级环境；`app.js` 对站内普通链接提供 0.18 秒退出动画，明确跳过外部链接、下载、新窗口、修饰键点击和同页锚点。
- `prefers-reduced-motion` 下原生和降级动画均关闭，降级脚本不增加导航等待。新增 Help 静态资源契约，锁定主题背景、原生转场层和降级路径。

#### 验证

- bundled Node 对 `app.js`、`theme-init.js` 执行 `--check`，语法通过；`HelpControllerTests` 2/2 通过。
- 使用 KI-005 规定的本机回环独立测试库执行 `.\mvnw.cmd package`：145 个测试通过，0 失败、0 错误，生成最新可执行 JAR。
- 打包 JAR 连接独立测试库、端口 18086：Edge/Chromium 1280px 深色首页→收藏库的 `pageswap` 与 `pagereveal` 均携带原生 View Transition；切页前后根背景均为 `rgb(26, 20, 16)`，无控制台错误和横向溢出。
- 390px 模拟缺少 `pageswap`：旧页 `fallback-page-leave` 正常生效，约 180ms 后进入收藏库；目标页无横向溢出。减少动态效果模拟中动画为 `none` 且导航无脚本人为延时。
- 初次降级 smoke 在 390px 直接点击折叠导航链接而超时，改用可见首页主操作后通过；这是验收脚本选择器问题，不是应用回归。应用进程已停止，18086 端口释放，没有创建或修改业务数据。

#### Git 与后续

- 当前基线为 `9baa984`；本轮代码、测试和文档尚未提交、尚未推送。下一步是用户验收视觉节奏后按明确授权提交，或继续微调动画时长与位移。
