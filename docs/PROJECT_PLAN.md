# MediaShelf 项目计划

## 项目目标与范围

MediaShelf 是面向个人长期使用的书籍、电影、剧集和游戏统一收藏库。第一版交付服务端渲染的单体 Web 应用，覆盖条目管理、组合查询、类型专属详情、标签与体验记录、统计、数据备份、数据库迁移和本地容器化运行。

完整产品行为、数据关系、视觉要求和最终验收标准以 [PRODUCT_DESIGN.md](PRODUCT_DESIGN.md) 为准。本计划只维护路线、依赖、状态和阶段验收。

当前技术栈：Java 21、Spring Boot 4.1.0、Spring MVC、Spring Data JPA、Thymeleaf、MySQL 8.4、Maven Wrapper、JUnit / Spring Boot Test、Git 与 GitHub。

不引入多用户社交、Vue/React 前后端分离、微服务、Redis、消息队列、移动 App 或依赖外部 AI 才能运行的核心功能。Docker 属于第一版的本地发布工程，云端部署不在第一版范围。

## 状态定义与完成度

- `TODO`：尚未开始。
- `IN_PROGRESS`：正在实施或等待本开发单元验证。
- `BLOCKED`：被明确外部问题阻塞。
- `DONE`：实现完成且已有测试、构建或运行验收证据。
- `DEFERRED`：有意推迟，不阻塞正式版。
- `CANCELLED`：确认不再实现，并保留原因。

当前 M0 至 M9 已完成，M10 暂缓。按 M0 至 M9 十个正式里程碑等权计算，当前完成度为 100%；此比例只表示阶段完成数量，不代表剩余的人工验收与外部验证工作量。

## 里程碑总览

| 阶段 | 目标 | 依赖 | 状态 | 阶段验收摘要 |
| --- | --- | --- | --- | --- |
| M0 | 基础工程与协作规范 | 无 | `DONE` | 测试、启动、首页、MySQL 和安全配置已验证 |
| M1 | 核心领域与持久化 | M0 | `DONE` | 实体、枚举、Repository 和回滚测试通过并推送 |
| M2 | 基础 CRUD | M1 | `DONE` | Service/Form/Web 增删改查和页面流程可用 |
| M3 | 校验与异常处理 | M2 | `DONE` | Bean Validation、跨字段日期规则、错误回显和 400/404/500 友好页通过测试 |
| M4 | 搜索、筛选、排序与分页 | M2、M3 | `DONE` | 关键词、类型/状态筛选、排序、分页和条件保留通过测试 |
| M5 | 类型专属详情 | M2、M3 | `DONE` | 三类详情关系、动态表单、展示和类型切换一致性通过测试 |
| M6 | 标签、进度与体验记录 | M5 | `DONE` | 标签管理/关联/筛选、进度规则和体验记录时间线通过测试 |
| M7 | 仪表盘与统计 | M4、M6 | `DONE` | 类型/状态/评分/平台/年度趋势和最近动态全部来自数据库真实聚合 |
| M8 | 工程化完善 | M1 至 M7 | `DONE` | Flyway 空库迁移与已有库兼容、独立测试配置、74 个测试和 README 完成 |
| M9 | 数据管理与发布准备 | M8 | `DONE` | JSON/CSV 往返、数据管理页、Docker 配置与 18 项验收矩阵完成 |
| M10 | 可选增强 | M9 | `DEFERRED` | 仅在不阻塞正式版且具备外部授权时评估 |

## 阶段任务与验收

### M0：基础工程与协作规范 — `DONE`

已完成 Spring Boot 工程、Maven Wrapper、MVC/Thymeleaf/JPA/MySQL 配置、测试首页、环境变量密码、忽略规则和协作文档。验收证据见 [VERIFICATION.md](VERIFICATION.md)。

### M1：核心领域与持久化 — `DONE`

已完成 `MediaType`、`CollectionStatus`、`CollectionItem`、`CollectionItemRepository` 及事务回滚的持久化测试；字符串枚举、评分、ID 和时间戳均已验证。提交 `74d8579619b96de76eed9cda08f73ac0c94a95ab` 已推送。

### M2：基础 CRUD — `DONE`

任务：

- 建立 Service 层、业务异常和 `CollectionItemForm`。
- 实现收藏列表、新增、详情、编辑、删除确认。
- 建立导航、公共布局和基本响应式样式。
- 补充 Service 与 Web 测试，启动应用并验证关键 HTTP 页面。

验收：合法表单可通过同一套页面完成四类媒体公共字段的增删改查；分层测试、Maven 构建和真实 HTTP CRUD 通过。非法输入的服务端校验与错误回显属于 M3 验收范围。

### M3：校验与异常处理 — `DONE`

