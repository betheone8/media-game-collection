# 跨智能体与跨平台交接指南

本文件用于让没有当前聊天上下文的编程智能体、IDE 助手或其他开发平台可靠接手 MediaShelf。它说明如何进入项目、按什么顺序读取信息、如何核验文档与事实、当前交接基线以及每个后续里程碑应留下什么记录。

本文件不是产品需求、实时状态或历史日志的替代品。产品行为、实时状态、历史、技术决策、问题和验证证据分别由对应文档维护；新智能体必须按本指南读取并用 Git、代码、测试和数据库事实进行校准。

## 0. 项目梗概

MediaShelf 是一个面向个人长期使用的本地媒体收藏库，把书籍、电影、剧集和游戏放进同一套档案体系。它不是只有增删改查的后台：除了收藏、搜索、筛选、标签、进度、体验记录、统计和备份，还包含离线智能填写、站内引导、昼夜主题、年度回顾、每日策展、收藏星图、主题展厅、典藏年轮、作品对照和体验航程等可视化阅读入口。

项目采用 Java 21、Spring Boot 4.1.0、Spring MVC、Spring Data JPA、Thymeleaf、MySQL 8.4 和 Maven Wrapper。页面由服务端渲染，JavaScript 只承担渐进增强：脚本关闭、减少动态效果、强制色彩或窄屏环境下，核心内容和操作仍应可用。视觉基调是“私人藏书室”：米白纸张、墨蓝、铜金和暖色展柜玻璃；玻璃主要承载导航、筛选、对话框等功能层，不覆盖正文内容层。

截至 2026-08-11，M0–M21 均已完成并验证，完整自动测试基线为 145 个测试。当前没有已批准的 M22 产品范围。接手者的第一任务不是继续堆功能，而是先确认 Git、文档、代码、数据库与验证事实一致，再根据新的明确目标建立单一里程碑。

项目的四条核心边界：

1. 本地收藏是核心，外部资料源只能预填，失败不能阻断本地功能。
2. 用户必须确认后才保存；自动填写、资料查询、策展、星图、对照和航程都是可解释的本地处理或只读投影。
3. 数据库结构只由 Flyway 管理，Hibernate 只做 `validate`；后续改表必须新增 V4+ 迁移。
4. 密码和密钥不进入 Git；公共配置只引用 `MYSQL_PASSWORD`，接收方必须使用自己的本地凭据。

## 1. 获取正确的仓库

首选方式是从已经同步到最新提交的 GitHub 仓库克隆：

```text
https://github.com/betheone8/media-game-collection
```

接收方首次获取建议执行：

```powershell
git clone https://github.com/betheone8/media-game-collection.git
Set-Location media-game-collection
git status --short --branch
git log -3 --oneline --decorate
```

如果本地存在尚未推送的提交，应使用以下任一方式交接：

1. 先在原环境正常推送，再在新环境克隆。
2. 复制整个 `media-game-collection` 目录，必须包含隐藏的 `.git` 目录。
3. 使用包含完整引用的 Git bundle，再在新环境恢复。

确实需要离线 bundle 时，原环境在仓库根目录执行：

```powershell
git bundle create media-game-collection.bundle --all
git bundle verify media-game-collection.bundle
```

接收方恢复：

```powershell
git clone media-game-collection.bundle media-game-collection
Set-Location media-game-collection
git remote set-url origin https://github.com/betheone8/media-game-collection.git
git status --short --branch
```

bundle 是离线传输完整 Git 历史的备用方式；恢复后仍要核对分支和远端，不应把 bundle 长期放进项目仓库。

不得只复制 `src` 或文档目录，因为这样会丢失分支、提交历史、远程关系和未推送提交。不得把 `target/`、`.env`、`application-local.properties`、日志、IDE 缓存或真实密码作为交接材料。

### 1.1 代码、数据和凭据必须分开交付

“把项目发给别人”至少可能包含三种不同内容，不能混成一个压缩包：

