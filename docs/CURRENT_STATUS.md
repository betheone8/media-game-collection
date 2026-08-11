# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M18 已完成并验证
- 当前开发单元：M18 主题展厅 — `DONE`
- 任务状态：M18 完整保存并同步后暂停，等待用户下一条指令

## 工作区与 Git

M17 基线为 `14fa36d feat: complete M17 collection constellation`，已普通推送。M18 代码、测试与文档由本里程碑提交统一保存并普通推送；准确提交 ID 和同步关系以 Git 命令复核。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。阶段交付后工作区应干净，`main` 与 `origin/main` 应指向同一提交。

## M18 完成范围

- 新增 `/exhibitions` 主题展厅大厅与 `/exhibitions/{tagId}` 单展厅：直接把现有标签及其关联作品组织成私人展览，不创建展厅快照。
- 大厅保留全部标签（包括空标签），汇总去重的有标签作品数和标签连接数；每间展厅展示媒体种类、平均分及最多 4 件最近作品。
- 单展厅提供评分优先焦点作品、四媒体构成、完成数、平均分、渐进增强媒体筛选和完整文字目录；Escape 可复位筛选，无 JavaScript 时所有作品和链接仍可用。
- 首页、标签管理、收藏星图、帮助和 Spotlight 均有入口；视觉采用“私人博物馆展厅”，包含门票式摘要、错落封面墙、展厅门牌、构成光柱和移动端目录。
- 坏封面回退、日夜主题、减少动态效果、强制色彩、320px 与无脚本边界均闭合。没有数据库结构、Flyway、依赖、环境变量、外部服务或密钥变化。

## 最近验证

- `ExhibitionServiceTests`、`ExhibitionControllerTests`、Constellation/Home/Help/Tag 回归定向测试共 18 个通过。
- `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：130 个测试，0 失败、0 错误，并生成可执行 JAR。
- 打包 JAR 显式连接独立测试库，临时创建 10 件四媒体样本和 3 个标签，形成 12 个标签连接；大厅 3/10/12 摘要、空展厅、焦点作品、四媒体构成、筛选数量、Escape、坏图及星图联动全部通过。
- 1024/390/320px、日夜主题、减少动态效果、无 JavaScript、控制台和根级横向溢出单独通过；临时条目和标签全部清理，应用停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响主题展厅。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`；M18 不读取该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证在部分命令中需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

暂停开发并等待用户下一条指令。恢复时先复核 Git、文档、130 项测试基线和独立测试库状态；不要重复实现 M16–M18，也不要自行扩展数据库、凭据型服务或外部 AI。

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