已完成：引入 `spring-boot-starter-validation`，为 `CollectionItemForm` 添加标题、枚举、长度、URL、评分和完成/开始日期跨字段规则；Controller 使用 `@Valid` 与 `BindingResult`，校验失败保留输入并重渲染表单；新增统一异常处理和 400/404/500 友好错误页；Service 对日期范围做防御性复核。

验收证据：28 个测试通过，Maven 打包通过，真实 HTTP 验收覆盖非法新增/更新的错误回显、404/400 友好页和删除后 404；详见 [VERIFICATION.md](VERIFICATION.md)。

### M4：搜索、筛选、排序与分页 — `DONE`

已完成：Repository 引入 `JpaSpecificationExecutor`，支持标题/原始标题关键词、媒体类型、收藏状态动态组合查询；Service 提供分页 `search` 方法并白名单化排序；列表页新增筛选表单、排序选择、分页导航和条件保留；无结果显示友好空态；非法枚举或页码返回 400 友好页。

验收证据：36 个测试通过，Maven 打包通过，真实 HTTP 验收覆盖 13 条临时数据的搜索、分页条件保留、组合筛选、空态和非法参数；验收数据已全部清理；详见 [VERIFICATION.md](VERIFICATION.md)。

说明：标签筛选依赖 M6 标签功能，本阶段未实现。

### M5：类型专属详情 — `DONE`

已完成：新增 `BookDetail`、`ScreenDetail`、`GameDetail`，与 `CollectionItem` 建立一对一级联关联（孤儿删除）；表单按媒体类型动态显示专属面板；详情页按类型展示专属信息；服务层切换类型时清除无关详情、全空时不创建详情；准备 `V5__add_type_detail_tables.sql` 迁移脚本。

验收证据：46 个测试通过，Maven 打包通过，真实 HTTP 验收覆盖三类详情的新增、展示、编辑回显和书籍→游戏切换一致性；验收数据已全部清理；详见 [VERIFICATION.md](VERIFICATION.md)。

### M6：标签、进度与体验记录 — `DONE`

已完成：`Tag` 实体与 `CollectionItem` 多对多关联，标签新建/编辑/删除/重名校验；条目表单可勾选标签；收藏库按标签筛选并保留翻页条件；`ExperienceLog` 体验记录时间线（添加、删除、条目级联清理）；书籍当前页数 ≤ 总页数、剧集当前集数 ≤ 总集数、游戏进度 0–100% 的表单与服务层双重校验；V6 迁移准备 SQL。

验收证据：70 个测试通过，Maven 打包通过，真实 HTTP 验收覆盖标签增删/重名、条目打标签、进度回显、体验记录增删和按标签筛选；验收数据已全部清理；详见 [VERIFICATION.md](VERIFICATION.md)。

### M7：仪表盘与统计 — `DONE`

已完成：`StatsService` 聚合统计（总数、类型/状态计数、评分五档分桶、常用平台 Top 6、年度完成趋势、最近添加/完成/体验记录）；首页“收藏概览”展示全部指标；空收藏显示引导空态；图表使用纯 CSS 条形，未引入前端框架。

验收证据：74 个测试通过，Maven 打包通过，真实 HTTP 验收覆盖仪表盘展示、最近条目/年份/体验记录与空态；验收数据已全部清理；详见 [VERIFICATION.md](VERIFICATION.md)。

### M8：工程化完善 — `DONE`

已完成：

