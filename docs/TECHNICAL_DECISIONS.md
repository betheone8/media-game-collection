# 技术决策记录

本文件只记录会影响后续实现和维护的重要决策。状态使用 `ACCEPTED`、`SUPERSEDED` 或 `PROPOSED`；普通命名和局部实现细节不在此记录。

## TD-001：采用服务端渲染的分层单体架构

- 日期：2026-08-08
- 状态：`ACCEPTED`
- 背景：项目面向个人使用，需要低部署复杂度，同时具备可维护的页面和业务分层。
- 考虑方案：Spring MVC + Thymeleaf 单体；REST API + Vue/React；微服务。
- 决策：使用 Java 21、Spring Boot 4.1.0、Spring MVC、Thymeleaf、Spring Data JPA 和 MySQL 构建服务端渲染单体。
- 理由：与现有工程一致，开发和部署成本低，足以承载单用户收藏管理需求。
- 影响：页面和后端在同一应用中交付；不引入 Vue、React、Redis 或微服务。
- 调整条件：只有产品明确需要独立客户端或外部 API 时才重新评估。

## TD-002：使用 CollectionItem 统一公共属性

- 日期：2026-08-08
- 状态：`ACCEPTED`
- 背景：四类媒体共享标题、状态、评分、日期和个人记录，但后续又存在不同专属字段。
- 考虑方案：每类媒体完全独立实体；单表保存所有字段；统一公共实体并关联专属详情。
- 决策：`CollectionItem` 保存公共字段；类型专属详情在 M5 使用一对零或一关系拆分，不把大量专属可空字段堆入公共表。
- 理由：当前 M1 保持简单，同时为后续清晰建模留出空间。
- 影响：搜索和统计以 `CollectionItem` 为入口；专属详情必须校验与 `mediaType` 匹配。
- 调整条件：实现 M5 前复核关联拥有方、唯一约束和类型切换策略。

## TD-003：枚举与实体时间戳的持久化方式

- 日期：2026-08-08
- 状态：`ACCEPTED`
- 背景：枚举顺序变化不能破坏历史数据，创建与更新时间需要稳定维护。
- 考虑方案：枚举序号或字符串；Spring Data 审计或 JPA 生命周期回调。
- 决策：`MediaType` 和 `CollectionStatus` 使用 `EnumType.STRING`；`createdAt` 和 `updatedAt` 使用 `@PrePersist`、`@PreUpdate` 维护。
- 理由：字符串可读且不受枚举顺序影响；生命周期回调对当前单实体模型最简洁，无需额外审计配置。
- 影响：数据库保存英文枚举名称；页面负责中文显示。时间戳由实体维护。
- 调整条件：如果后续出现统一审计字段或多实体审计需求，可评估 Spring Data 审计。

## TD-004：分层和页面输入模型边界

- 日期：2026-08-08
- 状态：`ACCEPTED`
- 背景：后续表单将包含跨字段规则和类型专属区域，直接绑定 JPA 实体容易混入持久化细节并扩大可写字段。
- 考虑方案：Controller 直接操作 Repository 和实体；引入 Form/DTO 与 Service。
- 决策：Controller 负责请求、导航和页面模型；Service 承载事务与业务规则；Repository 只负责查询和持久化；复杂表单使用 Form/DTO。
- 理由：职责清晰，便于校验、错误回显和分层测试。
- 影响：M2 从 `CollectionItemForm`、Service 接口行为和 Web 流程开始，不把实体作为复杂页面的唯一输入模型。
- 调整条件：简单只读投影可以使用专用查询 DTO，不要求机械复制每个实体字段。

## TD-005：JPA 实体不使用 Lombok Data

- 日期：2026-08-08
- 状态：`ACCEPTED`
- 背景：JPA 实体自动生成 `equals`、`hashCode` 和 `toString` 可能受到延迟加载、可变主键和关联循环影响。
- 考虑方案：使用 Lombok `@Data`；只生成必要访问器；显式编写方法。
- 决策：`CollectionItem` 不使用 `@Data`，不自动生成实体的 `equals`、`hashCode` 和 `toString`。
- 理由：避免隐式行为和后续关联模型中的递归风险。
- 影响：实体只暴露明确需要的构造器和访问方法。
- 调整条件：如后续定义基于稳定业务键的实体相等性，需单独决策和测试。

