# 跨智能体与跨平台交接指南

本文件用于让没有当前聊天上下文的编程智能体、IDE 助手或其他开发平台可靠接手 MediaShelf。它说明如何进入项目、按什么顺序读取信息、如何核验文档与事实、当前交接基线以及每个后续里程碑应留下什么记录。

本文件不是产品需求、实时状态或历史日志的替代品。产品行为、实时状态、历史、技术决策、问题和验证证据分别由对应文档维护；新智能体必须按本指南读取并用 Git、代码、测试和数据库事实进行校准。

## 1. 获取正确的仓库

首选方式是从已经同步到最新提交的 GitHub 仓库克隆：

```text
https://github.com/betheone8/media-game-collection
```

如果本地存在尚未推送的提交，应使用以下任一方式交接：

1. 先在原环境正常推送，再在新环境克隆。
2. 复制整个 `media-game-collection` 目录，必须包含隐藏的 `.git` 目录。
3. 使用包含完整引用的 Git bundle，再在新环境恢复。

不得只复制 `src` 或文档目录，因为这样会丢失分支、提交历史、远程关系和未推送提交。不得把 `target/`、`.env`、`application-local.properties`、日志、IDE 缓存或真实密码作为交接材料。

## 2. 新智能体的固定读取顺序

新智能体进入仓库后必须依次执行：

1. 读取根目录 `AGENTS.md`，确认项目级约束。
2. 读取本文件，理解交接协议和当前摘要。
3. 读取 `CURRENT_STATUS.md`，获得当前分支、里程碑、阻塞和准确下一步。
4. 读取 `PROJECT_PLAN.md`，确认 M0 至 M21 路线、依赖、验收边界和第一/第二大部分分界。
5. 读取 `DEVELOPMENT_LOG.md`，了解已经实际发生的修改、测试和 Git 历史。
6. 读取 `KNOWN_ISSUES.md`，避免重复调查已知问题或误把临时方案当最终方案。
7. 读取与当前任务相关的 `TECHNICAL_DECISIONS.md` 条目。
8. 读取 `VERIFICATION.md`，确认哪些行为有证据、哪些仍未验证。
9. 涉及产品行为、页面、字段或验收标准时读取 `PRODUCT_DESIGN.md`。
10. 检查与下一任务相关的实际代码和测试。

文档发生冲突时，不能凭文档猜测。优先级为：

1. 实际 Git 状态和提交内容。
2. 当前代码、配置和测试。
3. 可复核的数据库与运行结果。
4. `CURRENT_STATUS.md` 等项目文档。
5. 聊天记录或模型记忆。

发现不一致时，先停止扩大开发范围，记录证据并修正文档，再继续下一开发单元。

## 3. 首轮只读核验命令

在 PowerShell 中从仓库根目录执行：

```powershell
Get-Location
git status --short --branch
git log -8 --oneline --decorate
git remote -v
git rev-parse HEAD
git rev-parse origin/main
Get-Content -Raw -Encoding UTF8 AGENTS.md
Get-Content -Raw -Encoding UTF8 docs/HANDOFF_GUIDE.md
Get-Content -Raw -Encoding UTF8 docs/CURRENT_STATUS.md
```

然后确认敏感配置仍使用占位符，只报告是否匹配，不输出环境变量值：

```powershell
Select-String -Path src/main/resources/application.properties -SimpleMatch 'spring.datasource.password=${MYSQL_PASSWORD}'
```

如果 `git status` 显示用户修改，不得覆盖、删除、重置或自动格式化。先确认这些修改是否属于当前任务；无法安全避开时向用户报告。

## 4. 当前交接摘要

更新时间：2026-08-11。

### 4.1 Git 与阶段状态

