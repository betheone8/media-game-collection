# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M21 已完成并验证
- 当前开发单元：配色重构与鼠标特效清理（无编号独立批次）— `DONE`
- 任务状态：配色重构已完整实施并验证通过，commit `ce39d3d` 已推送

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

若继续视觉精修，建议方向：
1. narrative 页面（review / chronicle / discover / constellation / exhibitions / compare / journeys）统一 hero 高度与内容卡风格；
2. 全局 `@keyframes` reveal 动画时序调优；
3. 移动端 390/320px 断点复核，重点检查 hero-explore chips 换行与 detail-cover sticky 行为。

## 恢复与复核命令

```powershell
git status --short --branch
git log -8 --oneline --decorate
.\mvnw.cmd test
.\mvnw.cmd package
```