## TD-006：敏感数据库配置只来自环境变量

- 日期：2026-08-08
- 状态：`ACCEPTED`
- 背景：项目需要连接本机 MySQL，但密码不能进入 Git 历史。
- 考虑方案：硬编码属性、本地配置文件、环境变量或外部密钥服务。
- 决策：公共配置使用 `spring.datasource.password=${MYSQL_PASSWORD}`，真实值只由运行环境提供。
- 理由：满足当前单机开发需要且不会提交敏感值。
- 影响：运行和现有集成测试需要设置 `MYSQL_PASSWORD`；示例只使用虚构占位符。
- 调整条件：未来部署环境提供密钥管理能力时可以替换注入机制，但仓库仍不得保存真实值。

## TD-007：表单校验集中在 Form DTO，服务层做防御性复核

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M3 需要标题、枚举、长度、URL、评分和完成/开始日期跨字段规则，且校验失败时必须在页面保留输入并显示原因。
- 考虑方案：Controller 内手写校验；只依赖数据库约束；使用 Bean Validation 与 `BindingResult`。
- 决策：使用 `jakarta.validation` 在 `CollectionItemForm` 声明规则；Controller 用 `@Valid` + `BindingResult`，失败时重渲染表单；`CollectionItemService` 对“完成日期不能早于开始日期”做防御性复核。
- 理由：声明式规则集中在表单模型，错误回显自然；服务层不依赖 Web 层也能保护业务不变量。
- 影响：新增 `spring-boot-starter-validation`；非法输入不再进入 Service；统一异常处理覆盖 400/404/500 友好错误页。
- 调整条件：M5 类型专属字段加入表单时，可拆分为分组校验或专属子 DTO。

## TD-008：动态组合查询使用 JpaSpecificationExecutor 与 Pageable

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M4 需要关键词、类型、状态任意组合查询，并支持多种排序和分页；固定派生方法无法覆盖所有组合。
- 考虑方案：为每种组合写 Repository 派生方法；使用 `@Query` 拼接；使用 `JpaSpecificationExecutor` + `Pageable`。
- 决策：Repository 增加 `JpaSpecificationExecutor<CollectionItem>`，Service 用 `Specification` 组装可选条件并配合 `PageRequest` 分页；排序值白名单化，未知值回退为 `updatedAtDesc`。
- 理由：组合条件由谓词列表线性扩展，分页和计数由 Spring Data 统一处理，避免方法爆炸和拼接 SQL 风险。
- 影响：`CollectionItemService.search(...)` 成为收藏库查询入口；非法枚举或页码由统一异常处理返回 400；标签筛选在 M6 加入标签关联后扩展 Specification。
- 调整条件：M6 标签筛选、M7 聚合统计若查询复杂度继续上升，可评估 `@EntityGraph` 或专用查询 DTO，不引入额外 ORM 框架。

## TD-009：类型专属详情采用一对一级联关联与孤儿删除

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M5 需要书籍、影视、游戏三类专属字段，且条目切换媒体类型时必须保持数据一致性。
- 考虑方案：公共表堆叠可空专属字段；三类独立实体但由 Service 手工增删；`CollectionItem` 与详情双向一对一并在父侧 `cascade = ALL` + `orphanRemoval = true`。
- 决策：详情表持有 `collection_item_id` 唯一外键；`CollectionItem` 通过 `mappedBy` 关联三类详情，父侧负责级联保存与孤儿删除；Service 按 `mediaType` 只保留匹配类型的详情并清除其他详情。
- 理由：JPA 自动维护创建、更新和删除闭环，避免手工清理残留详情；唯一外键从数据库层保证一个条目最多一种类型的详情。
- 影响：`collection_items` 查询会左连接三张详情表；详情全空时不创建记录；M6 若新增体验记录与标签，采用多对多/一对多关联，不受本决策影响。
- 调整条件：若查询性能成为问题，可将详情加载改为按需 `@EntityGraph`；数据库迁移在 M8 用 Flyway 收敛，目标结构见 `V5__add_type_detail_tables.sql`。

