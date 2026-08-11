# 已知问题

本文件跟踪不能立即解决、可能复发或调查过程值得保留的问题。状态使用 `OPEN`、`INVESTIGATING`、`WORKAROUND`、`RESOLVED` 或 `WONT_FIX`。

## KI-001：Mockito/Byte Buddy 动态代理加载警告

- 状态：`OPEN`
- 环境：Java 21，执行 Spring Boot 测试时。
- 现象：测试通过，但输出 Mockito/Byte Buddy 关于未来 JDK 动态代理加载策略的警告。
- 预期：测试通过且不依赖未来可能受限的动态代理加载方式。
- 当前判断：是非阻塞的依赖兼容性提醒，不影响当前 Java 21 构建。
- 已采取措施：确认 M0、M1 测试和构建均通过；未为消除警告擅自升级依赖。
- 临时处理：保留警告并持续观察。
- 涉及范围：测试运行时与 Maven 测试依赖。
- 下一步：M9 整理发布配置时可再次评估官方推荐的 Mockito agent 配置；当前保留观察。

## KI-002：自动测试依赖本机 MySQL

- 状态：`WORKAROUND`
- 环境：当前默认测试配置。
- 现象：测试需要本机 MySQL、目标数据库以及 `MYSQL_PASSWORD` 环境变量；缺失时 Spring 上下文无法完成数据源初始化。
- 预期：主要自动测试可在隔离环境中运行，不依赖用户手工维护的数据库。
- 当前判断：M8 起应用上下文与 Repository 测试使用独立测试库 `media_game_collection_test`（由 Flyway 从零迁移），不再复用开发数据源；事务回滚仍避免残留行，但测试环境依赖本机 MySQL 仍然存在。
- 临时处理：运行测试前启动 MySQL 并只设置环境变量名称对应的本地值；不得将值写入仓库。
- 涉及范围：`application.properties`、`application-test.properties`、Spring Boot 上下文测试和 Repository 测试。
- 下一步：M9 发布准备阶段再评估 Testcontainers 或隔离 CI 数据库；当前独立测试库已避免开发库被测试数据污染。

## KI-003：数据库结构由 Hibernate 自动更新，M8 已收敛为 Flyway

- 状态：`RESOLVED`
- 环境：当前开发配置与已有 `media_game_collection` 数据库。
- 现象：M8 之前 Hibernate 自动更新 `collection_items`，并在 M5 创建 `book_details`、`screen_details`、`game_details`，在 M6 创建 `tags`、`collection_item_tags`、`experience_logs` 并补充详情进度列；当时无可从空库重建结构的版本化迁移。
- 预期：所有正式结构变化由 Flyway 管理，稳定配置只校验结构，并可安全兼容已有数据库。
- 当前判断：M8 已完成收敛，`ddl-auto=validate` 只校验结构，不再自动改表；不得改回 `update` 或 `create-drop`。
- 解决结果：新增正式迁移脚本 `V1__create_collection_items.sql`、`V2__create_type_details.sql`、`V3__create_tags_and_experience.sql`，删除旧的 V5/V6 准备脚本；启用 `spring-boot-starter-flyway` 与 `spring.flyway.baseline-on-migrate=true`，空库从零迁移、已有库自动基线并幂等兼容，均经实测验证。
- 涉及范围：JPA 映射、数据库配置及后续所有新增表。
- 下一步：后续所有结构变化必须新增 V4+ 迁移脚本并保持 `ddl-auto=validate`；不得再依赖 Hibernate 自动改表。

## KI-004：GitHub HTTPS 连接暂时不可用