- 当前分支：`main`。
- 第一大部分功能提交：`85a0a44 feat: complete first release and M10 metadata enhancements`；同步确认提交：`8a7fc13 docs: confirm first part synchronization`。
- 第二大部分 M11、M12A、M12B 分别以 `529cd03 feat: add smart fill and in-app guidance`、`9f55453 feat: add immersive visual and motion foundation`、`ef963bc feat: add immersive collection showcase` 保存；M12C 与无 JavaScript 回填收尾分别以 `11a5911`、`90d714e` 保存并同步。
- M12A 范围：暖色展柜功能玻璃、共享渐进增强脚本、移动菜单、滚动/reveal/按钮/卡片反馈、列表到详情封面转场，以及减少动态效果/键盘/强制色彩降级。M12B 范围：`view=showcase` 第三视图、查询参数保留和基于 `stats.recentAdded` 的首页五封面档案墙。M12C 范围：坏封面浏览器端回退、表单步骤和固定操作、无 JavaScript 基础模式、320px/200% 缩放、完整键盘路径、减少动态效果与强制色彩收尾。
- M9 提交创建前，本地和 `origin/main` 均为 `ba09940e65c19f6cf35576ca99c8978e1454af68`。
- 远程仓库：`https://github.com/betheone8/media-game-collection`。
- M0 至 M21 均已实现并验证。M20 由 `004e033 feat: complete M20 collection comparison room` 保存，随后以 `fc60b72` 完成同步状态校准；M21 由本文件所在 `feat: complete M21 experience journey desk` 里程碑提交保存并普通推送。最终本地/远程 SHA 与工作区以实际 Git 复核为准。
- M2 功能提交：`52045d51c8a4a6303cffa738950c4cd22b2a66a8 feat: add collection item CRUD workflow`。
- M2 交付检查点：`925e84d9080ecb115b49a1a096fec1dbd4261be8 docs: record M2 delivery checkpoint`。
- M9 功能提交：`feat: add backup import export and docker setup`，具体 SHA 以 `git log` 和 `origin/main` 为准。
- M9 推送历史：2026-08-09 第 7 次有限重试后，`ba09940..33dbfb0` 已正常快进推送；其后又有 M9 推送确认与使用说明文档提交。该段历史 SHA 以 `git log` 为准，当前同步状态以本节 M12 摘要和实际 Git 核验为准。
- 先前 GitHub DNS/443 问题已经恢复，`fbf2ec7..925e84d` 已于 2026-08-09 正常快进推送。
- 第一大部分和第二大部分 M11–M21 均已完成。完整里程碑仍是保存和上传单位；当前没有已批准的 M22 范围，不应为了“继续”自行发明无限阶段。

恢复时必须以 `git log`、`git status` 和 `origin/main` 的实际结果确认最新交接提交；如果与本节不一致，以 Git 事实为准并先修正文档。

### 4.2 已完成能力

