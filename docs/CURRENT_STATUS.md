# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M21 已完成并验证
- 当前开发单元：M21 体验航程台 — `DONE`
- 任务状态：M21 已完整实现并验证；项目梗概、接收方式、阅读路径和逐目录文件职责已补入交接指南

## 工作区与 Git

M21 已由 `1b0bac9 feat: complete M21 experience journey desk` 保存并普通推送，当时本地 `HEAD`、`origin/main` 和 GitHub 远端一致。随后开始本轮纯文档交接增强；不修改产品代码、数据库或依赖，最终提交和同步状态仍以 Git 复核为准。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。临时浏览器脚本已删除，截图保留在忽略的 `target/`；测试样本全部清理，应用停止且 8080 端口释放。

## M21 完成范围

- 新增 `/journeys` 体验航程台：只读取进行中、已搁置和最近完成作品，不创建航程实体、快照或额外业务数据。
- 书籍与剧集只在当前量和总量同时存在时换算百分比；游戏使用显式百分比。电影、缺少分母和只记录游玩时长的作品保留原始文字，不进入平均值与临近完成统计。
- 服务端提供航程摘要、最高可测进度焦点、全部未完航程和最近六件抵达作品；每件均可直达编辑进度或详情。
- JavaScript 只增加状态/媒体类型筛选、数量播报与 Escape 复位；无脚本时全部航程内容仍可用。首页、帮助和 Spotlight 均有入口。
- 视觉采用“深海航程控制台”：雷达光环、玻璃仪表台、焦点展台、进度环与抵达清单。没有数据库结构、Flyway、依赖、环境变量、外部服务或密钥变化。

## 最近验证

- M21 Service/Controller 与 Home/Help 回归定向测试共 9 个通过；reveal 修正后资源与页面回归 4 个通过。
- `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：145 个测试，0 失败、0 错误，并生成可执行 JAR；共享 JavaScript 使用工作区 Node 完成语法检查。
- 交接增强后重新执行完整测试与打包仍为 145 个测试通过；指南覆盖 151 个受跟踪源码/配置/测试文件名，Markdown 相对链接、差异空白和敏感模式静态检查通过。
- 打包 JAR 显式连接独立测试库，临时创建 4 条活动航程和 1 条完成记录；页数/集数/游戏百分比、电影无刻度、焦点、均值、最近抵达、筛选/Escape 和坏图全部通过。
- 1440/1024/390/320px、日夜主题、减少动态效果、无 JavaScript、逐项 reveal、控制台和根级横向溢出通过；桌面日间与 320px 夜间长截图目视通过。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响体验航程台。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`；M21 不读取或修改体验记录。
- KI-005（`WORKAROUND`）：本机 MySQL 认证在部分命令中需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

完成本轮交接指南的文档校验、提交、普通推送及 `HEAD == origin/main`/干净工作区复核。后续若继续开发，应先定义 M22 的单一产品目标、验收矩阵和文档边界，不重复实现 M11–M21；若只做视觉或代码精修，先写清允许修改的页面、禁止改变的业务规则和浏览器验收矩阵。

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
