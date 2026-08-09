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

## 待决策事项

以下问题尚未进入实现阶段，不应被视为最终方案：

- CI 环境数据库方案：评估 Testcontainers 或独立 CI MySQL，保持 MySQL 生产语义。
- M10：第三方元数据 API、自动资料获取和 AI 推荐的授权与实现方式（暂缓，不阻塞正式版）。