| 交付物 | 是否必须 | 正确方式 | 禁止方式 |
| --- | --- | --- | --- |
| 代码与历史 | 必须 | 克隆最新 GitHub 仓库，或复制包含 `.git` 的完整仓库 | 只复制 `src`、复制 `target`、丢失 `.git` |
| 用户收藏数据 | 按需 | 原环境在 `/data` 导出 JSON 完整备份，脱敏后单独传输；接收方导入自己的数据库 | 把真实数据库密码、`.env` 或未经确认的生产库直接打包 |
| 运行凭据 | 必须由接收方自备 | 接收方创建自己的 MySQL 用户/密码，并在本机设置 `MYSQL_PASSWORD` | 在聊天、文档、提交或压缩包中共享原环境密码 |
| 视觉参考 | 可选 | 单独提供脱敏截图、录屏或设计目标 | 把截图、浏览器脚本和日志提交到仓库 |
| 新任务说明 | 必须 | 写清目标、允许修改范围、禁止范围和验收标准 | 只说“继续优化”而不给边界 |

仓库本身不包含用户的 MySQL 业务数据。只需要代码精修时，不应传输收藏数据；需要真实内容预览时，优先提供经过检查的 JSON 导出，而不是数据库物理目录或带凭据的 SQL 环境。封面通常是外部 URL，JSON 备份不会把远程图片二进制打进仓库。

### 1.2 推荐交接包

最稳妥的交接组合是：

1. 最新 GitHub 仓库地址和预期分支/提交。
2. 本指南路径 `docs/HANDOFF_GUIDE.md`。
3. 一段明确的新任务说明；如果只做精修，要注明不改业务规则、数据库和依赖。
4. 可选的脱敏 JSON 备份、截图或录屏，通过仓库之外的渠道发送。
5. 接收方自己的 Java 21、MySQL 8.4 和 `MYSQL_PASSWORD`，不得由原环境代填。

如果网络暂时无法推送，必须在交接消息中同时写出本地 `HEAD`、远程 `origin/main`、领先提交数和恢复命令。接收方只有在获得包含 `.git` 的完整本地目录后，才能看到未推送提交。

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

### 2.1 不同接手角色怎么看

| 接手角色 | 建议阅读路径 | 重点 |
| --- | --- | --- |
| 普通使用者/验收者 | `README.md` → `docs/USER_GUIDE.md` → 运行网站 `/help` | 安装、启动、录入、备份和页面操作 |
| 产品或视觉精修 | `PRODUCT_DESIGN.md` → `templates/` → `static/css/app.css` → `static/js/app.js` → Controller 页面测试 | 产品语义、页面层级、视觉 token、交互降级和响应式契约 |
| Java 后端开发 | `AGENTS.md` → 本指南 → `CURRENT_STATUS.md` → `TECHNICAL_DECISIONS.md` → Controller/Service/Repository/Domain → 对应测试 | 分层边界、事务、查询、验证和异常行为 |
| 数据库维护 | `TECHNICAL_DECISIONS.md` 的 TD-012/013 → `domain/` → `db/migration/` → `application*.properties` → Repository 测试 | Flyway、实体关系、备份格式和数据安全 |
| 测试与发布 | `VERIFICATION.md` → `KNOWN_ISSUES.md` → `src/test/` → `Dockerfile`/Compose/启动脚本 | 现有证据、环境差异、回归矩阵和发布边界 |
| 其他大模型/自动化代理 | `AGENTS.md` → 本指南全文 → `CURRENT_STATUS.md` → `PROJECT_PLAN.md` → 最近开发日志 → 已知问题/决策/验证 → 任务相关代码和测试 | 先恢复事实，后提出或实施修改；不得依赖聊天记忆 |