- Java 21、Spring Boot 4.1.0、Spring MVC、Thymeleaf、Spring Data JPA、MySQL 和 Maven Wrapper 基础工程。
- 数据库密码通过 `MYSQL_PASSWORD` 注入，仓库只保存 `${MYSQL_PASSWORD}`。
- `CollectionItem` 公共实体、媒体类型和收藏状态枚举、Repository 与真实 MySQL 持久化测试。
- Service、Form DTO 和 Controller 分层。
- 收藏列表、新增、详情、编辑和删除流程。
- 中文枚举显示、公共导航、响应式页面、封面占位、空状态和删除确认。
- 表单 Bean Validation（标题、枚举、长度、URL、评分和跨字段日期）与校验失败时的输入保留和错误回显。
- 统一异常处理以及 400、404、500 友好错误页。
- 正常合法表单的公共字段 CRUD；服务端非法输入不再进入 Service。
- 标题/原始标题及书籍作者、影视导演/主创、游戏开发商/发行商关键词搜索，媒体类型与收藏状态组合筛选。
- 评分、标题、创建/更新时间和完成日期排序，以及分页与查询条件保留。
- `BookDetail`、`ScreenDetail`、`GameDetail` 三类类型专属详情，与 `CollectionItem` 一对一级联关联（孤儿删除）。
- 按媒体类型动态显示的表单面板、详情页专属信息展示，以及类型切换时旧详情清除。
- 标签管理（新建、编辑、删除、重名校验）与条目标签多对多关联，收藏库支持按标签筛选。
- 体验记录时间线（添加、删除、条目级联清理）以及阅读页数/观看集数/游戏进度规则。
- 首页仪表盘：收藏总数、类型/状态/评分分布、常用平台、年度完成趋势和最近动态，全部来自数据库真实聚合。
- Flyway 正式迁移 V1–V3 管理数据库结构，`ddl-auto=validate` 只校验；空库可从零迁移，已有库自动基线并幂等兼容。
- 独立测试库 `media_game_collection_test` 与 `test` profile，应用上下文/Repository 测试不再污染开发库。
- JSON/CSV 导出与导入：JSON 为带版本标识的完整备份，CSV 为扁平表格；导入不覆盖，重复行跳过并输出逐行结果。
- 数据管理页（导出下载、上传导入与结果展示）与备份建议（`docs/USER_GUIDE.md`）。
- Dockerfile、docker-compose.yml、.env.example 与 README Docker 运行章节。
- README.md 安装、运行、测试与安全说明。
- 卡片/紧凑列表双视图，筛选与分页保留视图参数。
- 重复导入在创建标签前判重；体验记录超长输入有实体防御和友好页面提示。
- M10 统一资料入口、Open Library 书籍与 TVmaze 剧集资料查询及新增表单预填；无需项目保存 API Key，外部失败不影响本地收藏。
- M11 “字段名：内容”离线自动填写：公共/专属字段、日期/单位数值/布尔、多行内容、已有标签和可靠类型推断；冲突/错误/未识别内容可见，自动回填不保存。
- 站内 `/help`、导航帮助入口、新增页三步引导、必填/可选标识、可复制示例和响应式可读性优化。
- M12A “私人藏书室内容层 + 暖色展柜功能玻璃”：共享渐进增强动效、移动菜单、滚动进度、卡片/详情材质、跨页封面转场，以及无 JavaScript、减少动态效果、触屏、强制色彩和无滤镜回退。
- M12B 首页真实最近封面档案墙和收藏库 `view=showcase` 沉浸陈列；卡片/紧凑/沉浸三视图保留组合查询参数，空库仍有静态书架。
- M12C 所有真实封面入口的运行时坏图回退、可访问表单步骤/dialog、无 JavaScript 自动填写基础模式、长表单固定操作，以及 320px/200% 缩放、键盘、减少动态效果和强制色彩收尾。
- M13 全站 Spotlight：`Ctrl+K` / `Command+K`、中英文/子序列模糊匹配、无命中词收藏直搜、会话内最近条目、Servlet URL 重写兼容、方向键与单一结果 Enter、Escape/背景关闭、焦点归还、暖色功能玻璃，以及无 JavaScript/旧浏览器/减少动态效果/强制色彩降级。
- M14 昼夜档案室主题：跟随系统/日间/夜间三态、CSS 前无闪烁初始化、本地跨页记忆、系统偏好实时变化、全站夜间实体/玻璃材质、原生圆形主题转场，以及快速点击、减少动态效果、强制色彩、无 JavaScript 和窄屏降级。
- M15 年度时光回廊：按真实入藏/完成/记录年份切换，年度摘要、12 月节奏、四类型星图、评分优先精选和合并时刻线；首页/帮助/Spotlight 入口，以及日夜主题、坏图、空年份、减少动态效果、无 JavaScript 和 320px 降级。
- M16 今日策展厅：按日期/种子稳定生成主推，并从现有状态、完成日期与评分空缺整理继续、重逢、待评分和随机书架；首页/帮助/Spotlight 入口，以及日夜、坏图、空库、减少动态效果、无 JavaScript 和 320px 降级。
- M17 收藏星图：最近更新最多 24 件作品进入四媒体象限，共享标签/同媒体生成最多 36 条航线；媒体筛选、键盘关系高亮、Escape、文字索引、Top 标签，以及日夜/坏图/无脚本/320px 降级。
- M18 主题展厅：全部标签成为展厅，提供去重作品/连接统计、最近作品预览、评分优先焦点、四媒体构成、可逆筛选画廊和完整目录；首页/标签/星图/帮助/Spotlight 入口，以及空展厅、日夜、坏图、无脚本和 320px 降级。
- M19 典藏年轮：全部入藏/完成/体验记录形成精确年份摘要与最近 96 节点事件线；首末刻痕、四媒体作品构成、三类筛选、Escape、年度互链，以及日夜/坏图/无脚本/320px 降级。
- M20 作品对照室：选择两个既有条目生成公共相同/不同刻度、类型专属档案和标签交并集；详情预选、一键交换、重复选择引导，以及日夜/坏图/无脚本/320px 降级。
- M21 体验航程台：进行中/已搁置作品生成页数、集数、游戏百分比和无刻度文字；摘要、焦点、筛选、最近抵达，以及日夜/坏图/无脚本/320px 降级。

### 4.3 当前代码入口