## TD-010：标签多对多、体验记录一对多，集合按需 EntityGraph 抓取

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M6 需要标签管理、按标签筛选和体验记录时间线；`open-in-view=false` 下懒加载集合会在视图层抛异常。
- 考虑方案：集合全部 `EAGER`；在查询层用 `@EntityGraph` 按需抓取；在视图中开启 OSIV。
- 决策：`CollectionItem` 与 `Tag` 使用多对多关联（`CollectionItem` 为拥有方）；与 `ExperienceLog` 使用一对多级联+孤儿删除；`CollectionItemRepository.findWithDetailsById` 用 `@EntityGraph(attributePaths = {"tags", "experienceLogs"})` 按需抓取，详情/编辑/更新/删除统一走该方法。
- 理由：列表分页查询不会因 EAGER 集合触发内存分页；详情场景显式抓取所需集合；删除条目时标签关联行和体验记录自动清理。
- 影响：标签名称唯一由数据库唯一约束与 Controller 重名检查双重保证；体验记录可按条删除；进度规则在表单和服务层双重校验。
- 调整条件：M7 聚合统计若需要按标签计数，可增加专用聚合查询；M8 Flyway 收敛时目标结构见 `V6__add_tags_progress_experience.sql`。

## TD-011：仪表盘聚合由 JPQL 查询加服务端分桶完成，图表用纯 CSS

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M7 需要首页收藏概览，所有展示值必须来自数据库真实查询，同时避免引入前端图表框架。
- 考虑方案：前端 JS 图表库；SQL 原生聚合；JPQL 聚合查询 + 服务端分桶。
- 决策：Repository 提供按类型/状态计数、按年完成计数、评分/平台列表和 Top 5 最近动态查询；`StatsService` 负责评分分桶、平台 Top N 和模型组装；页面用纯 CSS 条形展示。
- 理由：查询集中在数据层，统计口径可测试；评分分桶边界和平台排序逻辑在服务层可单测；不引入前后端分离或图表依赖。
- 影响：`HomeController` 每次首页请求执行若干轻量聚合查询；空库时展示引导空态；M8 引入 Flyway 不影响统计查询。
- 调整条件：若统计页未来需要复杂多维图表，再评估最小化图表依赖；仍不引入前端框架。

## TD-012：数据库结构由 Flyway 管理，测试使用独立测试库

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M5/M6 新增表由 Hibernate `ddl-auto=update` 自动创建，空库无法重建结构；Spring Boot 4.1 已模块化，仅引入 `flyway-core` 不会触发 Flyway 自动配置。
- 考虑方案：继续 `ddl-auto=update`；使用 Flyway 且公共配置 `ddl-auto=validate`；使用 Liquibase。
- 决策：引入 `spring-boot-starter-flyway` 与 `flyway-mysql`；公共配置使用 `spring.flyway.locations=classpath:db/migration`、`spring.flyway.baseline-on-migrate=true` 和 `spring.jpa.hibernate.ddl-auto=validate`；正式迁移脚本为 V1（`collection_items`）、V2（类型详情表）、V3（标签/关联/体验记录），替换旧的 V5/V6 准备脚本；测试使用 `media_game_collection_test` 独立库并由 Flyway 从零迁移。
- 理由：`spring-boot-starter-flyway` 在 Spring Boot 4 中负责自动配置；`baseline-on-migrate` 让已有非空库自动建立基线而不删数据；V2/V3 使用 `CREATE TABLE IF NOT EXISTS` 对已有表幂等；`validate` 防止实体与数据库漂移。
- 影响：所有后续结构变化必须新增 V4+ 迁移；开发库已写入 `flyway_schema_history`（基线 V1 + V2/V3）；测试不再污染开发库；`experience_logs.content` 按实体/现有库保持 `TINYTEXT`（见 KI-006）。
- 调整条件：若出现多环境基线差异，可为不同环境显式配置 `baselineVersion`；若需要 CI 隔离数据库，再评估 Testcontainers。