阅读源码时建议沿一条请求链追踪，而不是从文件名随机浏览：`路由 Controller → 业务 Service → Repository/Domain → Thymeleaf 模板 → app.js/app.css → 同名测试`。例如 `/journeys` 应依次查看 `JourneyController`、`JourneyService`、`JourneyDashboard/JourneyItem`、`templates/journeys/index.html`、共享静态资源和 Journey 两类测试。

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
- `9baa984` 之后的当前工作区包含一个未提交的页面切换维护批次：增强跨文档 View Transition、为旧浏览器增加链接级降级动画，并用当前主题根背景消除深色切页白闪；145 个测试与打包、Edge 原生/降级/减少动态效果 smoke 已通过。恢复时不得把这些修改误当成无关脏文件或直接丢弃，准确状态以 `CURRENT_STATUS.md` 和 `git diff` 为准。
- 第一大部分功能提交：`85a0a44 feat: complete first release and M10 metadata enhancements`；同步确认提交：`8a7fc13 docs: confirm first part synchronization`。
- 第二大部分 M11、M12A、M12B 分别以 `529cd03 feat: add smart fill and in-app guidance`、`9f55453 feat: add immersive visual and motion foundation`、`ef963bc feat: add immersive collection showcase` 保存；M12C 与无 JavaScript 回填收尾分别以 `11a5911`、`90d714e` 保存并同步。
- M12A 范围：暖色展柜功能玻璃、共享渐进增强脚本、移动菜单、滚动/reveal/按钮/卡片反馈、列表到详情封面转场，以及减少动态效果/键盘/强制色彩降级。M12B 范围：`view=showcase` 第三视图、查询参数保留和基于 `stats.recentAdded` 的首页五封面档案墙。M12C 范围：坏封面浏览器端回退、表单步骤和固定操作、无 JavaScript 基础模式、320px/200% 缩放、完整键盘路径、减少动态效果与强制色彩收尾。
- M9 提交创建前，本地和 `origin/main` 均为 `ba09940e65c19f6cf35576ca99c8978e1454af68`。
- 远程仓库：`https://github.com/betheone8/media-game-collection`。
- M0 至 M21 均已实现并验证。M20 由 `004e033 feat: complete M20 collection comparison room` 保存，随后以 `fc60b72` 完成同步状态校准；M21 由 `1b0bac9 feat: complete M21 experience journey desk` 保存并普通推送。最终本地/远程 SHA 与工作区以实际 Git 复核为准。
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

#### 4.3.1 根目录与工程文件

| 文件 | 作用 | 接手时怎么看 |
| --- | --- | --- |
| `AGENTS.md` | 全仓库协作、安全、测试、文档和 Git 规则 | 任何修改前第一份完整阅读；其约束高于普通开发习惯 |
| `README.md` | 面向使用者和开发者的安装、运行、测试、Docker 与页面入口 | 判断项目怎样启动，不作为实时进度来源 |
| `pom.xml` | Maven 坐标、Java 21、Spring Boot 4.1.0、JPA/MVC/Thymeleaf/Flyway/MySQL/CSV 和测试依赖 | 新增依赖或升级版本前必须说明理由并评估兼容性 |
| `mvnw`、`mvnw.cmd`、`.mvn/wrapper/maven-wrapper.properties` | 跨平台 Maven Wrapper | Linux/macOS 用 `./mvnw`，Windows 用 `.\mvnw.cmd`；不要要求接收方另装特定 Maven |
| `start.cmd` | Windows 一键启动入口 | 只负责切到项目目录并调用 PowerShell 启动器 |
| `scripts/start-mediashelf.ps1` | 检查 Java/MySQL/端口/密码，按需启动本机 MySQL，再启动应用并打开浏览器 | 仅用于本机便捷运行；不要把其中的回环地址兼容参数复制到远程生产环境 |
| `Dockerfile` | 两阶段构建可执行 JAR，并用 Java 21 JRE 运行 | 配置已检查，本机尚无 Docker 实测证据 |
| `docker-compose.yml` | 编排 MySQL 8.4、应用、健康检查和数据卷 | 从 `.env` 注入接收方自己的密码；数据卷不属于 Git |
| `.env.example` | 环境变量模板 | 可复制为 `.env`，但 `.env` 禁止提交或交给他人复用 |
| `.gitignore` | 排除构建输出、IDE、本地配置、日志和敏感文件 | 交付前确认新增临时文件仍被正确忽略 |
| `.gitattributes` | 统一文本属性和跨平台行尾行为 | 遇到整文件行尾差异时先检查这里，不要盲目格式化 |

`HELP.md`、`.idea/` 和 `target/` 可能存在于本地目录，但不是当前受跟踪的产品源码入口：`HELP.md` 是 Spring 初始化参考，`.idea/` 是 IDE 状态，`target/` 是构建/截图/临时验收输出。交接 Git 仓库时不依赖它们，尤其不得提交 `target/` 和机器专属 IDE 配置。

#### 4.3.2 文档文件

