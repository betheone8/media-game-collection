# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M21 已完成并验证
- 当前开发单元：前端视觉精修（无编号独立批次）— `DONE`
- 任务状态：前端精修已完整实施并验证通过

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