- 应用入口：`src/main/java/com/betheone8/mediagamecollection/MediaGameCollectionApplication.java`
- 首页 Controller：`controller/HomeController.java`
- CRUD Controller：`controller/CollectionItemController.java`
- 核心实体与枚举：`domain/CollectionItem.java`、`domain/MediaType.java`、`domain/CollectionStatus.java`
- 类型专属详情：`domain/BookDetail.java`、`domain/ScreenDetail.java`、`domain/GameDetail.java`
- 标签与体验记录：`domain/Tag.java`、`domain/ExperienceLog.java`
- Repository：`repository/CollectionItemRepository.java`
- 统计查询：`repository/ExperienceLogRepository.java`、`service/StatsService.java` 及 `DashboardStats`/`RatingBucket`/`PlatformCount`/`YearlyCount`
- 年度回顾：`controller/AnnualReviewController.java`、`service/AnnualReviewService.java`、`AnnualReview`/`MonthlyCount`/`ReviewMoment`/`ReviewMomentType` 与 `templates/review/index.html`
- 今日策展：`controller/DiscoveryController.java`、`service/DiscoveryService.java`、`DiscoveryShelf` 与 `templates/discover/index.html`
- 收藏星图：`controller/ConstellationController.java`、`service/ConstellationService.java`、`CollectionConstellation`/`ConstellationNode`/`ConstellationEdge`/`TagFrequency` 与 `templates/constellation/index.html`
- 主题展厅：`controller/ExhibitionController.java`、`service/ExhibitionService.java`、`ExhibitionHall`/`ExhibitionRoom`/`TagExhibition`/`ExhibitionMediaCount` 与 `templates/exhibitions/*.html`
- 典藏年轮：`controller/ChronicleController.java`、`service/ChronicleService.java`、`CollectionChronicle`/`ChronicleYear` 与 `templates/chronicle/index.html`
- 作品对照：`controller/ComparisonController.java`、`service/ComparisonService.java`、`ItemComparison`/`ComparisonProfile`/`ComparisonFact`/`ProfileFact` 与 `templates/compare/index.html`
- 体验航程：`controller/JourneyController.java`、`service/JourneyService.java`、`JourneyDashboard`/`JourneyItem` 与 `templates/journeys/index.html`
- 标签 Repository 与 Service：`repository/TagRepository.java`、`service/TagService.java`、`service/TagNotFoundException.java`
- 数据导入导出：`service/BackupService.java`、`controller/DataController.java`，模型 `BackupEnvelope`、`BackupItemRecord`、`ImportResult`、`ImportRowResult`、`ImportOutcome`
- Repository 动态查询：`JpaSpecificationExecutor<CollectionItem>` 与 `CollectionItemService.search(...)`
- Service 与 404 异常：`service/CollectionItemService.java`、`service/CollectionItemNotFoundException.java`
- 表单 DTO：`web/form/CollectionItemForm.java`
- 标签表单：`web/form/TagForm.java`
- 全局异常处理：`web/error/GlobalExceptionHandler.java`
- 页面：`templates/index.html`、`templates/items/*.html`、`templates/fragments/header.html`
- 标签页面：`templates/tags/*.html`
- 数据管理页面：`templates/data/manage.html`
- 首页仪表盘：`templates/index.html` 的“收藏概览”区块（纯 CSS 条形）
- 错误页：`templates/error.html`、`templates/error/400.html`、`templates/error/404.html`、`templates/error/500.html`
- 样式：`static/css/app.css`
- 迁移脚本：`src/main/resources/db/migration/V1__create_collection_items.sql`、`V2__create_type_details.sql`、`V3__create_tags_and_experience.sql`
- 测试配置：`src/test/resources/application-test.properties`
- 使用说明：`README.md`、`docs/USER_GUIDE.md`
- 发布文件：`Dockerfile`、`docker-compose.yml`、`.env.example`
- Windows 一键启动：根目录 `start.cmd`，实际逻辑位于 `scripts/start-mediashelf.ps1`
- M10 元数据：`metadata/OpenLibraryMetadataService.java`、`metadata/TvMazeMetadataService.java`、`metadata/BookMetadataSuggestion.java`、`metadata/ScreenMetadataSuggestion.java`、`controller/MetadataController.java`、`templates/metadata/*.html`
- M11 自动填写：`service/SmartFillService.java`、`service/SmartFillResult.java`、`controller/CollectionItemController.java` 的 `/items/smart-fill`、`templates/items/form.html`。
- M11 帮助：`controller/HelpController.java`、`templates/help/index.html`、`templates/fragments/header.html` 与 `static/css/app.css`。
- M12A 交互：`static/js/app.js`、`static/css/app.css`、`templates/fragments/header.html`、`templates/index.html`、`templates/items/list.html` 与 `templates/items/detail.html`。
- M12B 陈列：`controller/CollectionItemController.java` 的视图归一化、`templates/index.html` 真实封面档案墙、`templates/items/list.html` 沉浸陈列与 `static/css/app.css`。
- M12C 收尾：`static/js/app.js` 的封面回退/表单步骤，`templates/index.html`、`templates/items/list.html`、`templates/items/detail.html`、`templates/items/form.html`、`templates/metadata/books.html`、`templates/metadata/series.html` 的渐进增强契约，以及 `static/css/app.css` 的响应式/无障碍降级。
- M13 快捷面板：`templates/fragments/header.html` 的触发器/dialog/静态命令/最近条目/收藏直搜，`static/js/app.js` 的 `setupCommandPalette`、会话记录与安全 DOM 构造，以及 `static/css/app.css` 的 Spotlight 功能层和降级样式。
- M14 主题系统：全部完整模板 CSS 前加载的 `static/js/theme-init.js`、`templates/fragments/header.html` 的三态控制、`static/js/app.js` 的 `setupThemeControl`、`static/css/app.css` 的夜间 token/组件覆盖/主题转场，以及 `static/favicon.svg`。
- 测试：应用上下文、Repository、核心 Service、年度回顾、典藏年轮、作品对照、体验航程、今日策展、收藏星图、主题展厅、智能填写、备份、全部页面 Controller、元数据客户端、标签与表单校验（145 个测试）。

