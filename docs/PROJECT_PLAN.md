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

当前 M0 至 M11 已完成。第一版完成性复核发现的四项功能缺口已于 2026-08-10 修复，M10 的无密钥外部资料增强和 M11 的低摩擦录入/站内引导也已完成。按 M0 至 M9 十个正式里程碑等权计算，第一版里程碑完成度为 100%；M10–M11 是第二阶段前后的增强。第二大部分当前进入 M12“沉浸式视觉与交互”，按 M12A 视觉底座、M12B 沉浸陈列、M12C 响应式与无障碍收尾三个可独立验证单元推进。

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
| M10 | 可选增强 | M9 | `DONE` | Open Library 书籍与 TVmaze 剧集资料预填完成；需凭据的电影、游戏和外部 AI 接入已评估并延期 |
| M11 | 智能录入与站内引导 | M10 | `DONE` | 离线粘贴解析、类型推断、回填确认、帮助页和响应式可读性已通过测试与运行验收 |
| M12 | 沉浸式视觉与交互 | M11 | `IN_PROGRESS` | M12A 暖色展柜材质、渐进动效、移动菜单、跨页封面转场和无障碍降级已完成；M12B/M12C 待继续 |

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
- 根目录 `start.cmd` 与 `scripts/start-mediashelf.ps1` 提供 Windows 本地一键启动：检查环境、按需启动 MySQL、使用进程级本机连接参数启动应用并在就绪后打开浏览器。