- 引入 `spring-boot-starter-flyway` 与 `flyway-mysql`（Spring Boot 4 需要 starter 才能触发自动配置）。
- 公共配置切换为 `spring.jpa.hibernate.ddl-auto=validate`，新增 `spring.flyway.locations=classpath:db/migration` 与 `spring.flyway.baseline-on-migrate=true`。
- 新增正式迁移脚本 V1（`collection_items`）、V2（类型详情表）、V3（标签/关联/体验记录），删除旧的 V5/V6 准备脚本；空库从零迁移、已有库自动基线并幂等兼容。
- 新增独立测试配置 `src/test/resources/application-test.properties`（`media_game_collection_test`），应用上下文与 Repository 测试启用 `test` profile，不再复用开发库。
- 新增 README.md 安装/运行/测试/安全说明。
- 决策记录见 [TD-012](TECHNICAL_DECISIONS.md#td-012数据库结构由-flyway-管理测试使用独立测试库)。

验收证据：空测试库从零执行 V1–V3 成功且 Hibernate `validate` 通过；已有开发库启动时 Flyway 自动基线 V1、V2/V3 幂等执行成功，数据行数与迁移前一致；`.\mvnw.cmd clean test` 的 74 个测试与 `.\mvnw.cmd package` 均通过；详见 [VERIFICATION.md](VERIFICATION.md)。

### M9：数据管理与发布准备 — `DONE`

已完成：

- `BackupService` JSON/CSV 导出与导入；JSON 为带 `format`/`version` 的完整备份，CSV 为扁平表格（标签与体验记录以 JSON 单元格保存）。
- 导入只创建新条目、不覆盖；同类型且标题相同的重复行跳过；每行独立校验并输出导入/跳过/失败明细；JSON 版本不支持时拒绝整个文件。
- 数据管理页与路由（`GET /data`、JSON/CSV 下载、上传导入与结果展示）。
- `docs/USER_GUIDE.md` 功能说明与备份建议；README 增加 Docker 运行章节。
- `Dockerfile`、`docker-compose.yml`、`.env.example`；决策见 [TD-013](TECHNICAL_DECISIONS.md#td-013jsoncsv-备份格式与导入冲突策略) 与 [TD-014](TECHNICAL_DECISIONS.md#td-014docker-本地发布方案)。

验收证据：`.\mvnw.cmd clean test` 87 个测试与 `.\mvnw.cmd package` 通过；真实 HTTP JSON/CSV 往返（导出→删除→导入恢复→清理）通过；18 项最终验收矩阵见 [VERIFICATION.md](VERIFICATION.md#第一版最终验收矩阵18-项)；Docker 配置已提供，本机未安装 Docker，构建/启动实测作为外部环境待验证项明确记录。

### M10：可选增强 — `DEFERRED`

第三方元数据 API、自动资料获取和 AI 推荐只作为扩展方向。需要账号、API Key 或付费服务时不伪造授权，也不阻塞 M9 正式版。

## 当前进度与下一步

- M1 已通过验证并以 `74d8579` 推送至 `origin/main`。
- M2 Service、Form/DTO、Controller、Thymeleaf CRUD 页面和分层测试已经完成，通过真实 MySQL HTTP 增删改查验收，并以 `52045d5` 与交付检查点 `925e84d` 推送至 `origin/main`。
- M3 Bean Validation、跨字段日期规则、错误回显、统一异常处理和友好错误页已经完成，28 个测试与打包通过，真实 HTTP 验收通过；提交与推送结果以 `git log` 和 `origin/main` 为准。
- M4 关键词搜索、类型/状态筛选、排序、分页和条件保留已经完成，36 个测试与打包通过，真实 HTTP 验收通过；提交与推送结果以 `git log` 和 `origin/main` 为准。
- M5 类型专属详情、动态表单、详情展示和类型切换一致性已经完成，46 个测试与打包通过，真实 HTTP 验收通过；提交与推送结果以 `git log` 和 `origin/main` 为准。
- M6 标签、进度与体验记录已经完成，70 个测试与打包通过，真实 HTTP 验收通过；提交与推送结果以 `git log` 和 `origin/main` 为准。
- M7 仪表盘与统计已经完成，74 个测试与打包通过，真实 HTTP 验收通过；提交与推送结果以 `git log` 和 `origin/main` 为准。
- M8 工程化完善已经完成：Flyway V1–V3 正式迁移、`ddl-auto=validate`、独立测试库、README 和 TD-012 决策；74 个测试与打包通过，空库/已有库迁移兼容均有证据；提交与推送结果以 `git log` 和 `origin/main` 为准。
- M9 数据管理与发布准备已经完成：JSON/CSV 导入导出与数据管理页、Docker/Compose/.env.example、USER_GUIDE 和 TD-013/TD-014 决策；87 个测试与打包通过，真实 HTTP 往返验收通过；提交与推送结果以 `git log` 和 `origin/main` 为准。
- 已建立 `HANDOFF_GUIDE.md`，后续每个阶段性完成都必须同步维护跨智能体/平台交接摘要。
- M0 至 M9 全部完成；剩余最终人工验收（浏览器观感）与可选外部验证（Docker、CI 数据库），准确断点见 [CURRENT_STATUS.md](CURRENT_STATUS.md)。

## 计划变更记录

- 2026-08-08：原 M0 至 M8 的基础 CRUD 路线扩展为 M0 至 M9 正式版本和 M10 可选增强，增加类型专属详情、标签与体验记录、完整统计、Flyway、数据导入导出和 Docker。
- 2026-08-08：将 Docker 从原“第一版暂不包含”调整为 M9 本地发布要求；云部署仍不在第一版范围。
- 2026-08-08：明确数据库结构扩展必须可迁移，M8 完成 Flyway 收敛，但 M5/M6 新增结构时不能忽略对应迁移准备。
- 2026-08-09：M8 完成 Flyway 收敛，正式迁移脚本 V1–V3 取代 V5/V6 准备脚本；新增独立测试库与 TD-012 决策，后续结构变化必须走 V4+ 迁移。
- 2026-08-09：M9 完成 JSON/CSV 导入导出、数据管理页、Docker 配置与最终 18 项验收矩阵；Docker 运行实测因本机无 Docker 列为外部环境待验证项。
