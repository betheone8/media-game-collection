# 当前状态

- 最后更新时间：2026-08-10
- 当前分支：`main`
- 当前 HEAD / 远程基线：`8a7fc13`（`HEAD` 与 `origin/main` 在 M11 开始前一致，最终以 Git 实际核验为准）
- 第一大部分：M0–M10 已完成、提交并同步
- 当前里程碑：M11 智能录入与站内引导 — `DONE`
- 项目阶段：第二大部分首个可验证开发单元已实现并完成本地验证；M11 工作区尚未提交或推送

## 工作区与 Git

M11 从干净且与 `origin/main` 一致的 `main` 开始。当前工作区只包含本开发单元的代码、页面、样式、测试和文档修改，没有切换分支、暂存、提交或推送，也没有覆盖用户的既有修改。

第一大部分最终同步提交为 `8a7fc13 docs: confirm first part synchronization`；更早的功能提交为 `85a0a44 feat: complete first release and M10 metadata enhancements`。M11 的实际提交状态必须以 `git status`、`git log` 和 `git rev-parse origin/main` 重新核验，不得根据本文虚构 Commit ID。

## M11 完成范围

- `SmartFillService` 按“字段名：内容”离线解析粘贴文本，支持中文/英文冒号与等号、常用中英文别名、多行简介/感想/主演、日期、带单位数字、布尔值和已有标签。
- 公共字段、书籍/影视/游戏专属字段均可回填；未显式填写类型时，作者/ISBN/页数、总集数/首播日期、开发商/游戏进度、上映日期等可靠线索可辅助推断分类。
- 多种媒体线索冲突时不强行分类；错误日期、空字段、重复字段、未知标签和未识别行提供可理解提示。
- `POST /items/smart-fill` 只把结果放回新增 `CollectionItemForm`，不调用保存；无状态输入默认“想要体验”，用户必须核对并主动点击“保存条目”。
- 新增表单加入原生粘贴对话框、匹配摘要、三步填写顺序、必填/可选标识和现场字段提示；保留 M10 外部资料预填作为并列入口。
- 新增 `GET /help` 与主导航“帮助”：三步上手、页面地图、可复制模板、分类边界、字段清单和 FAQ 使用渐进式展开。
- 桌面与窄屏响应式样式已复核；修正帮助页标题孤行和新增导航项导致的窄屏截断。

## 最近验证

- 定向测试：34 个，0 失败、0 错误。
- 进程级本机测试库 URL 覆盖下 `.\mvnw.cmd clean test`：111 个测试，0 失败、0 错误。
- 同一安全边界下 `.\mvnw.cmd package`：111 个测试全部通过并生成可执行 JAR。
- 打包应用连接独立测试库、端口 18085：`/help`、`/items/new`、中文自动匹配和书籍分类/回填均通过。
- 自动回填前后 JSON 导出条目数均为 0，证明没有数据库写入；进程停止且 18085 无监听。
- Edge 无头浏览器复核 1440px 帮助页和 500px 新增页；最终截图无导航截断或标题孤行。
- 数据库结构没有变化，Flyway 仍为 V1–V3；没有新增依赖、外部请求、API Key 或环境变量。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响 M11 离线自动填写、TVmaze 和本地核心功能。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，产品限制为 UTF-8 255 字节；M11 未修改该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

1. 用户在实际浏览器体验新增页“粘贴后自动填写”和站内“帮助”，重点确认字段别名、提示文字与阅读密度是否符合个人习惯。
2. 如用户明确授权 Git 操作，再检查完整差异、未跟踪文件、敏感信息和暂存清单，以单一目的提交 M11 并普通推送；未经授权不得自行提交或推送。
3. M12 或第二大部分下一目标由用户重新确定；不自动接入需要密钥的电影、游戏或外部 AI 服务。

## 恢复与复核命令

```powershell
git status --short --branch
git log -8 --oneline --decorate
git rev-parse HEAD
git rev-parse origin/main
Get-Content -Raw -Encoding UTF8 docs/CURRENT_STATUS.md
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
.\mvnw.cmd clean test
.\mvnw.cmd package
```

上述 URL 只能用于已确认目标为本机 `127.0.0.1` 的测试库，不得写入公共配置或用于远程数据库；不得输出 `MYSQL_PASSWORD` 的值。