验收证据：`.\mvnw.cmd clean test` 87 个测试与 `.\mvnw.cmd package` 通过；真实 HTTP JSON/CSV 往返（导出→删除→导入恢复→清理）通过；18 项最终验收矩阵见 [VERIFICATION.md](VERIFICATION.md#第一版最终验收矩阵18-项)；Docker 配置已提供，本机未安装 Docker，构建/启动实测作为外部环境待验证项明确记录。

### M10：可选增强 — `DONE`

完成统一资料入口和两类不要求项目保存凭据的外部查询：Open Library 书籍检索可预填标题、作者、ISBN 与封面；TVmaze 剧集检索可预填标题、首播日期、单集时长与封面。两者都限制候选数量、设置连接/读取超时、转义外部字段并坚持“只预填、用户审核后保存”，外部异常不影响本地收藏。TVmaze 已在打包应用中取得真实候选；当前本机 Java 访问 Open Library 仍走 KI-008 友好降级，但成功映射由 Mock HTTP 测试覆盖。

电影、游戏和外部 AI 推荐已经完成可行性评估：TMDB 需要 API Key，RAWG/IGDB 需要 API Key 或 OAuth 客户端凭据，外部大模型同样需要账号和密钥。依据本阶段“不索要、不伪造、不让外部服务成为核心依赖”的边界，这些方向标记为 `DEFERRED`，留给未来在用户明确授权并提供安全凭据方案后重新立项；不是 M10 的未完成缺陷。

### M11：智能录入与站内引导 — `DONE`

范围：新增表单提供“粘贴后自动填写”对话框，按“字段名：内容”离线自动分段并匹配公共字段、类型专属字段和已存在标签；支持中文/英文常见别名、日期、带单位数字、布尔值和多行简介/感想；在未显式填写类型时只依据可靠专属线索推断，冲突时提示用户手动选择。匹配结果只回填 `CollectionItemForm`，不会直接调用保存。

可用性：主导航增加 `/help`，采用三步上手、页面地图、可复制格式示例和按需展开的字段/FAQ；新增表单明确三个必填项、可稍后补充区和现场字段提示；桌面与移动端样式同步适配。

验收结果：自动解析 Service 和 Controller/模板定向测试 34 个通过；空输入、错误日期、冲突类型、未识别行和未知标签均有可理解提示；完整 `clean test` 与 `package` 均为 111 个测试通过。打包应用在端口 18085 验证 `/help`、新增页和中文粘贴回填，回填前后测试库条目数均为 0；桌面/窄屏截图复核并修正标题孤行与导航截断。无数据库结构变化、无外部 AI/API、无新增密钥。

### M12：沉浸式视觉与交互 — `IN_PROGRESS`

M12A（`DONE`）：建立“纸张内容层 + 暖色展柜玻璃功能层”的视觉边界。玻璃仅用于导航、移动菜单、筛选和对话框；收藏卡片、正文和表单仍保持高对比实体材质。加入共享渐进增强脚本、滚动进度、视口 reveal、条形/数字/按钮反馈、精细指针轻量高光，以及收藏封面列表到详情的跨文档 View Transition。所有效果具备无 JavaScript、旧浏览器、减少动态效果、强制色彩和触屏降级。

M12A 验收：31 个定向测试、112 个完整测试和 Maven 打包通过；真实应用在 1440、1024、500、390px 浏览器矩阵验证首页、收藏库、新增页、帮助页、移动菜单和原生对话框焦点路径，无控制台错误或隐藏内容残留。临时四类型视觉条目已删除，最终关键窄屏无横向溢出。无数据库结构、依赖、环境变量或外部请求变化。

M12B（`TODO`）：收藏库增加不替代现有卡片/紧凑列表的沉浸陈列视图；首页用现有 `stats.recentAdded` 展示真实最近封面展墙，空库保留静态书架；继续采用服务端渲染和渐进增强，不新增数据库或前端框架。

M12C（`TODO`）：完成 320–1440px、200% 缩放、键盘、坏封面、减少动态效果、滤镜回退和性能收尾；动画不得阻塞操作或成为唯一状态提示。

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
- M0 至 M9 全部完成；2026-08-10 已修复重复导入标签副作用、体验记录直接录入长度提示、创作者搜索和紧凑列表视图，第一版功能缺口关闭。
- M10 已完成：Open Library 书籍与 TVmaze 剧集资料查询、资料源入口、人工确认预填、降级与测试均已交付；104 个测试、Maven 打包和真实 TVmaze HTTP 验收通过。
- 第一大部分 M0–M10 已提交并同步至 `origin/main`，最终 SHA 以 Git 核验为准。
- 第二大部分 M11 已以本地提交 `529cd03` 保存；远程仍停留在第一大部分同步基线。
- M12A 已完成：暖色展柜材质、渐进式共享动效、移动菜单、跨页封面转场和无障碍降级均已实现并验证；M12B/M12C 按小阶段继续，只做本地提交，不自动扩展到凭据型服务。

## 计划变更记录

- 2026-08-08：原 M0 至 M8 的基础 CRUD 路线扩展为 M0 至 M9 正式版本和 M10 可选增强，增加类型专属详情、标签与体验记录、完整统计、Flyway、数据导入导出和 Docker。
- 2026-08-08：将 Docker 从原“第一版暂不包含”调整为 M9 本地发布要求；云部署仍不在第一版范围。
- 2026-08-08：明确数据库结构扩展必须可迁移，M8 完成 Flyway 收敛，但 M5/M6 新增结构时不能忽略对应迁移准备。
- 2026-08-09：M8 完成 Flyway 收敛，正式迁移脚本 V1–V3 取代 V5/V6 准备脚本；新增独立测试库与 TD-012 决策，后续结构变化必须走 V4+ 迁移。
- 2026-08-09：M9 完成 JSON/CSV 导入导出、数据管理页、Docker 配置与最终 18 项验收矩阵；Docker 运行实测因本机无 Docker 列为外部环境待验证项。
- 2026-08-10：第一版四项完成性缺口修复后启动 M10；选择无需密钥的 Open Library 作为首个可选资料源，并坚持“只预填、用户审核后保存、外部失败不影响本地功能”的边界。
- 2026-08-10：使用无需 API Key 的 TVmaze 完成剧集资料预填并通过真实外部结果验收；需要凭据的电影、游戏和外部 AI 接入延期，M10 标记完成，第一大部分关闭。
- 2026-08-10：用户启动第二大部分，建立 M11“智能录入与站内引导”；选择离线确定性解析和人工确认回填，不引入外部 AI 依赖，并以渐进式站内说明替代必须先读完整说明书的操作方式。
- 2026-08-11：用户授权连续本地开发并要求提升动画、动效和高级感。建立 M12 三单元路线；M12A 采用“暖色展柜玻璃只承载功能层”的边界，保留私人藏书室内容材质，以 View Transition 和渐进增强实现华丽但可降级的交互。