| 文件 | 唯一职责 |
| --- | --- |
| `docs/HANDOFF_GUIDE.md` | 当前这份跨人员、跨模型、跨平台的接收与恢复入口 |
| `docs/CURRENT_STATUS.md` | 最简实时快照：当前阶段、Git、最近验证、阻塞和准确下一步 |
| `docs/PROJECT_PLAN.md` | M0–M21 路线、状态、依赖和里程碑验收，不保存逐次操作日志 |
| `docs/PRODUCT_DESIGN.md` | 页面行为、数据语义、视觉规则、非功能要求和产品验收标准 |
| `docs/TECHNICAL_DECISIONS.md` | TD-001–TD-026 架构与实现选择的理由，回答“为什么这样做” |
| `docs/KNOWN_ISSUES.md` | KI-* 未解决问题、环境差异、临时方案和安全边界 |
| `docs/VERIFICATION.md` | 自动测试、构建、数据库、HTTP 与浏览器验收证据的唯一汇总 |
| `docs/DEVELOPMENT_LOG.md` | 按时间记录实际开发过程、修正、验证、清理和 Git 结果 |
| `docs/USER_GUIDE.md` | 面向最终使用者的功能操作、备份和恢复说明 |

不要把同一段进度复制到所有文档。要知道“现在怎样”看 `CURRENT_STATUS`；“计划是什么”看 `PROJECT_PLAN`；“产品应该怎样”看 `PRODUCT_DESIGN`；“为什么这样实现”看 `TECHNICAL_DECISIONS`；“是否真的验证”看 `VERIFICATION`。

#### 4.3.3 Java 应用、领域和持久化

所有路径均相对于 `src/main/java/com/betheone8/mediagamecollection/`。

| 文件 | 作用 |
| --- | --- |
| `MediaGameCollectionApplication.java` | Spring Boot 主入口；通常不放业务逻辑 |
| `domain/CollectionItem.java` | 四类媒体共享主实体，承载标题、状态、日期、评分、平台、封面、备注及关联 |
| `domain/MediaType.java` | `BOOK/MOVIE/SERIES/GAME` 类型枚举及中文显示 |
| `domain/CollectionStatus.java` | 收藏状态枚举及中文显示 |
| `domain/BookDetail.java` | 书籍专属一对一详情，如作者、ISBN、出版社、页数和阅读进度 |
| `domain/ScreenDetail.java` | 电影/剧集专属一对一详情，如导演、年份、时长、总集数和当前集数 |
| `domain/GameDetail.java` | 游戏专属一对一详情，如开发商、发行商、平台、游玩时长和百分比 |
| `domain/Tag.java` | 标签实体，与收藏条目多对多关联 |
| `domain/ExperienceLog.java` | 条目体验记录时间线；内容目前受 KI-006 的 255 字节边界约束 |
| `repository/CollectionItemRepository.java` | 条目 CRUD、EntityGraph、统计查询和 Specification 查询入口 |
| `repository/TagRepository.java` | 标签查重、查询和持久化 |
| `repository/ExperienceLogRepository.java` | 体验记录查询、级联相关统计和全历史读取 |

实体变更不是普通 Java 重命名：只要影响数据库列、索引或关系，就必须同时检查 Flyway、备份格式、测试和已有数据兼容性。

#### 4.3.4 Web Controller 与输入边界

| 文件 | 路由/职责 |
| --- | --- |
| `controller/HomeController.java` | `/` 首页与真实统计模型 |
| `controller/CollectionItemController.java` | `/items` 收藏查询、CRUD、自动填写回填和体验记录操作 |
| `controller/TagController.java` | `/tags` 标签增删改查 |
| `controller/DataController.java` | `/data` JSON/CSV 导入导出 |
| `controller/MetadataController.java` | `/metadata`、书籍/剧集外部资料搜索和新增表单预填 |
| `controller/HelpController.java` | `/help` 站内说明 |
| `controller/AnnualReviewController.java` | `/review` 单年时光回廊 |
| `controller/DiscoveryController.java` | `/discover` 每日确定性策展 |
| `controller/ConstellationController.java` | `/constellation` 收藏关系星图 |
| `controller/ExhibitionController.java` | `/exhibitions` 标签展厅大厅和详情 |
| `controller/ChronicleController.java` | `/chronicle` 全历史典藏年轮 |
| `controller/ComparisonController.java` | `/compare` 双作品只读对照 |
| `controller/JourneyController.java` | `/journeys` 当前体验航程台 |
| `web/form/CollectionItemForm.java` | 条目页面输入 DTO、Bean Validation 和跨字段规则；不得直接用 JPA 实体接收表单 |
| `web/form/TagForm.java` | 标签页面输入和校验 |
| `web/error/GlobalExceptionHandler.java` | 将非法参数、未找到资源和未处理异常映射为友好错误页 |