- 状态：`WORKAROUND`
- 环境：2026-08-08，本地 `main` 向 `https://github.com/betheone8/media-game-collection` 推送。
- 现象：`git push origin main` 多次返回 443 连接超时或连接重置，只读 `git ls-remote` 同样失败。
- 预期：通过正常快进推送将本地已验证提交同步到 `origin/main`。
- 当前判断：M1 推送此前成功，当前错误发生在建立 HTTPS 连接阶段，未出现身份验证失败、拒绝更新或远程历史冲突提示，属于外部网络连通性问题。
- 已采取措施：核对远程地址、分支关系和本地提交，进行间隔重试；未强推、未改写历史、未切换分支。
- 解决结果：网络恢复窗口内的第 4 次有限重试成功，将 `74d8579..b28eee9` 正常快进推送至 `origin/main`；随后确认本地与远程引用一致。
- 复发记录：M2 提交 `52045d5` 创建后，正常推送连续出现 DNS 解析失败、443 超时和连接重置；10 次短间隔 TCP 探测均不可达。
- 最终解决：2026-08-09 网络恢复后，`fbf2ec7..925e84d` 已通过普通快进推送同步到 `origin/main`，随后确认本地和远程引用一致。
- 复发记录（M9）：2026-08-09 创建 `608aa0c` 后，`git push origin main` 连续 6 次因连接重置或 443 超时失败，`origin/main` 仍为 `ba09940`；保留本地提交并在交接文档中写明差异与恢复命令，第 7 次有限重试成功，`ba09940..33dbfb0` 已正常快进推送。
- 复发记录（M21）：2026-08-11 本机浏览器/系统 HTTPS 可访问 GitHub，但 Git 和 `curl` 直连 443 出现接收重置或连接超时。确认 Windows 系统代理已启用，而 Git 未继承；仅在单次命令中显式使用当前系统代理后，`fc60b72..1b0bac9` 普通快进推送成功。本机代理地址属于机器专属信息，未写入 Git 配置或项目脚本。
- 当前影响：远端代码完整可用，但同一机器以后仍可能在 Git 直连时复发；这不是认证失败、分支冲突或 GitHub 仓库损坏。
- 后续处理：先比较系统请求与 Git 的网络路径，确认代理来源和安全性后只对单次 `git push`/`git ls-remote` 传入代理；不要把本机代理地址写入仓库、全局 Git 配置或交接给其他机器。始终先保存本地提交并记录本地/远程差异，禁止用强推、变基或历史改写绕过网络问题。

## KI-005：本机 MySQL 公钥检索认证要求

- 状态：`WORKAROUND`
- 环境：2026-08-09，Java 21、MySQL 8.4，默认开发数据源指向本机 `127.0.0.1:3306`。
- 现象：`MYSQL_PASSWORD` 已存在且 MySQL 端口可连接，但直接执行 `.\mvnw.cmd test` 时，应用上下文与 Repository 测试因 `Public Key Retrieval is not allowed` 无法建立 JDBC 连接；不连接数据库的 14 个 Service/Controller 测试仍通过。
- 当前判断：这是当前本机 MySQL 账号认证方式与 JDBC URL 传输选项之间的环境差异，不是本轮 Markdown 文档变更导致的代码回归。2026-08-08 同一仓库默认配置曾完整通过，因此新平台不能假定所有 MySQL 安装都具有相同认证行为。
- 临时验证：仅在当前 PowerShell 进程设置 `SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8` 后，2026-08-10 的 `.\mvnw.cmd clean test` 104 个测试和 `.\mvnw.cmd package` 均通过；开发库启动验收使用同名 URL 指向 `media_game_collection`。
- 安全边界：没有把该临时 URL 或数据库密码写入仓库；`allowPublicKeyRetrieval=true` 只用于本机回环地址的诊断与验证，不能自动复制到远程或生产数据库配置。
- 涉及范围：应用上下文测试、Repository 测试、本机开发启动和数据库连接文档；M8 起独立测试库 `media_game_collection_test` 与开发库共用相同认证要求。
- 下一步：M9 发布准备时评估 MySQL 账号认证插件、TLS/服务端公钥配置或 CI 数据库方案；确定安全的长期方案前，不把 `allowPublicKeyRetrieval=true` 写入公共或远程数据库配置。

## KI-006：体验记录内容列目前为 TINYTEXT

