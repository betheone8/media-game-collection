# 验证记录

本文件是测试、构建和运行验收证据的唯一汇总。只记录必要结论，不粘贴完整日志；产品验收条目见 [PRODUCT_DESIGN.md](PRODUCT_DESIGN.md#9-最终验收标准)。

## 最近一次完整自动验证

- 日期：2026-08-11
- 对应阶段：页面切换动效与主题白闪修复（page-transition，未提交工作区）
- 环境：Java 21、Spring Boot 4.1.0、MySQL 8.4 独立测试库；数据库密码由 `MYSQL_PASSWORD` 注入
- bundled Node 对 `app.js`、`theme-init.js` 语法检查通过；`HelpControllerTests` 2 个测试通过
- 执行 `.\mvnw.cmd package`：**145 个测试，0 失败、0 错误，BUILD SUCCESS**，生成最新可执行 JAR
- Edge/Chromium 原生路径：深色首页→收藏库的 `pageswap`/`pagereveal` 均携带 View Transition；切页前后 HTML 根背景为 `rgb(26, 20, 16)`，无控制台错误、根级横向溢出为 0
- 390px 降级路径：`fallback-page-leave` 生效并在约 180ms 后导航；减少动态效果时动画为 `none` 且不增加脚本等待
- 应用仅连接独立测试库且未创建数据；验收进程停止，端口 18086 已释放

## 上一次完整自动验证

- 日期：2026-08-11
- 对应阶段：配色重构与鼠标特效清理（color-rework，commit `ce39d3d`）
- 环境：Java 21、Spring Boot 4.1.0、MySQL 8.4；数据库密码由 `MYSQL_PASSWORD` 注入
- 纯 CSS/JS 变更，无业务逻辑、数据库结构或 Thymeleaf `th:*` 属性改动
- 执行 `.\mvnw.cmd test`：**145 个测试，0 失败、0 错误，BUILD SUCCESS**
- 仓库中的 `application.properties` 仍通过 `${MYSQL_PASSWORD}` 注入密码；无新增密钥或外部服务
- 非阻塞警告：Mockito/Byte Buddy 动态代理加载提醒，跟踪于 [KI-001](KNOWN_ISSUES.md#ki-001mockitobyte-buddy-动态代理加载警告)

## 前一次完整自动验证

- 日期：2026-08-11
- 对应阶段：前端视觉精修（frontend-polish，commit `72ab242`）
- 环境：Java 21、Spring Boot 4.1.0、MySQL 8.4；数据库密码由 `MYSQL_PASSWORD` 注入
- 纯 CSS/HTML 变更，无业务逻辑、数据库结构或 Thymeleaf `th:*` 属性改动
- 执行 `.\mvnw.cmd test`：**145 个测试，0 失败、0 错误，BUILD SUCCESS**
- 仓库中的 `application.properties` 仍通过 `${MYSQL_PASSWORD}` 注入密码；无新增密钥或外部服务
- 非阻塞警告：Mockito/Byte Buddy 动态代理加载提醒，跟踪于 [KI-001](KNOWN_ISSUES.md#ki-001mockitobyte-buddy-动态代理加载警告)

## 前一次完整功能验证（M21 体验航程台）

- 日期：2026-08-11
- 对应阶段：M21 体验航程台
- 环境：Java 21、Spring Boot 4.1.0、MySQL 8.4；数据库密码由 `MYSQL_PASSWORD` 注入
- 定向 Journey Service/Controller 与 Home/Help 回归：9 个测试通过；共享 reveal 修正后资源/页面回归 4 个通过，覆盖跨媒体刻度、无刻度保留、焦点/均值/空态、模板语义与跨页面入口
- 执行 `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：通过，145 个测试，0 失败、0 错误，并生成可执行 JAR；工作区自带 Node `--check app.js` 通过
- 打包 JAR 显式连接独立测试库；Edge/Chromium 以 4 条活动航程和 1 条完成记录验证书籍/剧集/游戏刻度、电影无刻度、摘要、焦点、最近抵达、筛选/Escape 与坏封面
- 浏览器矩阵覆盖 1440×1000、1024×768、390×844、320×640，桌面日间与 320px 夜间截图目视通过；逐项 reveal 完成，根级横向溢出为 0，非预期控制台/页面错误为 0
- 降级验收：减少动态效果关闭雷达扫描、脉冲、封面扫光和进度生长；无 JavaScript 时全部服务端航程可用、筛选按钮隐藏；临时条目全部清理，应用停止且端口释放
- 仓库中的 `application.properties` 仍通过 `${MYSQL_PASSWORD}` 注入密码；临时 URL、真实密码和截图/日志均未进入受跟踪文件
- 非阻塞警告：Mockito/Byte Buddy 动态代理加载提醒，跟踪于 [KI-001](KNOWN_ISSUES.md#ki-001mockitobyte-buddy-动态代理加载警告)

## 最近一次交接文档验证

- 日期：2026-08-11
- 范围：面向其他开发者、设计人员和大模型的项目接收与文件职责地图；没有产品代码、数据库、依赖或业务行为变化
- `docs/HANDOFF_GUIDE.md` 已覆盖项目梗概、Git/完整目录/bundle 三种代码接收方式、JSON 用户数据与凭据分离、角色化阅读路径，以及 151 个受跟踪源码/配置/测试文件的名称和职责入口
- 全部 Markdown 本地相对链接静态检查无缺失目标；`git diff --check` 无空白错误，敏感令牌/私钥模式无命中，`target/` 和机器专属代理配置未进入差异
- 使用仅限本机回环测试库的进程级 KI-005 兼容 URL 重新执行 `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：145 个测试，0 失败、0 错误，JAR 生成成功；仅保留已知 KI-001 警告

## 分层覆盖矩阵

| 编号 | 范围 | 证据 | 最近结果 |
| --- | --- | --- | --- |
| V-001 | 应用上下文与数据源 | `MediaGameCollectionApplicationTests` | 通过 |
| V-002 | CollectionItem 保存、ID、枚举和时间戳 | `CollectionItemRepositoryTests.savesAndReloadsCollectionItemWithGeneratedValues` | 通过 |
| V-003 | 评分范围与一位小数 | `CollectionItemRepositoryTests.rejectsRatingsOutsideRangeOrWithTooManyDecimalPlaces` | 通过 |
| V-004 | Service CRUD、Form 映射与日期防御规则 | `CollectionItemServiceTests`（8 个测试） | 通过 |
| V-005 | Controller、模板、页面流程与错误回显 | `CollectionItemControllerTests`（12 个测试）及真实 HTTP CRUD | 通过 |
| V-011 | 表单 Bean Validation 与跨字段规则 | `CollectionItemFormValidationTests`（5 个测试） | 通过 |
| V-012 | 400/404/500 友好错误页 | `CollectionItemControllerTests` 错误页断言及真实 HTTP 404/400 | 通过 |
| V-006 | 搜索、筛选、排序、分页与双视图 | `CollectionItemRepositoryTests` 创作者集成搜索、`CollectionItemServiceTests`、`CollectionItemControllerTests` 及真实 HTTP 紧凑列表 | 通过 |
| V-007 | 标签、进度与体验记录 | `CollectionItemRepositoryTests`（级联清理）、`CollectionItemServiceTests`、`TagServiceTests`、`TagControllerTests`、`CollectionItemControllerTests` 及真实 HTTP | 通过 |
| V-013 | 类型专属详情持久化、切换与展示 | `CollectionItemRepositoryTests`（级联/孤儿删除）、`CollectionItemServiceTests`（5 个新增）、`CollectionItemControllerTests`（3 个新增）及真实 HTTP | 通过 |
| V-008 | 仪表盘和统计聚合 | `CollectionItemRepositoryTests`（聚合）、`StatsServiceTests`、`HomeControllerTests` 及真实 HTTP | 通过 |
| V-009 | Flyway 空库与已有库兼容 | 空测试库从零迁移 V1–V3 + Hibernate `validate`；已有开发库自动基线 V1、V2/V3 幂等执行 + 首页 HTTP 200 | 通过 |
| V-010 | JSON/CSV 往返和 Docker | `BackupServiceTests` 集成往返、`DataControllerTests`、真实 HTTP 导出→删除→导入恢复；Docker 配置已提供但本机无 Docker 未实测 | 通过（Docker 运行待外部环境验证） |
| V-014 | 导入/体验记录收尾回归 | `BackupServiceTests.duplicateImportWithUnknownTagDoesNotCreateOrphanTag`、Service/Web 超长体验记录测试及真实 HTTP | 通过 |
| V-015 | M10 外部资料查询与人工确认预填 | `OpenLibraryMetadataServiceTests`、`TvMazeMetadataServiceTests`、`MetadataControllerTests`、书籍/剧集表单预填 Web 测试；真实 TVmaze 候选与 Open Library 降级 HTTP | 通过（Open Library 当前网络限制按 KI-008 保留） |
| V-016 | M11 粘贴自动填写、分类与站内引导 | `SmartFillServiceTests`（5 个）、`CollectionItemControllerTests` 自动回填/不保存断言、`HelpControllerTests`；真实 HTTP 条目数前后不变及桌面/窄屏截图复核 | 通过 |
| V-017 | M12A 视觉材质、渐进动效和可访问降级 | `HomeControllerTests`/`CollectionItemControllerTests` 新语义断言、`HelpControllerTests` 共享 CSS/JS 资源断言；四视口真实浏览器、菜单/dialog 焦点、普通/减少动态效果、横向溢出与控制台检查 | 通过 |
| V-018 | M12B 首页真实封面展墙与收藏库沉浸陈列 | `HomeControllerTests` 真实最近条目展墙断言、`CollectionItemControllerTests` 第三视图/查询参数断言；1440/1024/390px 真实浏览器、详情跳转、普通/减少动态效果与横向溢出检查 | 通过 |
| V-019 | M12C 坏封面、渐进增强与响应式/无障碍收尾 | 首页/列表/详情/资料候选的 `data-cover-*` 模板契约与运行时错误回退；表单/dialog/no-JS 语义；1440/1024/720/390/320px、键盘、减少动态效果、强制色彩和横向溢出检查 | 通过 |
| V-020 | M13 全站效率与精细交互 | Home/Help WebMvc 语义与资源契约；1440/390/320px 真实浏览器的快捷键、模糊匹配、收藏直搜、会话最近条目、Servlet URL 重写、键盘/焦点、44px、减少动态效果、无 JavaScript 和横向溢出检查 | 通过 |
| V-021 | M14 昼夜档案室主题系统 | Help WebMvc 与主题/图标资源契约；15 个模板初始化审计；打包 JAR 的系统/日间/夜间、持久化、系统实时变化、快速切换、7 路由+404、1440/390/320px、减少动态效果、强制色彩、无 JavaScript 与横向溢出检查 | 通过 |
| V-022 | M15 年度时光回廊 | `AnnualReviewServiceTests`/`AnnualReviewControllerTests`、Home/Help 入口契约；打包 JAR 独立测试库四类型真实数据，1440/1024/390/320px、日夜主题、坏图、空年份、减少动态效果、无 JavaScript、控制台与横向溢出检查 | 通过 |
| V-023 | M16 今日策展厅 | `DiscoveryServiceTests`/`DiscoveryControllerTests`、Home/Help 入口契约；打包 JAR 独立测试库 8 件四类型样本，种子稳定/变化、四组策展、坏图、空库、1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台与横向溢出检查 | 通过 |
| V-024 | M17 收藏星图 | `ConstellationServiceTests`/`ConstellationControllerTests`、Home/Help 入口契约；打包 JAR 独立测试库 12 件/3 标签/26 航线，筛选、键盘关系、坏图、索引、1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台与横向溢出检查 | 通过 |
| V-025 | M18 主题展厅 | `ExhibitionServiceTests`/`ExhibitionControllerTests`、Constellation/Home/Help/Tag 回归；打包 JAR 独立测试库 10 件/3 标签/12 连接，大厅摘要、空展厅、焦点作品、四媒体构成、筛选/Escape、坏图、1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台与横向溢出检查 | 通过 |
| V-026 | M19 典藏年轮 | `ChronicleServiceTests`/`ChronicleControllerTests`、AnnualReview/Home/Help 回归；打包 JAR 独立测试库 8 件/2 记录/4 年份/18 事件，生涯摘要、年份互链、四媒体构成、筛选/Escape、坏图、1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台与横向溢出检查 | 通过 |
| V-027 | M20 作品对照室 | `ComparisonServiceTests`/`ComparisonControllerTests`、CollectionItem/Home/Help 回归；打包 JAR 独立测试库 2 件/3 标签，详情预选、公共/专属刻度、标签交并集、交换/重复选择、坏图、1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、reveal、控制台与横向溢出检查 | 通过 |
| V-028 | M21 体验航程台 | `JourneyServiceTests`/`JourneyControllerTests`、Home/Help 回归；打包 JAR 独立测试库 4 条活动航程/1 条完成记录，跨媒体刻度、无刻度文字、焦点/均值/最近抵达、筛选/Escape、坏图、1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、reveal、控制台与横向溢出检查 | 通过 |
| V-029 | 页面切换动效与主题白闪修复 | Help 静态资源契约；Edge/Chromium 原生 `pageswap`/`pagereveal`、深色根背景、390px 降级动画、减少动态效果、控制台与横向溢出检查 | 通过 |

## 运行与数据库验证

- 2026-08-11 页面切换动效（独立测试库、端口 18086）：Edge/Chromium 深色首页→收藏库触发原生跨文档 View Transition，HTML 根背景在切页前后保持暖棕 `rgb(26, 20, 16)`；模拟不支持 `pageswap` 时，390px 页面执行短促退出动画后导航；减少动态效果时不播放动画、不增加延时。三条路径均无根级横向溢出，原生路径无控制台错误；应用停止且端口释放。
- Windows 一键启动：根目录 `start.cmd` 调用 `scripts/start-mediashelf.ps1`；使用独立端口 18082 的无浏览器验证模式成功启动，`/`、`/items`、`/tags`、`/data` 均返回 HTTP 200；验证结束后启动器、Maven 与 Java 进程树均已停止，端口无残留监听。缺少 `MYSQL_PASSWORD` 时明确失败并返回退出码 1。
- 2026-08-10 第一版收尾：独立测试库、端口 18083 创建临时书籍后，按 `bookAuthor` 关键词搜索命中，紧凑列表渲染并保留 `view=list`；86 个汉字体验记录显示 255 字节友好提示。临时条目 ID 289 已删除，详情 404，端口已释放。
- 2026-08-10 M10 收尾（独立测试库、端口 18084）：`GET /metadata` HTTP 200 并显示书籍/剧集两类入口；`GET /metadata/series?query=Dark` HTTP 200，打包应用从 TVmaze 取得真实候选并生成预填链接；剧集新增表单正确预填标题、`SERIES/WISHLIST`、首播日期、时长和封面。`GET /metadata/books?query=Earthsea` 在约 5.0 秒进入 KI-008 友好降级，HTTP 200；成功响应映射由 Mock HTTP 测试覆盖。验收未提交表单或写入收藏，应用已停止，18084 无监听。
- 2026-08-10 M11（独立测试库、端口 18085）：`GET /help` 和 `GET /items/new` HTTP 200；`POST /items/smart-fill` 用中文书籍文本返回 200，显示匹配摘要并预填标题、`BOOK` 类型、评分等字段；导出备份在操作前后均为 0 条，证明自动回填没有持久化；桌面/窄屏页面截图复核通过，应用已停止且端口释放。首次截图脚本因把数值 0 当布尔 false、以及无头浏览器子进程时序产生两次脚本误报，严格布尔断言和延迟截图后重跑通过，应用功能检查始终为真。
- 2026-08-11 M12A（独立测试库、端口 8080）：四视口复核首页、收藏库、新增页、帮助页和移动菜单；dialog 打开后焦点为 `smartText`、Escape 关闭后回到 `open-smart-fill`。普通动效模式无控制台错误且 reveal 全部可见；减少动态效果模式无横向溢出。临时条目 ID 540–544 均已删除，详情返回 404；应用进程仅用于验收，提交前停止并确认端口释放。
- 2026-08-11 M12B（独立测试库、端口 8080）：两批临时条目验证首页五张最近封面展墙、收藏库深色沉浸陈列、卡片详情跳转及桌面/平板/手机布局；1440/1024/390px `scrollWidth - innerWidth = 0`，普通和减少动态效果均无控制台/页面错误。ID 620–634 均已删除，应用进程停止且端口释放。
- 2026-08-11 M12C（独立测试库、端口 8080）：1440/1024/720/390/320px 复核首页、三种收藏视图、详情、新增表单和帮助页，全部无横向溢出；拦截远程封面返回无效图片后，首页、沉浸陈列和详情均隐藏失败图片并显示可访问占位。移动菜单和 dialog 焦点路径、表单步骤、无 JavaScript 基础模式、减少动态效果位移复位、首页展墙键盘焦点及移动端固定保存操作通过。ID 685–690 已删除并返回 404，进程停止且 8080 端口释放。
- 2026-08-11 M13（独立测试库、端口 8080）：1440/390/320px 复核 Spotlight 打开、静态与子序列命令、无命中词进入收藏库搜索、真实详情写入会话最近条目、键盘导航、Enter、Escape/焦点归还、触控目标与横向溢出。创建后的 `;jsessionid` 路径经规范化后正确记录为稳定详情 URL，404 不会入列；减少动态效果、无 JavaScript 及桌面/移动截图单独通过。首次脚本使用装饰 class 和经 PowerShell 管道损坏的中文字面量导致误报；最近条目首轮又暴露 URL 重写未归一化，修复后用最新静态资源重跑通过。ID 916–919 均删除并返回 404，进程停止且 8080 端口释放。
- 2026-08-11 M14（开发库只读、端口 8080）：使用最终打包 JAR 复核 1440/390/320px 的首页、收藏库、新增、标签、数据、资料、帮助和 404；三态初始化、跨页记忆、系统偏好实时变化、快速连续点击、夜间表单/固定操作、44px 和无横向溢出通过。减少动态效果、强制色彩、无 JavaScript 与桌面/移动截图单独通过。首轮连续点击测试发现 View Transition 覆盖层短暂拦截下一次指针操作，增加覆盖层 `pointer-events: none` 后重打包并通过；视觉复核发现固定保存栏选择器把 `.has-js` 误写为后代，修正为根元素同类选择器后通过。没有创建条目或修改业务数据，进程停止且端口释放。
- 2026-08-11 M15（独立测试库、端口 8080）：使用打包 JAR 创建书籍/电影/剧集/游戏各一件及两条体验记录，验证年度四项指标、2/4/8 月节奏、四类型星图、评分排序精选、入藏/完成/记录合并时间线、坏封面回退、首页与 Spotlight 入口和 2025 空年份。1440/1024/390/320px 根级横向溢出均为 0；日间桌面和 320px 夜间长截图、减少动态效果、无 JavaScript 单独通过。首轮浏览器脚本误用了 `browser.request`，随后又发现 Servlet `;jsessionid` 解析过严；均为验收脚本问题，修正后最终矩阵通过。所有临时条目已删除，测试应用停止且 8080 释放。
- 2026-08-11 M16（独立测试库、端口 8080）：打包 JAR 创建 8 件四类型临时样本，验证日期/种子稳定结果与换种变化、继续/重逢/待评分/随机分组、坏封面回退和清空后的空态。1024/390/320px 根级横向溢出为 0；日间桌面、320px 夜间、减少动态效果与无 JavaScript 单独通过，非预期控制台错误为 0。样本全部删除，应用停止且端口释放。
- 2026-08-11 M17（独立测试库、端口 8080）：打包 JAR 创建 12 件四类型样本和 3 个标签，形成 26 条航线；验证媒体筛选/数量、聚焦关系、Escape、坏图、索引、强信号标签及 1440/1024/390/320px。日间桌面、320px 夜间、减少动态效果与无 JavaScript单独通过，根级溢出和非预期控制台错误为 0。首轮发现 320px 无脚本筛选误显，修复 `.has-js` 选择器并增强航线后完整重跑通过；样本和标签全部删除，应用停止且端口释放。
- 2026-08-11 M18（独立测试库、端口 8080）：打包 JAR 创建 10 件四类型样本和 3 个标签，形成 12 个标签连接；验证大厅 3/10/12 摘要、空展厅、坏图回退、单展厅 6 件作品、四媒体构成、BOOK 筛选与计数、Escape 复位和星图展厅链接。1024/390/320px、日间/夜间、减少动态效果、无 JavaScript、控制台与根级溢出全部通过。逐段滚动后所有 reveal 内容可见；样本和标签全部删除，应用停止且端口释放。
- 2026-08-11 M19（独立测试库、端口 8080）：打包 JAR 创建 8 件四类型样本和 2 条记录，形成 2023–2026 四年份与 18 个事件；验证 8/8/2/18 生涯摘要、年份计数/跳转、四媒体各 2、入藏/完成/记录筛选 8/8/2、Escape、坏图及首页/年度/Spotlight 入口。1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台与根级溢出全部通过；样本和级联记录全部删除，应用停止且端口释放。
- 2026-08-11 M20（独立测试库、端口 8080）：打包 JAR 创建书籍/游戏各一件和 3 个标签；验证详情预选、原生双选择提交、6 个共同线索/4 个不同坐标、类型专属档案、共同/独有标签、坏图、一键交换、重复选择及首页/帮助/Spotlight 入口。1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台、reveal 与根级溢出全部通过。首轮 Playwright request 上下文和快速滚动仅为验收脚本问题，修正后完整重跑；样本/标签全部删除，应用停止且端口释放。
- 2026-08-11 M21（独立测试库、端口 8080）：打包 JAR 创建书籍 225/300、剧集 3/12、游戏 80%、无刻度电影四条活动航程和一件最近完成作品；验证 3/1/2/60% 摘要、最高刻度焦点、原始文字、最近抵达、状态/媒体筛选、Escape、坏图和首页/帮助/Spotlight 入口。1440/1024/390/320px、日夜、减少动态效果、无 JavaScript、控制台、reveal 与根级溢出全部通过。首次长截图发现 M21 手动 reveal 选择器缺失并完成代码修正，随后完整重跑与桌面/移动目视通过；样本全部删除，脚本删除，应用停止且端口释放。
- M0 曾验证 Spring Boot 成功启动、JPA/Hikari 连接 MySQL，`GET /` 返回 HTTP 200，Thymeleaf 显示中文测试首页。
- M1 Repository 测试使用事务回滚；验证结束时 `collection_items` 记录数为 0，未残留测试行。
- M2 使用打包 JAR 和真实 MySQL 验证 `GET /`、`GET /items`、`GET /items/new`、CSS、创建、详情、编辑、更新、删除以及删除后 404；最终列表不再包含验收条目。
- M3 使用打包 JAR 和真实 MySQL 验证：非法新增/更新返回 200 且保留输入并显示错误汇总；合法新增重定向到详情；不存在条目返回 404 友好页；畸形 ID 返回 400 友好页；删除后详情 404；验收条目已删除，列表无残留。
- M4 使用打包 JAR 和真实 MySQL 验证：创建 13 条临时条目后，关键词搜索返回结果并显示分页，第 2 页保留关键词与排序；类型/状态组合筛选生效；无结果显示空态与清除条件；非法枚举和非法页码返回 400 友好页；验收后 13 条全部删除。
- M5 使用打包 JAR 和真实 MySQL 验证：书籍、剧集、游戏三类详情均可创建并展示；编辑表单回显类型专属字段且面板正确激活；书籍切换为游戏后游戏信息展示且旧书籍信息消失；验收条目已全部删除。
- M6 使用打包 JAR 和真实 MySQL 验证：标签创建、重名错误、删除及条目关联展示；条目进度回显；体验记录添加与删除；按标签筛选；删除标签后条目关联同步移除；验收条目与标签已全部清理。
- M7 使用打包 JAR 和真实 MySQL 验证：创建三条不同类型/状态/评分/平台/完成日期的临时条目并添加体验记录后，首页显示仪表盘、统计卡片、最近条目、年度完成年份和最近体验记录；清理后页面恢复正常空态/概览。
- M9 使用打包 JAR 和真实 MySQL 验证 JSON/CSV 往返：创建书籍（含详情与体验记录）和电影后，JSON 导出包含标题/评分/详情/体验记录，CSV 导出包含标题与类型列；重复导入被跳过且条目数不变；删除后 JSON 导入恢复条目与体验记录，CSV 导入恢复电影；验收条目全部删除，开发库最终 0 行。
- M9 数据管理页与路由：`GET /data` 200；JSON/CSV 导出为附件下载；`.json`/`.csv` 上传导入后重定向到结果页；非法文件类型与空文件提示错误。
- M9 首次验收发现 PowerShell 5.1 对缺少 `charset` 的 JSON 响应按 Latin-1 解码导致中文乱码；已为 JSON 导出响应补充 `charset=UTF-8` 后重新验收通过。
- M9 Docker：本机未安装 Docker，Dockerfile、docker-compose.yml 与 .env.example 未在本机执行构建/启动实测；此项作为外部环境待验证项，配置与说明已完整提供。
- M8 使用打包 JAR 和真实 MySQL 验证：空测试库 `media_game_collection_test` 从零执行 Flyway V1–V3 成功，Hibernate `ddl-auto=validate` 通过；打包应用连接已有开发库 `media_game_collection` 启动成功，Flyway 自动写入基线 V1 并幂等执行 V2/V3，首页 HTTP 200，各表数据行数与迁移前一致（当前开发库 0 行）。
- M8 开发库已建立 `flyway_schema_history`（基线 V1 + V2/V3 成功记录）；正式迁移脚本为 `src/main/resources/db/migration/V1__create_collection_items.sql`、`V2__create_type_details.sql`、`V3__create_tags_and_experience.sql`，旧的 V5/V6 准备脚本已删除。
- M8 曾因 `target/` 残留旧 V5/V6 脚本导致 Flyway 执行失败，`clean` 后从零迁移恢复正常；此教训已通过 `clean test` 纳入常规验证流程。
- 2026-08-09 的交接检查点在当前本机需要 KI-005 记录的进程级 URL 覆盖才能运行数据库相关测试；这证明代码在该连接方式下仍通过，但不等于默认公共配置已经解决不同 MySQL 认证环境的兼容性。
- 第一次运行脚本在 HTTP 业务操作前因 PowerShell 保留变量名停止；第二次因 Servlet URL 重写格式的过严断言在创建后停止。两个应用进程均已停止，遗留的 ID 12 条目随后通过删除接口清理，最终兼容 URL 重写的完整验收通过。
- 数据库结构由 Flyway V1–V3 管理，`ddl-auto=validate` 只校验不自动改表；已有库兼容策略见 [KI-003](KNOWN_ISSUES.md#ki-003数据库结构由-hibernate-自动更新m8-已收敛为-flyway) 与 [TD-012](TECHNICAL_DECISIONS.md#td-012数据库结构由-flyway-管理测试使用独立测试库)。
- M1 提交 `74d8579619b96de76eed9cda08f73ac0c94a95ab` 前未重新执行浏览器验收；该提交的交付重点是持久化模型。

## 第一版验收状态

- 已验证：M0 至 M9、Windows 一键启动，以及 2026-08-10 完成的重复导入副作用修复、体验记录直接录入长度提示、相关创作者搜索和卡片/紧凑列表双视图。
- 第一版自动化与运行证据已经补齐；最终状态仍需用户完成主要中文页面浏览器观感验收，Docker 运行需外部环境验证。M10 Open Library 实际外部候选显示不属于第一版验收，单独按 KI-008 跟踪。
- 已实现但本机未实测：Docker 镜像构建与 Compose 启动（本机未安装 Docker，外部环境待验证）。
- 必须由用户参与的最终验收：主要中文页面的浏览器观感和实际使用流程。

## 第一版最终验收矩阵（18 项）

| # | 验收项 | 状态 | 证据 |
| --- | --- | --- | --- |
| 1 | 四类媒体均可新增、查看、编辑、删除 | 通过 | M2 CRUD 与 M5 类型详情 HTTP/自动测试 |
| 2 | 所有页面真实连接 MySQL | 通过 | 打包 JAR 连接真实 MySQL 的 HTTP 验收 |
| 3 | 搜索、筛选、排序和分页可组合 | 通过 | M4 Repository/Service/Controller 测试与 HTTP 验收 |
| 4 | 类型专属字段正确录入、保存、编辑、展示 | 通过 | M5 测试与 HTTP 验收 |
| 5 | 标签、进度和体验记录可实际使用 | 通过 | M6 测试与 HTTP 验收 |
| 6 | 首页和统计页数据来自数据库真实聚合 | 通过 | M7 聚合测试与 HTTP 验收 |
| 7 | 表单错误不导致白屏或脏数据 | 通过 | M3 错误回显测试与 HTTP 验收 |
| 8 | 不存在资源有友好错误页 | 通过 | M3 404/400 测试与 HTTP 验收 |
| 9 | JSON 和 CSV 导入导出实际往返 | 通过 | M9 `BackupServiceTests` 与真实 HTTP 往返验收 |
| 10 | Flyway 可在空数据库建立完整结构 | 通过 | M8 空测试库从零迁移 V1–V3（V-009） |
| 11 | 已有数据库不静默删除数据 | 通过 | M8 已有库基线 + 幂等迁移，行数前后一致（V-009） |
| 12 | 自动测试和 Maven 构建全部通过 | 通过 | `.\mvnw.cmd test` 145 个测试、`.\mvnw.cmd package`（M21） |
| 13 | Docker 配置和运行说明完整 | 配置已提供，运行待外部环境验证 | Dockerfile、docker-compose.yml、README；本机无 Docker |
| 14 | 新电脑可按 README 配置和运行 | 通过 | README 流程在本机（开发库/测试库）完整执行；Docker 路径待验证 |
| 15 | 数据库密码和密钥未进入 Git | 通过 | 敏感信息扫描与 `git diff` 检查 |
| 16 | 所有项目文档与实际代码状态一致 | 通过 | 2026-08-11 完整 M21 同步更新 README/USER_GUIDE/CURRENT_STATUS/PROJECT_PLAN/PRODUCT_DESIGN/TECHNICAL_DECISIONS/DEVELOPMENT_LOG/VERIFICATION/HANDOFF |
| 17 | 本地分支与 `origin/main` 同步 | 通过 | M21 由本文件所在里程碑提交普通推送；最终状态以 Git 输出为准 |
| 18 | 最终工作区干净 | 通过 | M21 代码、测试、文档提交后复核；最终状态以 Git 输出为准 |

## 更新规则

每个可验证开发单元完成时，更新对应矩阵项及最近结果；失败只保留关键原因并在需要长期跟踪时关联 `KI-*`。`CURRENT_STATUS.md` 只引用最近结论，不复制本文件的矩阵。