Controller 应只负责 HTTP 参数、表单校验、Model 和重定向；业务规则放 Service，数据库访问放 Repository。精修模板时也要保留 Controller 测试依赖的稳定语义契约。

#### 4.3.5 核心 Service、备份和智能填写

| 文件 | 作用 |
| --- | --- |
| `service/CollectionItemService.java` | 条目查询、CRUD、详情映射、标签、进度和体验记录的核心事务边界 |
| `service/CollectionItemNotFoundException.java` | 条目不存在的业务异常，由全局异常处理转 404 |
| `service/TagService.java`、`TagNotFoundException.java` | 标签业务、重名规则、删除边界及 404 |
| `service/StatsService.java` | 首页数据库统计聚合 |
| `service/DashboardStats.java`、`RatingBucket.java`、`PlatformCount.java`、`YearlyCount.java` | 首页统计的只读模型 |
| `service/SmartFillService.java` | M11 离线解析“字段名：内容”、类型推断、冲突和回填 |
| `service/SmartFillResult.java` | 自动填写的表单、提示、错误和未识别结果 |
| `service/BackupService.java` | JSON/CSV 导出、导入、逐行校验、重复跳过和标签副作用边界 |
| `service/BackupEnvelope.java`、`BackupItemRecord.java` | 版本化 JSON 备份结构 |
| `service/ImportResult.java`、`ImportRowResult.java`、`ImportOutcome.java` | 导入汇总、逐行结果和结果枚举 |

修改写入流程时，优先从 `CollectionItemServiceTests`、`BackupServiceTests` 或 `SmartFillServiceTests` 理解既有防御规则；不要在模板或 JavaScript 中重新实现服务端业务规则。

#### 4.3.6 只读叙事功能 Service 与视图模型

| 功能 | 文件 | 数据来源与边界 |
| --- | --- | --- |
| 首页统计 | `StatsService.java`、`DashboardStats.java`、`RatingBucket.java`、`PlatformCount.java`、`YearlyCount.java` | 对现有收藏做真实聚合 |
| 年度回顾 | `AnnualReviewService.java`、`AnnualReview.java`、`MonthlyCount.java`、`ReviewMoment.java`、`ReviewMomentType.java` | 按入藏/完成/记录时间请求时聚合，不保存快照 |
| 今日策展 | `DiscoveryService.java`、`DiscoveryShelf.java` | 日期/种子决定稳定顺序，不保存推荐 |
| 收藏星图 | `ConstellationService.java`、`CollectionConstellation.java`、`ConstellationNode.java`、`ConstellationEdge.java`、`TagFrequency.java` | 有界生成节点和关系，浏览器只筛选/高亮 |
| 主题展厅 | `ExhibitionService.java`、`ExhibitionHall.java`、`ExhibitionRoom.java`、`TagExhibition.java`、`ExhibitionMediaCount.java` | 从现有标签关系派生，不创建展览数据 |
| 典藏年轮 | `ChronicleService.java`、`CollectionChronicle.java`、`ChronicleYear.java` | 全历史精确统计，页面事件数量有上限 |
| 作品对照 | `ComparisonService.java`、`ItemComparison.java`、`ComparisonProfile.java`、`ComparisonFact.java`、`ProfileFact.java` | 读取两件作品生成公共/专属字段和标签集合，不保存比较结果 |
| 体验航程 | `JourneyService.java`、`JourneyDashboard.java`、`JourneyItem.java` | 只对拥有自然分母的媒体换算百分比，不伪造电影进度 |

这些模型大多是 Java `record`，用于把 Service 计算结果清晰传给 Thymeleaf。视觉精修通常只需改模板/CSS/渐进脚本；如果改变统计口径或分组含义，必须同步修改 Service、模型、测试、产品设计和技术决策。

#### 4.3.7 外部资料模块

| 文件 | 作用 |
| --- | --- |
| `metadata/OpenLibraryMetadataService.java` | 无密钥书籍查询，设置超时并将外部响应映射为内部候选 |
| `metadata/BookMetadataSuggestion.java` | 书籍候选只读模型 |
| `metadata/TvMazeMetadataService.java` | 无密钥剧集查询和候选映射 |
| `metadata/ScreenMetadataSuggestion.java` | 剧集候选只读模型 |
| `metadata/MetadataLookupException.java` | 外部查询失败的可降级异常 |

