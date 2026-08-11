# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M14 已完成、验证并同步
- 当前开发单元：M14 昼夜档案室主题系统 — `DONE`
- 任务状态：完整 M14 保存并同步后暂停，等待用户下一条指令

## 工作区与 Git

M11、M12A、M12B、M12C 已由 `529cd03`、`9f55453`、`ef963bc`、`11a5911` 保存，M12 无 JavaScript 回填收尾由 `90d714e` 保存。M13 的 Spotlight 中间检查点为 `28047e3`，完整 M13 由 `536b1fb` 收束。M14 代码、测试和文档由本里程碑提交统一保存并普通推送；准确提交 ID 和同步关系必须以 `git rev-parse HEAD`、`git rev-parse origin/main` 与 `git status --short --branch` 复核。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。阶段交付后工作区应干净，`main` 与 `origin/main` 应指向同一提交。

## M14 完成范围

- 公共头部增加“跟随系统 / 日间档案室 / 夜间档案室”三态主题控制；偏好保存在浏览器本地，跨页面和刷新保持，系统模式会实时响应操作系统深浅色变化。
- 每个完整页面在 CSS 前同步加载极小 `theme-init.js`，在首次绘制前解析偏好并设置 `color-scheme`，避免先亮后暗；存储不可用时安全回退为系统偏好。
- 夜间主题不是简单反色：重绘背景环境光、导航玻璃、内容实体卡、表单控件、固定操作栏、帮助/资料/错误页、状态徽章和 Spotlight，对正文、封面与功能层保持清晰层次。
- 支持原生 View Transition 的浏览器从主题按钮位置展开短促圆形转场；连续快速切换不会积压或阻断下一次点击，减少动态效果时立即切换。
- 主题按钮只在脚本初始化成功后显示；无 JavaScript 时不留下死按钮，继续使用稳定日间主题与完整主导航。强制色彩保留系统轮廓，320/390px 保持 44px 目标和无横向溢出。
- 新增本地 SVG 站点图标，15 个完整模板统一加载主题初始化、图标和共享样式；没有修改 Java 业务规则、数据库、Flyway、Maven 依赖、环境变量或外部服务。

## 最近验证

- JavaScript 语法、15/15 完整模板资源契约、`git diff --check` 和定向 `HelpControllerTests` 通过。
- 按 KI-005 的本机回环测试库进程级 URL 执行 `.\mvnw.cmd test`：114 个测试，0 失败、0 错误；Flyway V1–V3 校验正常。
- 使用相同安全边界执行 `.\mvnw.cmd package`：114 个测试全部通过并生成可执行 JAR；最终 CSS 修正后再次打包结果相同。
- 使用打包 JAR 的 Edge/Chromium 矩阵覆盖 1440×1000、390×844、320×640；7 个核心路由、404、主题初始化/循环/跨页记忆、系统偏好实时变化、快速连续切换、44px 和横向溢出均通过。
- 单独复核减少动态效果、强制色彩与无 JavaScript；桌面/移动截图目视确认实体内容、夜间玻璃、表单和固定操作层级正常。
- 本阶段不创建任何验收条目，没有持久数据需要清理；验收应用进程已停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响本地收藏与 M14。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，产品限制为 UTF-8 255 字节；M14 未修改该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

不自动开始 M15。用户已明确以完整 M13、M14 等里程碑作为保存、上传和暂停单位，不使用字母子阶段作为等待点。收到下一条指令后先只读复核 Git 与文档，再将目标收敛为一个完整里程碑；不得自动扩展数据库、凭据型资料服务或外部 AI。

## 恢复与复核命令

```powershell
git status --short --branch
git log -8 --oneline --decorate
git rev-parse HEAD
git rev-parse origin/main
Get-Content -Raw -Encoding UTF8 docs/CURRENT_STATUS.md
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
.\mvnw.cmd test
.\mvnw.cmd package
```

上述 URL 只能用于已确认目标为本机 `127.0.0.1` 的测试库，不得写入公共配置或用于远程数据库；不得输出 `MYSQL_PASSWORD` 的值。