### 4.4 当前 Web 路由

- `GET /`：首页（M7 起由 `StatsService` 提供仪表盘聚合统计）。
- `GET /review`：M15 年度时光回廊；可选 `year` 参数，使用现有入藏、完成和记录时间生成只读年度模型。
- `GET /chronicle`：M19 典藏年轮；使用全部入藏、完成和记录时间生成跨年份只读生涯模型。
- `GET /compare`：M20 作品对照室；可选 `leftId`/`rightId`，从既有条目生成公共/专属字段和标签关系的只读对照。
- `GET /journeys`：M21 体验航程台；从既有状态和类型详情生成活动进度、焦点航程与最近抵达的只读投影。
- `GET /discover`：M16 今日策展；可选 `seed` 参数，使用现有收藏生成可复现的只读策展。
- `GET /constellation`：M17 收藏星图；使用现有条目、媒体类型和标签生成有界只读关系视图。
- `GET /exhibitions`：M18 主题展厅大厅；从现有标签关系生成只读展厅摘要。
- `GET /exhibitions/{tagId}`：M18 单标签展厅；展示焦点、媒体构成、筛选画廊和完整目录。
- `GET /items`：收藏列表。
- `GET /items/new`：新增表单。
- `POST /items/smart-fill`：解析粘贴文本并回填新增表单，不保存。
- `POST /items`：创建条目。
- `GET /items/{id}`：条目详情。
- `GET /items/{id}/edit`：编辑表单。
- `POST /items/{id}`：更新条目。
- `POST /items/{id}/delete`：删除条目。
- `POST /items/{id}/logs`：添加体验记录；`POST /items/{id}/logs/{logId}/delete`：删除体验记录。
- `GET /tags`、`GET /tags/new`、`POST /tags`、`GET /tags/{id}/edit`、`POST /tags/{id}`、`POST /tags/{id}/delete`：标签管理。
- `GET /data`：数据管理；`GET /data/export/json`、`GET /data/export/csv`：下载备份；`POST /data/import`：上传导入。
- `GET /items` 支持 `keyword`、`mediaType`、`collectionStatus`、`sort`、`page`、`view=grid|list|showcase` 查询参数；关键词覆盖标题及类型专属创作者字段。
- `GET /items` 另支持 M6 起的 `tagId` 查询参数。
- `GET /metadata`：M10 外部资料入口；`GET /metadata/books` 为 Open Library 书籍搜索；`GET /metadata/series` 为 TVmaze 剧集搜索。结果链接只预填 `GET /items/new`，不自动保存。
- `GET /help`：M11 站内三步引导、自动填写格式、页面地图和常见问题。

### 4.5 数据库与配置

- 当前开发数据库：MySQL 8.4，开发库 `media_game_collection`，独立测试库 `media_game_collection_test`。
- 表由 Flyway V1–V3 管理：`collection_items`、`book_details`、`screen_details`、`game_details`、`tags`、`collection_item_tags`、`experience_logs`。
- 公共配置：`spring.jpa.hibernate.ddl-auto=validate`、`spring.flyway.locations=classpath:db/migration`、`spring.flyway.baseline-on-migrate=true`。
- 开发库已写入 `flyway_schema_history`（基线 V1 + V2/V3）；后续结构变化必须新增 V4+ 迁移脚本。
- M9、第一版收尾、M10 至 M21 均未修改数据库结构，未新增迁移脚本。
- 不得改为 `drop` 或 `create-drop`，不得改回 `update`，不得清空或重建用户现有数据库。
- 当前 Windows 本机在 2026-08-09 直接使用默认 JDBC URL 时出现 `Public Key Retrieval is not allowed`；这属于 KI-005 记录的本机 MySQL 认证环境差异，不是已永久解决的公共配置问题。
- `experience_logs.content` 为 TINYTEXT，与实体和现有库一致；如需长文本必须走 V4+ 迁移（KI-006）。

