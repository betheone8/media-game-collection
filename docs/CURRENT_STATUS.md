# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M17 已完成并验证
- 当前开发单元：M17 收藏星图 — `DONE`
- 任务状态：M16、M17 均完整保存并同步后暂停，等待用户下一条指令

## 工作区与 Git

M16 基线为 `eb1ad4b feat: complete M16 daily discovery curation`，已普通推送。M17 代码、测试与文档由本里程碑提交统一保存并普通推送；准确提交 ID 和同步关系以 Git 命令复核。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。阶段交付后工作区应干净，`main` 与 `origin/main` 应指向同一提交。

## M17 完成范围

- 新增 `/constellation` 收藏星图：加载带标签的条目，优先展示最近更新的 24 件，以稳定坐标分布到书籍、电影、剧集、游戏四象限。
- 共同标签形成主航线，同媒体相邻作品形成辅助轨道；航线上限 36，页面另展示 Top 8 标签信号，避免个人库增长后失控。
- JavaScript 渐进增强提供四媒体筛选、实时数量、悬停/键盘聚焦关系高亮与 Escape 复位；无脚本仍显示完整星图、详情链接和文字关系索引。
- 页面采用“档案宇宙”视觉：星空主舞台、四象限、发光节点、航线、双列索引和信号舱；首页、帮助和 Spotlight 均有入口。
- 没有数据库结构、Flyway、依赖、环境变量、外部服务或密钥变化；只读聚合不修改标签或条目。

## 最近验证

- `ConstellationServiceTests`、`ConstellationControllerTests` 及 Home/Help 入口定向测试 8 个通过。
- `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：126 个测试，0 失败、0 错误，并生成可执行 JAR。
- 打包 JAR 显式连接独立测试库，临时创建 12 件四媒体样本和 3 个标签，形成 26 条航线；筛选、关系高亮、Escape、坏图、索引、Top 标签、1024/390/320px、日夜主题和横向溢出全部通过。
- 减少动态效果与无 JavaScript 单独通过；临时条目和标签全部清理，应用停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响收藏星图。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`；M17 不读取该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证在部分命令中需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

暂停开发并等待用户下一条指令。恢复时先复核 Git、文档、126 项测试基线和独立测试库状态；不要重复实现 M16/M17，也不要自行扩展数据库、凭据型服务或外部 AI。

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