## TD-013：JSON/CSV 备份格式与导入冲突策略

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M9 需要完整备份与恢复，导入必须校验数据并对重复、错误和跳过内容给出明确结果，不能静默覆盖。
- 考虑方案：直接导出数据库转储；仅提供 JSON；JSON 加 CSV；导入时按 ID 覆盖合并。
- 决策：导出使用带 `format` 与 `version` 的 JSON 信封（`mediashelf-backup` v1）和扁平 CSV；日期/时间统一使用 ISO 字符串；标签与体验记录在 CSV 中以 JSON 文本单元格保存；使用 Apache Commons CSV 读写；导入重复判定为“同媒体类型且标题相同”（数据库排序规则不区分大小写），重复行跳过、其余行继续；导入只创建新条目，不更新或删除现有数据；每行先做长度/枚举/日期/进度校验再写入，保证单行失败不污染事务。
- 理由：JSON 是完整备份格式，CSV 便于表格查看；重复跳过满足“不静默覆盖”；逐行结果可让用户清楚知道导入了多少、跳过多少、失败多少。
- 影响：新增 `commons-csv` 依赖与 `/data` 数据管理页；导出 JSON 响应携带 `charset=UTF-8`；后续格式变化必须递增 `version` 并提供兼容导入；`experience_logs.content` 因 TINYTEXT 限制，导入校验最长 255 字节。
- 调整条件：若需要按 ID 精确恢复或合并更新现有条目，再评估导入模式选项。

## TD-014：Docker 本地发布方案

- 日期：2026-08-09
- 状态：`ACCEPTED`
- 背景：M9 需要本地容器化运行说明，同时避免把数据库密码写入镜像或仓库。
- 考虑方案：单阶段镜像直接运行；多阶段构建；应用与 MySQL 分容器编排；把 MySQL 内置到应用镜像。
- 决策：多阶段 Dockerfile（`maven:3.9-eclipse-temurin-21` 构建并 `-DskipTests`，`eclipse-temurin:21-jre` 运行）；`docker-compose.yml` 编排 `mysql:8.4`（healthcheck）与应用，数据保存于 `mysql_data` 卷；密码只通过 `.env` 注入；提供 `.env.example`。
- 理由：多阶段镜像不携带构建工具；`-DskipTests` 避免镜像构建依赖本机 MySQL；Compose 让新环境一条命令启动；卷保存数据，`down` 不丢数据。
- 影响：新增 Dockerfile、docker-compose.yml、`.env.example` 与 README Docker 章节；本机当前未安装 Docker，镜像构建与容器启动未在本机实测，已在验证记录中明确列为外部环境待验证项。
- 调整条件：若后续需要云端部署，再补充非 root 用户、健康检查端点与镜像仓库配置。

## TD-015：M10 外部元数据采用可选查询与人工确认边界