### 4.6 最近验证基线

- 一键启动入口已使用独立端口 18082 实际启动；`/`、`/items`、`/tags`、`/data` 返回 HTTP 200，验证进程树随后完整停止，无残留监听。
- 2026-08-11 M21 最终 `.\mvnw.cmd test` 的 145 个测试和 `.\mvnw.cmd package` 均通过；若当前平台复发 KI-005，可使用以下仅指向本机独立测试库的进程级覆盖，该值未写入仓库：

```powershell
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
.\mvnw.cmd test
.\mvnw.cmd package
```

- 上述 `allowPublicKeyRetrieval=true` 只适用于已确认目标为 `127.0.0.1` 的本机诊断，不得照搬到远程或生产数据库；长期方案见 KI-005。
- M9 真实 HTTP 验收：JSON/CSV 导出内容完整、重复导入跳过、删除后 JSON/CSV 导入恢复、验收数据全部清理；开发库最终 0 行。
- M9 Docker：配置与说明已提供；本机未安装 Docker，构建/启动实测列为外部环境待验证项。
- 空测试库从零执行 Flyway V1–V3 成功，Hibernate `validate` 通过；打包应用连接已有开发库启动成功，Flyway 自动基线 V1、V2/V3 幂等执行成功，首页 HTTP 200，各表数据行数与迁移前一致。
- 打包应用连接真实 MySQL 后，首页、列表、新增表单、CSS、创建、详情、编辑、更新、删除和删除后 404 已完成 HTTP 验收；M3 另验证了非法新增/更新的错误回显、404/400 友好页和删除后 404。
- M4 另验证了关键词搜索、分页条件保留、组合筛选、空态和非法参数 400 页；13 条验收条目已全部删除。
- M5 另验证了三类详情的新增/展示/编辑回显和书籍→游戏切换一致性；验收条目已全部删除。
- M6 另验证了标签增删/重名、条目打标签、进度回显、体验记录增删和按标签筛选；验收条目与标签已全部删除。
- M7 另验证了仪表盘统计卡片、最近条目/年份/体验记录与空态；验收条目已全部删除。
- Repository 测试事务回滚；M1 至 M7 的 HTTP 验收条目均已删除，没有遗留测试数据。
- 当前存在 Mockito/Byte Buddy 动态代理警告，但不影响 Java 21 构建。
- 数据库结构已由 Flyway 收敛；`ddl-auto=validate` 不再输出 Hibernate 自动 `ALTER TABLE`。
- 端口 18083、独立测试库运行验收通过：创作者搜索命中、紧凑列表参数保留、超长体验记录友好提示；临时 ID 289 已删除，端口已释放。
- M10 端口 18084 运行验收：`/metadata` HTTP 200；TVmaze `Dark` 真实候选与剧集预填通过；Open Library 当前 Java 网络路径约 5.0 秒友好降级，成功映射由 Mock HTTP 覆盖。没有写入收藏，进程与端口已清理。
- M11 端口 18085 运行验收：`/help`、`/items/new` 和 `POST /items/smart-fill` HTTP 200；中文书籍文本正确回填标题并推断 `BOOK`，操作前后 JSON 备份均为 0 条。Edge 复核 1440px 帮助页与 500px 新增页，标题和导航修正后通过；进程与端口已清理。
- M12A 端口 8080 运行验收：1440/1024/500/390px 的首页、收藏库、新增页和帮助页均为 HTTP 200；移动菜单、dialog 焦点归还、普通/减少动态效果、控制台和横向溢出检查通过。临时视觉条目 ID 540–544 已删除，数据库无验收数据残留；进程和端口在阶段提交前清理。
- M12B 端口 8080 运行验收：1440/1024/390px 首页和沉浸陈列无横向溢出或控制台错误，首页五张真实最近封面可见，沉浸卡片可进入详情；普通/减少动态效果均通过。临时视觉条目 ID 620–634 已删除，进程和端口已清理。
- M12C 端口 8080 运行验收：1440/1024/720（200% 缩放等效）/390/320px 首页、三种收藏视图、详情、新增表单和帮助页无横向溢出或控制台错误；坏封面回退、移动菜单/dialog 键盘路径、表单步骤、无 JavaScript、减少动态效果、强制色彩焦点和移动端固定保存操作通过。临时 ID 685–690 已删除并返回 404，进程和端口已清理。
- M13 端口 8080 运行验收：1440/390/320px Spotlight 静态/模糊命令、收藏直搜、会话最近条目、Servlet URL 重写、键盘前往、Escape、焦点归还、44px 与横向溢出通过；减少动态效果、无 JavaScript 及桌面/移动截图单独通过。临时 ID 916–919 已删除并返回 404，进程停止且端口释放。
- M14 端口 8080 最终打包 JAR 运行验收：1440/390/320px 的 7 个核心路由和 404 均保持三态主题、44px 与无横向溢出；跨页记忆、系统偏好实时变化、快速连续切换、夜间表单/固定操作通过，减少动态效果、强制色彩、无 JavaScript 和截图单独复核。未创建持久数据，进程停止且端口释放。
- M15 端口 8080 最终打包 JAR 显式连接独立测试库：四类型临时条目和两条体验记录形成真实年度回顾；1440/1024/390/320px 的指标、月份、类型、精选、合并时间线、坏图、空年份、首页/Spotlight 入口、日夜主题与根级横向溢出通过。减少动态效果、无 JavaScript 和桌面/移动长截图单独复核；样本全部清理，进程停止且端口释放。
- M16 端口 8080 最终打包 JAR 显式连接独立测试库：8 件四类型样本形成真实今日策展；种子稳定/变化、四组内容、坏图、空库、1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台和根级溢出均通过。样本全部清理，进程停止且端口释放。
- M17 端口 8080 最终打包 JAR 显式连接独立测试库：12 件四类型样本和 3 个标签形成 26 条航线；筛选/数量、聚焦关系、Escape、坏图、索引、Top 标签、1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台和根级溢出均通过。样本/标签全部清理，进程停止且端口释放。
- M18 端口 8080 最终打包 JAR 显式连接独立测试库：10 件四类型样本和 3 个标签形成 12 个连接；大厅统计/空展厅、焦点作品、媒体构成、筛选/数量/Escape、坏图、星图入口、1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台和根级溢出均通过。样本/标签全部清理，进程停止且端口释放。
- M19 端口 8080 最终打包 JAR 显式连接独立测试库：8 件四类型样本和 2 条记录形成 4 年份/18 事件；生涯摘要、年份跳转、四媒体构成、筛选 8/8/2、Escape、坏图、1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台和根级溢出均通过。样本/记录全部清理，进程停止且端口释放。
- M20 端口 8080 最终打包 JAR 显式连接独立测试库：书籍/游戏各一件和 3 个标签形成公共/专属字段及标签交并集；详情预选、交换、重复选择、坏图、1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、reveal、控制台和根级溢出均通过。样本/标签全部清理，进程停止且端口释放。
- M21 端口 8080 最终打包 JAR 显式连接独立测试库：4 条活动航程与 1 条完成记录覆盖书籍 225/300、剧集 3/12、游戏 80%、电影无刻度和最近抵达；焦点/均值/临近完成、状态/媒体筛选、Escape、坏图、1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、reveal、控制台和根级溢出均通过。样本全部清理，脚本删除，进程停止且端口释放。

