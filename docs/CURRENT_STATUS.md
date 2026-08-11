# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M21 已完成并验证
- 当前开发单元：页面切换动效与主题白闪修复（无编号独立批次）— `DONE`
- 任务状态：实现与验证已完成；当前工作区尚未提交、尚未推送

## 本轮修改范围（page-transition）

**目标**：站内页面不再直接闪切；为支持跨文档 View Transition 的浏览器提供清晰但克制的旧页退出/新页进入动画，为不支持的浏览器提供链接级降级动画，并消除深色主题切页时露出默认白色画布的问题。

### 已改动文件

- `static/css/app.css`：HTML 与 View Transition 过渡层使用当前主题纸张色；根页面采用 0.26 秒退出和 0.52 秒进入动画；新增无原生转场浏览器的进入/退出动画；减少动态效果时全部关闭。
- `static/js/theme-init.js`：首帧同步写入主题背景色，并检测 `pageswap` 能力以启用降级路径。
- `static/js/app.js`：新增站内普通链接降级转场，跳过外部链接、下载、新窗口、修饰键和同页锚点；主题切换同步维护根背景色。
- `HelpControllerTests`：增加原生转场、主题背景、降级路径和无障碍规则的静态资源契约。

### 验证结果

- bundled Node 对 `app.js`、`theme-init.js` 的语法检查通过。
- `HelpControllerTests`：2 个测试通过。
- `.\mvnw.cmd package`：145 个测试，0 失败、0 错误，BUILD SUCCESS，并生成最新 JAR。
- Edge/Chromium：1280px 深色首页→收藏库触发原生 `pageswap`/`pagereveal`，根背景全程为暖棕主题色，无控制台错误、无横向溢出。
- 390px 降级模拟：旧页退出 class 与动画生效，约 180ms 后导航；目标页无横向溢出。
- `prefers-reduced-motion: reduce`：降级动画为 `none`，导航不增加人为等待。

### 工作区与 Git

当前基线仍为 `main` 的 `9baa984`，与本地跟踪的 `origin/main` 一致。上述页面转场代码、测试和文档仍是未提交修改；未强推、未变基、未改写历史。

## 本轮修改范围（color-rework）

**目标**：深色模式"宁静的书房"（暖棕色调）、浅色模式"明亮的海边别墅"（沙色/纯白/海洋蓝）；取消鼠标光晕与卡片 3D 倾斜特效；减少色块应用。

### 已改动文件

#### `src/main/resources/static/css/app.css`
- **`:root` tokens**：`--paper/#f8f6f1`、`--surface/#ffffff`、`--ink/#18181b`（去蓝绿）、`--navy/#1b4f6e`（纯净海洋蓝）、`--copper/#b5633a` 等全量更新。
- **`:root[data-theme="dark"]` tokens**：`--paper/#1a1410`、`--surface/#201611`、`--ink/#f0e8d8`（羊皮纸白）、`--navy/#6b8f72`（鼠尾草绿替代冷钢蓝）、`--copper/#c8922a`（琥珀金）、`--line/#3a2e24`、`--glass` 暖色底。
- **深色模式全部组件覆盖**：hero、header、nav、panels、filter-bar、form inputs、buttons、item-card、badges、dialogs、review、discovery、constellation、exhibition — 冷色调全部替换为暖棕系。
- **`stat-card-primary`**：navy 渐变背景移除 → 白底 + 左边框 navy accent。
- **Badges**：重色块 → 极浅底色 + 彩色细边框。
- **`item-card`**：`::before` spotlight `display:none`，倾斜 CSS 移除，hover 改为简洁阴影。
- **零散硬编码修复**：`#314f58` → `#3d2c1e`、`rgba(9,24,30,.12)` → `rgba(20,12,8,.12)` 等。

#### `src/main/resources/static/js/app.js`
- `setupPointerLight()` 函数体及调用完全删除（`--pointer-x/y` 鼠标追踪）。
- `setupTiltCards()` 函数体及调用完全删除（3D tilt + `--card-light-x/y` glow）。

## 工作区与 Git

配色重构提交 `ce39d3d` 保存于 `main`，`origin/main` 同步，无 force-push / rebase / 历史重写。

## 验证结果

- `.\mvnw.cmd test`：**145 个测试，0 失败，0 错误**，BUILD SUCCESS。
- 纯 CSS/JS 变更，无业务逻辑修改、无 Thymeleaf `th:*` 属性删除、无新增外部依赖。


## 本轮精修范围（frontend-polish）

**目标**：降低"AI味"，使界面更接近真实产品。策略：华丽但克制——私人典藏馆/归档室氛围。

### 已改动文件

#### `src/main/resources/static/css/app.css`
- **`.hero-explore` / `.hero-explore-item` / `.hero-explore-mark`**：新增首页导航芯片组样式，pill 圆角、hover 上浮、copper 高亮。
- **dark mode patch**：`.hero-explore-item` 在 `data-theme="dark"` 下的边框、背景与 hover 状态。
- **`.button` 系统**：hover 提升 -2px + 阴影层次，`:active` 按压 scale(.975)，各变体独立阴影，更具物理感。
- **`.feature-card`**：新增 hover 过渡（上浮 -3px + 铜色边框 + 阴影），`.feature-icon` 获得平滑过渡。
- **`.item-card` 媒体类型分化**：新增 `--card-accent-rgb` 变量，hover 时边框颜色由类型决定；新增顶部 3px 彩条（`:after` strip）随 hover 从左到右展开。
- **`.collection-list .item-card:hover`**：改为 `translateX(4px) translateY(-1px)` 斜向滑动，更有方向感。
- **`.view-switcher`**：active pill 加深阴影，hover 态与 active 态分离，最小高度收紧。
- **`.detail-cover`**：改为 `position: sticky; top: 98px`，hover 加深阴影；`metadata-list dt` 改为小写字母 + tracking 排版。
- **`.notes-section`**：铜色左边框收为 3px + 圆角右侧，hover 淡显背景色，更温暖。
- **`.form-steps li`**：加 `border: 1px solid transparent` + 过渡，`.is-current` 状态加阴影提升。

#### `src/main/resources/templates/index.html`
- **footer**：由单行文字改为 `.footer-inner` flex 布局 + `.footer-brand` + `.footer-links`（帮助 / 数据管理）。

## 工作区与 Git

前端精修提交保存于本轮，M0–M21 历史完整，无 force-push / rebase / 历史重写。

## 验证结果

- `.\mvnw.cmd test`：**145 个测试，0 失败，0 错误**，BUILD SUCCESS。
- 玻璃态仅用于允许范围（Header、Spotlight、filter-bar、Dialog 等），内容卡与表单区无 backdrop-filter。
- 无新增外部依赖、无 SPA 迁移、无业务逻辑修改、无 Thymeleaf `th:*` 属性删除。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：本机 Java 访问 Open Library 超时；不影响本轮精修。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`。
- KI-005（`WORKAROUND`）：本机 MySQL 认证需回环地址进程级覆盖；公共配置未放宽。
- Docker 镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 未来 JDK 代理警告为非阻塞 KI-001。

## 准确下一步

1. 由用户在实际浏览器中确认页面切换的速度与位移是否符合预期；需要更快或更柔和时只调整本批次 motion 参数。
2. 用户明确授权后，将页面切换代码、测试和职责文档作为单一目的提交并普通推送；当前不得声称已提交或已同步。
3. 闭合该维护批次后，如继续产品开发，再为 M22 定义单一范围和验收矩阵。

## 恢复与复核命令

```powershell
git status --short --branch
git log -8 --oneline --decorate
.\mvnw.cmd test
.\mvnw.cmd package
```