- 状态：`OPEN`
- 环境：MySQL 8.4，`experience_logs.content` 列。
- 现象：实体 `ExperienceLog.content` 使用 `@Lob` 且带显式 `@Column`，Hibernate 7/MySQL 将其映射为 `TINYTEXT`（最长 255 字节）；M8 迁移脚本 V3 按实体与现有开发库实际结构保持一致，未改成 `LONGTEXT`。
- 预期：体验记录内容应能容纳较长文本，数据库列类型与实体映射一致且不静默截断。
- 当前判断：这是既有实体映射与列类型一致性问题，不影响当前功能，但长文本体验记录存在写入失败或截断风险。
- 临时处理：M8 保持 `TINYTEXT` 与现有库/实体一致；M9 导入校验限制体验记录内容不超过 255 字节。2026-08-10 已为实体和 Service 增加 UTF-8 字节长度防御，详情页增加 `maxlength` 与字节说明，Controller 将超长错误转换为友好提示；直接录入不再落入通用 500 页面。列容量本身仍保持 255 字节，因此本问题继续 `OPEN`。
- 涉及范围：`ExperienceLog` 实体、`V3__create_tags_and_experience.sql`、M9 导入校验及后续迁移。
- 下一步：第二大部分如明确需要长文本，新增 V4 迁移将列改为 `LONGTEXT` 并同步调整实体映射，先备份再执行；不要在无需求时仅为消除记录而改表。

## KI-007：重复导入可能创建未关联标签

- 状态：`RESOLVED`
- 环境：M9 JSON/CSV 导入，备份条目与现有同媒体类型、同标题条目重复，且备份携带数据库中不存在的标签时。
- 现象：`BackupService.importItem` 先调用 `toForm`，其中 `resolveTags` 会创建不存在的标签；随后才执行重复条目检查。条目会被标记为跳过，但新标签仍可能提交并成为未关联标签。
- 预期：被跳过的重复行不应修改任何业务数据；每行失败或跳过都应具有清晰、独立的事务边界。
- 当前判断：现有重复导入测试使用的标签已经存在，因此未覆盖该副作用；这是第一版正式验收前应修复的导入一致性问题。
- 解决结果：2026-08-10 将无副作用的标题/媒体类型解析和重复判定移动到完整 Form 转换与标签解析之前；重复条目直接返回跳过，不再调用 `resolveTags`。新增集成回归测试验证“重复条目携带未知标签”时标签数量不变且标签不存在。
- 涉及范围：`BackupService.toForm`、`resolveTags`、重复判定顺序和 BackupService 集成测试。
- 后续处理：若未来增加覆盖/合并导入模式，仍须为每行明确事务和副作用边界；当前“只新增、重复跳过”模式已关闭该问题。

## KI-008：当前本机 Java 进程访问 Open Library 进入降级分支

- 状态：`WORKAROUND`
- 环境：2026-08-10，M10 Open Library 书籍资料检索，Java 21/Spring `RestClient`。
- 现象：同机 PowerShell 请求官方 Search API 返回 HTTP 200，但打包应用中的 Java 请求未在超时内取得结果，页面显示“Open Library 暂时无法访问”；初始默认等待约 42 秒。
- 预期：网络可用时显示书籍候选结果；网络不可用时快速提示且不影响本地收藏。
- 当前处理：JDK HTTP 客户端设置连接超时 5 秒、读取超时 8 秒；运行时复核在约 5.1 秒内返回 HTTP 200 降级页面。Mock HTTP 测试已验证官方响应字段映射和 503 降级，真实外部结果仍需在不同 Java 网络环境复核。
- M10 收尾复核：Java 直连与打包应用仍在约 5 秒进入连接超时；同一 Java 环境访问 TVmaze 并由应用显示真实 `Dark` 候选成功，说明问题局限于当前 Open Library 网络路径，不是全部外部 HTTP 功能失效。M10 已按“可降级的可选资料源”完成，本问题保留但不阻塞第一大部分关闭。
- 安全边界：无需 API Key；不在页面、日志或仓库保存代理凭据；外部结果只预填表单，不自动写库。
- 涉及范围：`OpenLibraryMetadataService`、`MetadataController` 和 `/metadata/books`。
- 下一步：仅在第二大部分仍把书籍自动资料列为优先事项时，在其他 Java/网络环境复核 DNS、TLS 和代理路径；不得关闭 TLS 校验、硬编码第三方 IP 或调用本机脚本代替应用 HTTP 客户端。