验证结论必须以 `VERIFICATION.md` 和新一轮实际命令输出为准。本摘要只提供进入项目时的基线。

## 5. 下一开发单元：定义 M22

M0–M21 已完成并验证。恢复时边界如下：

- 先只读核验 `main`、工作区、最新日志及 `origin/main`；预期 `HEAD == origin/main` 且工作区干净。不得重置、覆盖、变基或丢弃既有里程碑提交。
- 不重复实现 M11–M21；根据后续明确指令定义 M22 的单一范围、产品行为和验收矩阵，再开始代码修改。
- 不自动新增数据库结构、依赖、外部 AI 或凭据型服务。
- 既定顺序已经执行完毕。用户此前的连续开发授权不等于无限扩展产品方向，也不授权接入新的外部系统、凭据或数据库结构。
- 不接入需要凭据的电影、游戏或外部 AI 服务，不修改数据库结构或依赖，除非后续里程碑本身明确需要且先记录迁移/安全决策。

## 6. 后续每个里程碑的交接更新清单

每个阶段性任务完成时，至少更新：

1. `CURRENT_STATUS.md`：当前分支、同步基线、工作区、已完成内容、阻塞和准确下一步。
2. `PROJECT_PLAN.md`：阶段状态、完成度、验收结果和下一里程碑。
3. `DEVELOPMENT_LOG.md`：实际修改文件或模块、测试结果、运行验收、数据库影响、提交和推送结果。
4. `VERIFICATION.md`：新增测试覆盖、命令结果、HTTP/数据库/Docker 等证据和最终验收矩阵。
5. `KNOWN_ISSUES.md`：新增、复发或解决的问题。
6. `TECHNICAL_DECISIONS.md`：只有出现会影响后续维护的重要设计选择时更新。
7. 本文件第 4 节：更新交接摘要、代码入口、验证基线、Git 同步状态和下一开发单元。