- 日期：2026-08-10
- 状态：`ACCEPTED`
- 背景：M10 开始第三方资料获取，但核心收藏必须在无网络、无账号、无 API Key 时继续正常运行，外部数据也不能未经用户确认直接写库。
- 考虑方案：后台自动补齐并直接保存；要求用户配置付费 API；使用无需密钥的公开资料源并先展示候选结果。
- 决策：首个单元使用 Open Library Search API，仅请求 `key/title/author_name/first_publish_year/isbn/cover_i` 等必要字段并限制为 6 条；选择结果后通过新增页面预填书名、作者、ISBN 和封面 URL，用户核对并正常提交后才持久化。外部错误转换为页面提示；连接超时 5 秒、读取超时 8 秒；不记录或回显底层网络细节。
- 理由：Open Library 不要求 API Key，适合个人项目的最小可用验证；人工确认避免错误元数据污染收藏；显式超时和降级保证外部依赖不拖垮本地核心流程。
- 影响：新增 `/metadata/books`、元数据 Service/DTO/页面和测试；没有数据库结构变化或新密钥；封面仍为外部 URL。当前本机 Java 外部请求进入友好降级分支，见 KI-008。
- 调整条件：增加其他供应商前必须检查官方许可、配额和密钥管理；如需自动合并或缓存元数据，应先定义冲突、来源追踪和刷新规则。
- 官方依据：[Open Library Search API](https://openlibrary.org/dev/docs/api/search)。

## TD-016：M10 用 TVmaze 完成无密钥剧集资料增强，其余凭据型服务延期

- 日期：2026-08-10
- 状态：`ACCEPTED`
- 背景：第一大部分收尾需要给 M10 一个可验证且不依赖用户账号的完成边界；Open Library 在当前 Java 网络路径只能降级，电影、游戏和外部 AI 的主流资料源又需要凭据。
- 考虑方案：要求用户立即提供 TMDB/RAWG/IGDB/大模型密钥；只保留 Open Library；增加无需 API Key 且许可清晰的 TVmaze 剧集查询，并对其他方向做正式延期。
- 决策：增加 `/metadata` 资料入口和 `/metadata/series` TVmaze 查询，最多展示 6 条候选，预填标题、首播日期、单集时长、封面及 `SERIES/WISHLIST` 默认值；页面保留 TVmaze 来源链接和 CC BY-SA 署名。电影、游戏和外部 AI 接入标记为 `DEFERRED`，只有用户未来明确提供账号/凭据管理方案时才重新立项。
- 理由：TVmaze 公共 API 不要求项目保存密钥、允许至少每 10 秒 20 次调用并要求署名，适合个人应用的低频人工查询；延期凭据型服务可以关闭无限扩张的“可选增强”范围，同时遵守不索要、不伪造秘密的安全规则。
- 影响：新增 TVmaze Service/DTO/页面/测试和剧集表单预填；没有 Maven 新依赖、环境变量、数据库结构或 Flyway 迁移。外部字段仅通过 Thymeleaf 转义展示，URL 只接受 HTTP/HTTPS，用户保存前仍可修改。
- 调整条件：第二大部分若重新立项电影、游戏或推荐，必须先确认供应商许可、配额、密钥环境变量命名、失败降级、来源追踪和数据刷新策略，不得把外部服务变成本地 CRUD 的启动前提。
- 官方依据：[TVmaze API 与许可/限流说明](https://www.tvmaze.com/api)、[TMDB API 入门](https://developer.themoviedb.org/docs/getting-started)、[RAWG API 与密钥要求](https://rawg.io/apidocs)、[IGDB 认证说明](https://api-docs.igdb.com/)。

## TD-017：M11 自动填写采用离线确定性解析与人工确认回填

- 日期：2026-08-10
- 状态：`ACCEPTED`
- 背景：第二大部分要求把符合一定格式的整段资料一次粘贴、自动分段和分类，同时不能让日常录入依赖外部 AI、网络、账号或密钥，也不能把低置信度猜测直接写入个人收藏。
- 考虑方案：浏览器端临时脚本直接改表单；调用外部大模型结构化抽取；服务端按显式字段标签和有限别名确定性解析。
- 决策：使用 `SmartFillService` 解析“字段名：内容”文本，支持多行字段、常用中英文别名、日期/数值/布尔转换和已有标签匹配；媒体类型只按明确类型或可靠专属字段信号推断，冲突时留空并警告。`POST /items/smart-fill` 只返回带 `CollectionItemForm` 的新增页面，不调用 `CollectionItemService.create`。输入限制为 30000 字符，未识别行只回显有限摘要。
- 理由：确定性规则可离线运行、容易测试和解释；服务端与现有 Form/Thymeleaf 架构一致；人工检查再保存复用 M10 已建立的数据安全边界。外部大模型并非实现用户目标的必要条件。
- 影响：新增解析 Service/Result、表单对话框、匹配摘要、站内 `/help` 和响应式样式；无数据库迁移、依赖、外部请求、环境变量或密钥。固定格式是能力边界，不声称对任意自然语言进行事实理解。
- 调整条件：若未来需要自由文本语义抽取，必须另行定义本地/外部模型、隐私、成本、超时、结构校验、低置信度回退和密钥管理；仍不得绕过人工确认直接保存。

## TD-018：M12 采用渐进增强动效与“内容实体、功能玻璃”材质边界

- 日期：2026-08-11
- 状态：`ACCEPTED`
- 背景：用户要求整体动画更华丽、细腻和高级，并允许在不破坏现有风格时参考 Apple Liquid Glass；项目仍是 Spring MVC + Thymeleaf 多页应用，不能为了视觉效果改成前后端分离，也不能牺牲可读性、键盘操作和低性能设备。
- 考虑方案：全站卡片/表单玻璃化；引入前端框架和动画库；保留服务端渲染并用 CSS/原生 JavaScript 渐进增强。
- 决策：内容层继续使用不透明纸张、封面和文本面板；`backdrop-filter` 只用于导航、移动菜单、筛选和对话框等少量功能层并提供高不透明 fallback。共享 `app.js` 只负责移动菜单、滚动状态、IntersectionObserver reveal、精细指针反馈和轻量数字动画。跨页面连续感使用 CSS `@view-transition { navigation: auto; }` 与基于条目 ID 的唯一封面名称，不拦截链接或模拟 SPA。
- 理由：原生渐进增强与当前技术栈一致，旧浏览器和脚本失败时自然回退；玻璃限制在控制层能维持私人藏书室的内容质感和文字对比；View Transition 可在支持浏览器中提供连续空间关系，而不改变路由和服务端生命周期。
- 影响：新增 `static/js/app.js`、全站主要内容锚点、移动菜单、动效 token、减少动态效果与强制色彩规则；没有 Maven 依赖、数据库迁移或外部资源。列表封面使用 lazy loading；持续效果只动画 transform/opacity，触屏和减少动态效果模式关闭倾斜/循环光。
- 调整条件：若真实设备出现明显掉帧，优先关闭 pointer light/3D 倾斜并减少阴影，不扩大 `backdrop-filter` 范围；若未来需要站内“减少透明效果”，应以本地偏好和不透明主题覆盖实现，不依赖不存在的通用 Web 系统查询。
- 官方参考：[Apple HIG Materials](https://developer.apple.com/design/human-interface-guidelines/materials)、[Apple HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)、[WebKit Cross-document View Transitions](https://webkit.org/blog/16967/two-lines-of-cross-document-view-transitions-code-you-can-use-on-every-website-today/)。

## TD-019：M14 主题采用 CSS 前同步初始化与本地三态偏好

- 日期：2026-08-11
- 状态：`ACCEPTED`
- 背景：全站需要日间/夜间体验，同时继续使用多页 Thymeleaf 渲染；若等待共享延迟脚本执行后才切换，深色偏好会在每次导航时产生明显亮色闪烁。
- 考虑方案：仅依赖 `prefers-color-scheme`；服务端 Cookie 主题；CSS 前同步读取 `localStorage` 的三态偏好。
- 决策：偏好值限定为 `system|light|dark`，由每个完整模板在 CSS 前加载的极小 `theme-init.js` 同步解析并写入根元素 `data-theme`、`data-theme-preference` 与 `color-scheme`；共享 `app.js` 负责控制器、存储、系统偏好实时变化和渐进式主题转场。夜间视觉通过 CSS token 与明确组件覆盖实现，不修改服务端会话或数据库。
- 理由：主题属于单浏览器显示偏好，本地存储足够且不需要每个请求携带 Cookie；阻塞脚本体积极小并先于 CSS，可避免跨文档先亮后暗；三态允许用户覆盖系统又可随时恢复自动模式。
- 影响：所有完整模板（M15 后为 16 个）必须保持主题初始化位于主样式之前；新增完整页面时需同时加载 `/js/theme-init.js` 与 `/favicon.svg`。存储被禁用、JavaScript 不可用或 View Transition 不支持时，核心页面分别回退到系统解析、稳定日间主题或即时切换。`prefers-reduced-motion` 禁止圆形展开，forced-colors 使用系统颜色。
- 调整条件：只有未来引入登录后的跨设备设置同步时才评估服务端偏好；不得为了主题增加数据库表或让脚本失败阻塞核心内容。

## TD-020：M15 年度回顾采用请求时只读聚合，不保存年度快照

- 日期：2026-08-11
- 状态：`ACCEPTED`
- 背景：M15 需要把入藏、完成和体验记录重新组织为年度叙事，同时项目仍是单用户本地收藏，不应为了展示层重复存储可由现有数据推导的统计或引入定时任务。
- 考虑方案：新增年度快照表并每年生成；浏览器加载全部条目后计算；Repository 按年份取必要记录、Service 在请求时聚合。
- 决策：`AnnualReviewService` 以自然年半开区间查询 `createdAt`/`recordedAt`，以首末日闭区间查询 `finishDate`；年份集合由现有完成聚合、入藏年份和记录年份合并。服务层组装摘要、12 月计数、四类型计数、评分均值、最多 8 件精选与最近 24 个合并时刻，Controller 只把只读模型交给 Thymeleaf。请求年份限制在 1900 至当前年份加 1。
- 理由：现有字段已经是事实来源，请求时聚合不会产生快照过期、迁移或修复成本；数据规模定位为个人收藏，按单年加载后在内存完成少量排序清晰且可测试；服务端完成统计保证无 JavaScript 也能阅读。
- 影响：新增 `/review`、三个 Repository 查询和年度模型/测试，但没有数据库结构、Flyway、Maven 依赖或后台任务变化。入藏与记录时间不可由用户修改，完成日期变化会立即反映到对应年份；精选与时间线的上限避免页面无限增长。
- 调整条件：只有真实个人库规模导致年度页查询成为可测性能瓶颈时，才考虑数据库聚合投影或短生命周期缓存；不得先引入持久快照。若将来支持多用户，所有年度查询必须先增加用户隔离条件。

## TD-021：M16 今日策展采用日期与显式种子的确定性本地排序

- 日期：2026-08-11
- 状态：已采纳
- 背景：每日发现需要带来新鲜感，但个人本地收藏不应因此依赖外部推荐服务、用户画像、定时任务或新的持久化状态。
- 决策：请求时读取现有条目，以本地日期和归一化 `seed` 参与稳定散列；状态与完成日期负责语义分组，散列只负责主推和随机书架排序。同一天同一种子可复现，显式换种子可获得变化。
- 影响：新增 `/discover`、只读 Service/模型和模板，无数据库、迁移、依赖、Cookie 或外部请求变化；算法不声称 AI 或个性化推荐。
- 调整条件：只有可测数据规模证明全量读取造成瓶颈时，才改为有限查询或数据库投影；若未来引入真实推荐模型，必须明确数据用途、可解释性和退出方式。

## TD-022：M17 关系图在服务层有界生成，浏览器只负责可逆交互

- 日期：2026-08-11
- 状态：已采纳
- 背景：收藏关系图需要复用 JPA 标签关系，同时避免浏览器加载整个数据库后自行推导、N+1 查询、无限边数或把核心信息锁在 JavaScript 画布中。
- 决策：Repository 用 `EntityGraph` 一次取得条目与标签；Service 选最近更新的最多 24 件，生成稳定节点坐标、最多 36 条共享标签/同媒体边和 Top 8 标签。服务端直接渲染 SVG 航线、详情链接与文字索引，JavaScript 只做筛选和关系高亮。
- 影响：无数据库结构和依赖变化；坐标与关系可单元测试，无脚本时内容仍可读。当前全量查询用于准确总数和 Top 标签，适合个人库规模。
- 调整条件：只有真实性能测量证明全量读取成为瓶颈时，才增加受限投影或分页摘要；若节点上限变化，必须同时复核标签密度、键盘路径和 320px 可读性。

## TD-023：M18 主题展厅请求时派生自现有标签关系

- 日期：2026-08-11
- 状态：已采纳
- 背景：主题展厅需要把标签从管理字段变成可浏览叙事，但标签与条目的多对多关系已经是唯一事实来源；若新增展厅表或复制展品清单，会产生关系过期、迁移和双重编辑成本。
- 考虑方案：新增展厅/展品实体并人工维护；前端加载全部标签后临时拼装；服务层在请求时从现有标签关系派生大厅和单展厅只读模型。
- 决策：`ExhibitionService` 请求时读取标签及其关联条目。大厅一次加载带标签条目，计算去重作品、标签连接、媒体种类、平均分和最多 4 件预览；单展厅按标签 ID 读取最近更新作品，生成评分优先焦点、四媒体构成、完成数、平均分与完整目录。浏览器只负责可逆的媒体筛选和数量反馈。
- 理由：现有多对多关系能完整表达主题归属，实时派生可保证标签编辑立即反映；个人库规模适合有限内存聚合；服务端渲染让无 JavaScript、搜索引擎和辅助技术都能访问完整展览。
- 影响：新增 `/exhibitions`、`/exhibitions/{tagId}`、只读模型、模板和测试；`TagFrequency` 补充标签 ID 以连接星图与展厅。没有数据库结构、Flyway、Maven 依赖、Cookie、外部请求或密钥变化。
- 调整条件：只有真实测量证明全量标签大厅成为瓶颈时，才考虑 Repository 投影或分页；不得先引入持久展厅副本。未来若允许自定义展览顺序或策展说明，必须明确其独立业务价值并通过新迁移保存，不能暗中复用标签名称字段。

## TD-024：M19 全历史精确聚合，事件 DOM 有界渲染

- 日期：2026-08-11
- 状态：已采纳
- 背景：典藏年轮需要跨年份呈现完整生涯，同时不能复制 M15 年度快照、把全部历史无限塞入页面，或依赖浏览器加载数据库后计算核心结果。
- 考虑方案：持久化生涯快照；逐年调用年度服务并重复查询；请求时一次读取作品与体验记录，在服务层生成精确年份摘要并限制页面事件数。
- 决策：`ChronicleService` 读取全部作品和携带条目的体验记录，以 `createdAt`、`finishDate`、`recordedAt` 生成统一事件；所有事件参与年份计数、跨度和总数，页面只传递最近 96 个事件。四媒体构成按作品而非事件统计，年份代表作优先评分再按更新时间。JavaScript 只做可逆的事件类型筛选。
- 理由：个人收藏规模下两次有界 Repository 读取清晰可测；年份统计保持完整，96 节点上限控制 DOM、封面请求与滚动成本；年度回顾承担深入单年查看，避免全局页无限展开。
- 影响：新增 `/chronicle`、Service/模型/模板和一个携带 `collectionItem` 的体验记录全量查询；无数据库结构、Flyway、依赖、外部请求、Cookie 或密钥变化。体验记录内容继续按既有转义和 TINYTEXT 边界显示。
- 调整条件：只有真实测量证明全量聚合成为瓶颈时，才改为数据库投影或分批统计；必须继续保证年份总数精确。若改变 96 上限，要同时复核封面并发、无脚本文档长度和 320px 滚动成本。

## TD-025：M20 对照采用请求时只读投影，不保存比较结果

- 日期：2026-08-11
- 状态：已采纳
- 背景：两件作品的共同点和差异完全可以从条目、类型详情与标签关系推导；若保存对照实体、字段副本或相似度分数，会在作品编辑后过期，并把辅助阅读误变成新的业务事实。
- 考虑方案：新增对照表并保存左右条目与结果；浏览器读取全部条目后计算；请求时按两个 ID 加载完整条目，在 Service 中构建只读投影。
- 决策：`ComparisonService` 先读取轻量选择清单，再通过既有 `findWithDetailsById` 加载已选择作品；公共字段只保留至少一侧有值的行并标记文本是否相同，类型专属字段分别映射为 `ProfileFact`，标签在服务端生成交集和左右差集。相同 ID 不进入比较，未知 ID 沿用条目 404。JavaScript 只交换两个原生选择值并重新提交 GET 表单。
- 理由：现有条目是唯一事实来源，请求时投影会随编辑立即更新；服务端渲染保证无脚本可用，也让比较规则可单元测试。“共同线索 / 不同坐标”只计数可见字段与标签，不生成质量评分，避免伪精确结论。
- 影响：新增 `/compare`、六个小型只读模型/服务、模板和测试；无数据库结构、Flyway、依赖、Cookie、外部请求或密钥变化。选择清单目前按最近更新全量读取，符合个人收藏定位。
- 调整条件：只有真实个人库规模使选择框或全量轻量查询成为可测瓶颈时，才改为服务端搜索选择器或有界候选；仍不得保存可推导的比较副本。若未来引入用户自定义对照笔记，应将其作为独立业务需求和迁移设计。

## 待决策事项

以下问题不属于第一大部分未完成项，只有未来明确立项后才决策：

- CI 环境数据库方案：评估 Testcontainers 或独立 CI MySQL，保持 MySQL 生产语义。
- M21 及之后的产品目标和优先级：既定 M0–M20 路线已经闭合；只有用户提出新的完整产品目标后才立项，不自动沿用凭据型外部服务方向。
- 凭据型资料与推荐服务：TMDB、RAWG/IGDB 或外部大模型的许可、配额、秘密管理和数据边界。
