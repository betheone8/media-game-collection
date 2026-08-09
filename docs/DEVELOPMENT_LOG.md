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