每次交接必须明确区分：

- 已实现且已验证。
- 已实现但尚未验证。
- 已提交但尚未推送。
- 尚未实现。
- 被外部条件阻塞。

不得用“代码已经写完”替代测试、构建、运行或数据库证据。

## 7. 阶段完成的标准流程

1. 只完成当前独立开发单元。
2. 运行相关定向测试。
3. 运行 `.\mvnw.cmd test`。
4. 运行 `.\mvnw.cmd package`。
5. 根据风险启动应用并验证关键 HTTP 页面或数据库行为。
6. 清理或回滚验证数据。
7. 更新本节列出的所有相关文档。
8. 检查 `git status`、完整 `git diff`、暂存文件和敏感信息。
9. 创建单一目的的阶段提交。
10. 正常推送到 `origin/main`；禁止强推和改写历史。
11. 核对本地 HEAD 与 `origin/main`。
12. 记录提交 ID、推送结果和下一开发单元，再在用户要求的检查点停止或继续。

## 8. 禁止操作

新智能体未经用户明确授权不得：

- 使用 `git push --force`、`git reset --hard`、变基或历史改写解决同步问题。
- 删除、覆盖或自动格式化与当前任务无关的修改。
- 输出、索要、保存或提交真实数据库密码、访问令牌和密钥。
- 提交 `.env`、`application-local.properties`、`target/`、日志、IDE 文件或机器专属配置。
- 擅自更换 Java/Spring MVC/Thymeleaf/MySQL 技术栈。
- 在一个里程碑中顺带实现后续阶段功能。
- 把未运行测试的代码标记为完成。

## 9. 可直接交给被动大模型的首轮提示词

```text
请接手当前 media-game-collection 仓库。本轮先只恢复上下文和核验状态，不修改文件、不开发功能、不提交、不推送。

已知阶段边界：M0–M21 已完成并验证；M20 是作品对照室，M21 是体验航程台，当前没有已批准的 M22。不要重置、覆盖或重复实现 M11–M21。

请严格执行：
1. 运行 git status --short --branch、git log -8 --oneline --decorate、git remote -v、git rev-parse HEAD 和 git rev-parse origin/main。
2. 依次完整读取 AGENTS.md、docs/HANDOFF_GUIDE.md、docs/CURRENT_STATUS.md、docs/PROJECT_PLAN.md、docs/DEVELOPMENT_LOG.md、docs/KNOWN_ISSUES.md、docs/TECHNICAL_DECISIONS.md、docs/VERIFICATION.md；涉及产品行为时再读 docs/PRODUCT_DESIGN.md。
3. 检查 application.properties 仍使用 spring.datasource.password=${MYSQL_PASSWORD}，不要输出、索要或保存真实值。
4. 检查与下一任务相关的源代码、模板和测试。
5. 测试前读取 KNOWN_ISSUES.md 的 KI-002、KI-005 和 KI-006；若出现 Public Key Retrieval is not allowed，不要擅自永久修改公共配置，只报告环境差异并按 KI-005 的安全边界处理。
6. 以 Git、代码、测试和数据库事实为准；如果文档不一致，先列出差异，不要自行覆盖。
7. 不得强推、硬重置、变基、切换分支、修改历史或删除用户修改。
8. 用中文报告：当前分支与 HEAD、远程同步关系、最近里程碑提交、验证、数据库与敏感配置状态、已知问题，以及准确下一开发边界。

确认恢复无误后停止，等待新的完整产品目标；不要自行建立无边界的后续阶段。
```

状态核验无误后继续暂停；只有用户给出新目标时，才建立新的单一开发单元。

## 10. 交接验收

一次合格交接应让新智能体能够回答并用证据证明：

- 当前代码来自哪个分支和提交。
- 本地是否与远程同步。
- 工作区是否有未提交修改。
- 哪些里程碑已验证，哪些仅计划中。
- 数据库结构由什么机制管理，是否存在数据风险。
- 密码如何注入，哪些本地文件禁止提交。
- 最近测试和运行验收是什么。
- 当前已知问题是什么。
- 下一任务的准确范围、禁止范围和验证命令是什么。

如果其中任何一项无法回答，说明交接信息仍不完整，应先补齐文档或事实核验，不应直接开始业务开发。
