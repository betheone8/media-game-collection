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
- 下一步：M8 整理测试配置时，根据 Spring Boot 管理版本评估官方推荐的 Mockito agent 配置。

## KI-002：自动测试依赖本机 MySQL

- 状态：`WORKAROUND`
- 环境：当前默认测试配置。
- 现象：测试需要本机 MySQL、目标数据库以及 `MYSQL_PASSWORD` 环境变量；缺失时 Spring 上下文无法完成数据源初始化。
- 预期：主要自动测试可在隔离环境中运行，不依赖用户手工维护的数据库。
- 当前判断：M1 持久化测试直接复用开发数据源；事务回滚能避免残留行，但环境依赖仍然存在。
- 临时处理：运行测试前启动 MySQL 并只设置环境变量名称对应的本地值；不得将值写入仓库。
- 涉及范围：`application.properties`、Spring Boot 上下文测试和 Repository 测试。
- 下一步：M8 决定 H2、Testcontainers 或其他独立测试方案，并保持 MySQL 生产语义。

## KI-003：数据库结构仍由 ddl-auto=update 管理

- 状态：`WORKAROUND`
- 环境：当前开发配置与已有 `media_game_collection` 数据库。
- 现象：Hibernate 自动更新 `collection_items`，并在 M5 创建 `book_details`、`screen_details`、`game_details`，在 M6 创建 `tags`、`collection_item_tags`、`experience_logs` 并补充详情进度列；尚无可从空库重建结构的版本化迁移。
- 预期：所有正式结构变化由 Flyway 管理，稳定配置只校验结构，并可安全兼容已有数据库。
- 当前判断：`ddl-auto=update` 适合早期开发，但不是最终方案；不得改成 `drop` 或 `create-drop`。
- 临时处理：每次结构变化记录实际影响，不删除或重建现有数据库；M5/M6 已分别在 `V5__add_type_detail_tables.sql` 和 `V6__add_tags_progress_experience.sql` 记录目标结构，但未启用 Flyway。
- 涉及范围：JPA 映射、数据库配置及后续所有新增表。
- 下一步：M8 启用 Flyway 时，对已有开发库先采用安全基线或兼容策略，避免 V5 与 Hibernate 已建表冲突；随后验证空库迁移和已有库兼容。

## KI-004：GitHub HTTPS 连接暂时不可用

- 状态：`RESOLVED`
- 环境：2026-08-08，本地 `main` 向 `https://github.com/betheone8/media-game-collection` 推送。
- 现象：`git push origin main` 多次返回 443 连接超时或连接重置，只读 `git ls-remote` 同样失败。
- 预期：通过正常快进推送将本地已验证提交同步到 `origin/main`。
- 当前判断：M1 推送此前成功，当前错误发生在建立 HTTPS 连接阶段，未出现身份验证失败、拒绝更新或远程历史冲突提示，属于外部网络连通性问题。
- 已采取措施：核对远程地址、分支关系和本地提交，进行间隔重试；未强推、未改写历史、未切换分支。
- 解决结果：网络恢复窗口内的第 4 次有限重试成功，将 `74d8579..b28eee9` 正常快进推送至 `origin/main`；随后确认本地与远程引用一致。
- 复发记录：M2 提交 `52045d5` 创建后，正常推送连续出现 DNS 解析失败、443 超时和连接重置；10 次短间隔 TCP 探测均不可达。
- 最终解决：2026-08-09 网络恢复后，`fbf2ec7..925e84d` 已通过普通快进推送同步到 `origin/main`，随后确认本地和远程引用一致。
- 当前影响：无；M2 已在远程可用，M3 仍未开始。
- 后续处理：若再次出现同类问题，先保存干净检查点并记录本地/远程差异，有限重试普通推送；不得使用强推、变基或历史改写绕过。

## KI-005：本机 MySQL 公钥检索认证要求

- 状态：`WORKAROUND`
- 环境：2026-08-09，Java 21、MySQL 8.4，默认开发数据源指向本机 `127.0.0.1:3306`。
- 现象：`MYSQL_PASSWORD` 已存在且 MySQL 端口可连接，但直接执行 `.\mvnw.cmd test` 时，应用上下文与 Repository 测试因 `Public Key Retrieval is not allowed` 无法建立 JDBC 连接；不连接数据库的 14 个 Service/Controller 测试仍通过。
- 当前判断：这是当前本机 MySQL 账号认证方式与 JDBC URL 传输选项之间的环境差异，不是本轮 Markdown 文档变更导致的代码回归。2026-08-08 同一仓库默认配置曾完整通过，因此新平台不能假定所有 MySQL 安装都具有相同认证行为。
- 临时验证：仅在当前 PowerShell 进程设置 `SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/media_game_collection?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8` 后，`.\mvnw.cmd test` 的 17 个测试和 `.\mvnw.cmd package` 均通过。
- 安全边界：没有把该临时 URL 或数据库密码写入仓库；`allowPublicKeyRetrieval=true` 只用于本机回环地址的诊断与验证，不能自动复制到远程或生产数据库配置。
- 涉及范围：应用上下文测试、Repository 测试、本机开发启动和数据库连接文档。
- 下一步：在用户明确授权配置或测试工程任务时，评估 MySQL 账号认证插件、TLS/服务端公钥配置或独立测试数据库方案；确定安全的长期方案前，不修改公共 `application.properties`。