外部资料只能生成预填链接，不能自动保存。不要关闭 TLS 校验、硬编码第三方 IP、在仓库保存代理凭据，或让外部服务成为本地收藏的启动依赖。

#### 4.3.8 配置、迁移与静态资源

| 文件 | 作用 |
| --- | --- |
| `src/main/resources/application.properties` | 开发库连接、密码占位符、Flyway、JPA `validate` 与 Thymeleaf 设置 |
| `src/test/resources/application-test.properties` | 独立测试库配置；仍需要接收方本机 MySQL 和 `MYSQL_PASSWORD` |
| `db/migration/V1__create_collection_items.sql` | 主条目表 |
| `db/migration/V2__create_type_details.sql` | 书籍、影视、游戏专属详情表 |
| `db/migration/V3__create_tags_and_experience.sql` | 标签、多对多中间表、体验记录及既有库兼容 |
| `static/css/app.css` | 全站设计 token、布局、主题、响应式、动效和无障碍降级；当前为共享单文件样式入口 |
| `static/js/theme-init.js` | CSS 前同步确定系统/日间/夜间主题，避免首次绘制闪烁；必须保持极小且无依赖 |
| `static/js/app.js` | 移动菜单、滚动/reveal、封面回退、表单、Spotlight、主题控制和各叙事页可逆筛选 |
| `static/favicon.svg` | 跟随项目视觉的矢量站点图标 |

`app.js` 是渐进增强而不是应用运行前提。新增交互应让服务端 HTML 默认可读，并在 `.has-js` 成功增强后才显示脚本专属控件；同时检查 `prefers-reduced-motion`、键盘、触屏和强制色彩。

#### 4.3.9 Thymeleaf 模板

| 文件 | 页面作用 |
| --- | --- |
| `templates/index.html` | 首页 Hero、统计、最近收藏和各增强功能入口 |
| `templates/fragments/header.html` | 全站共享头部、导航、移动菜单、主题控制和 Spotlight dialog |
| `templates/items/list.html` | 收藏库搜索/筛选/分页及 grid/list/showcase 三视图 |
| `templates/items/form.html` | 新增/编辑共享表单、类型面板、智能填写 dialog 和无脚本回填 |
| `templates/items/detail.html` | 条目详情、类型信息、标签、进度、体验记录和操作入口 |
| `templates/tags/list.html`、`tags/form.html` | 标签列表与新建/编辑表单 |
| `templates/data/manage.html` | JSON/CSV 导出、上传导入和结果展示 |
| `templates/metadata/index.html` | 外部资料源入口 |
| `templates/metadata/books.html`、`metadata/series.html` | 书籍/剧集候选和预填链接 |
| `templates/help/index.html` | 三步上手、自动填写格式、页面地图和 FAQ |
| `templates/review/index.html` | M15 年度时光回廊 |
| `templates/discover/index.html` | M16 今日策展厅 |
| `templates/constellation/index.html` | M17 SVG 星图与文字索引 |
| `templates/exhibitions/index.html`、`exhibitions/detail.html` | M18 展厅大厅和单标签展厅 |
| `templates/chronicle/index.html` | M19 典藏年轮 |
| `templates/compare/index.html` | M20 双作品对照 |
| `templates/journeys/index.html` | M21 体验航程台 |
| `templates/error.html` | Spring 通用错误兜底 |
| `templates/error/400.html`、`404.html`、`500.html` | 三类明确友好错误页面 |

修改共享头部、CSS/JS 引用或主题初始化时，要检查所有完整模板，不要只看首页。`th:*` 属性是服务端真实行为，不能为了静态预览删掉；占位文字只用于模板开发和无数据回退。

#### 4.3.10 测试文件

所有路径均相对于 `src/test/java/com/betheone8/mediagamecollection/`。测试名和生产类基本一一对应，是理解稳定行为契约的最快入口。

| 文件 | 覆盖范围 |
| --- | --- |
| `MediaGameCollectionApplicationTests.java` | Spring 上下文、数据源、Flyway 与基础装配 |
| `repository/CollectionItemRepositoryTests.java` | 实体持久化、关系、搜索、统计、回滚和数据库约束 |
| `web/form/CollectionItemFormValidationTests.java` | Bean Validation、评分/URL/日期和跨字段规则 |
| `service/CollectionItemServiceTests.java` | 核心 CRUD、映射、详情切换、标签、进度与记录防御 |
| `service/TagServiceTests.java` | 标签查重、编辑和删除规则 |
| `service/StatsServiceTests.java` | 首页统计组装 |
| `service/BackupServiceTests.java` | JSON/CSV 往返、错误行、重复跳过与副作用边界 |
| `service/SmartFillServiceTests.java` | 自动匹配、类型推断、日期/数值/标签、冲突和错误提示 |
| `service/AnnualReviewServiceTests.java` | 年度聚合、月份、精选和时刻排序 |
| `service/DiscoveryServiceTests.java` | 日期/种子稳定策展及各分组 |
| `service/ConstellationServiceTests.java` | 节点、航线、标签频率和数量上限 |
| `service/ExhibitionServiceTests.java` | 展厅摘要、焦点、媒体构成与完整目录 |
| `service/ChronicleServiceTests.java` | 全历史年份、事件和媒体构成 |
| `service/ComparisonServiceTests.java` | 公共/专属档案、标签交并集和边界状态 |
| `service/JourneyServiceTests.java` | 跨媒体刻度、无刻度语义、焦点、均值与最近完成 |
| `metadata/OpenLibraryMetadataServiceTests.java` | 书籍外部响应映射、限制和降级 |
| `metadata/TvMazeMetadataServiceTests.java` | 剧集外部响应映射与降级 |
| `controller/CollectionItemControllerTests.java` | 收藏全流程、视图参数、表单、错误页、智能回填和模板契约 |
| `controller/TagControllerTests.java` | 标签页面与错误行为 |
| `controller/DataControllerTests.java` | 导入导出 HTTP、文件校验和结果页 |
| `controller/MetadataControllerTests.java` | 资料入口、查询、预填和降级页面 |
| `controller/HomeControllerTests.java` | 首页统计、封面墙、入口与共享资源契约 |
| `controller/HelpControllerTests.java` | 帮助内容、共享 CSS/JS、主题和跨页面入口契约 |
| `controller/AnnualReviewControllerTests.java` | `/review` 页面状态和入口 |
| `controller/DiscoveryControllerTests.java` | `/discover` 页面、种子和空态 |
| `controller/ConstellationControllerTests.java` | `/constellation` 页面语义与数据绑定 |
| `controller/ExhibitionControllerTests.java` | 展厅大厅/详情、404 和筛选契约 |
| `controller/ChronicleControllerTests.java` | `/chronicle` 页面和筛选契约 |
| `controller/ComparisonControllerTests.java` | `/compare` 选择、重复项、预选和渲染契约 |
| `controller/JourneyControllerTests.java` | `/journeys` 摘要、空态、卡片和渐进增强契约 |

Controller 测试主要锁定可访问语义、关键文案、数据属性、链接和服务端状态，不应锁死纯装饰 class。没有独立前端测试运行器；复杂浏览器交互采用真实 Edge/Chromium smoke，并把结论写入 `VERIFICATION.md`，临时脚本和截图不提交。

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
- 2026-08-11 页面切换维护批次重新执行 `.\mvnw.cmd package`，145 个测试全部通过；Edge 深色原生跨页转场、390px 降级动画与减少动态效果路径通过，根背景不再暴露白色画布。该批次当前仍未提交。
- 本轮交接增强后再次完成 145 个测试与打包；本指南覆盖 151 个受跟踪源码/配置/测试文件名，Markdown 相对链接、差异空白和敏感模式静态检查通过，证据见 `VERIFICATION.md`。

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

## 5. 下一开发单元：先闭合页面切换维护批次，再定义 M22

M0–M21 已完成并验证；当前另有已实现、已验证但未提交的页面切换维护批次。恢复时边界如下：

- 先只读核验 `main`、工作区、最新日志及 `origin/main`；预期 `HEAD == origin/main == 9baa984`，但页面切换代码、测试和文档会使工作区非干净。不得重置、覆盖、变基或丢弃这批已验证修改。
- 先由用户验收页面切换节奏；只有获得明确 Git 授权后才提交和推送。闭合该维护批次后，下一产品开发单元仍是定义 M22。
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
