# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M12 已完成、验证并同步
- 当前开发单元：M13 全站效率与精细交互 — `DONE`
- 任务状态：完整 M13 保存并同步后暂停，等待用户下一条指令

## 工作区与 Git

M11、M12A、M12B、M12C 已由 `529cd03`、`9f55453`、`ef963bc`、`11a5911` 保存，M12 无 JavaScript 回填收尾由 `90d714e` 保存。M13 的 Spotlight 中间检查点为 `28047e3`；最近条目、收藏直搜、测试和本文档由后续完整 M13 提交收束并普通推送。准确提交 ID 和同步关系必须以 `git rev-parse HEAD`、`git rev-parse origin/main` 与 `git status --short --branch` 复核。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。阶段交付后工作区应干净，`main` 与 `origin/main` 应指向同一提交。

## M13 完成范围

- 公共头部提供 Spotlight 快捷面板：点击“快速前往”或按 `Ctrl+K` / `Command+K` 即可从任意页面打开。
- 七个本地入口支持中文/英文关键词、连续字符与子序列模糊匹配；没有站内入口命中时，单一结果可直接携带关键词进入收藏库搜索。
- 会话内记录最近打开的最多四个真实条目，并在面板中展示最多三个非当前条目；只保存本地详情路径与截断标题，不写数据库，关闭浏览器会话后自动清除。
- 最近条目兼容 Servlet `;jsessionid` URL 重写，错误页不会被误记；动态内容使用 DOM 文本节点和编码后的查询参数，避免将标题或搜索词作为 HTML 注入。
- 支持上下方向键、Home/End、单一结果 Enter 前往、Escape/背景/关闭按钮退出，并把焦点归还到原触发位置。
- 采用暖色功能玻璃、实体结果卡、暗化模糊背景、短促入场和移动端适配；保留减少动态效果、强制色彩、44px 触控目标与无横向溢出降级。
- 触发器只在 JavaScript 与原生 `dialog` 可用时显示；无 JavaScript 或旧浏览器继续使用完整主导航。未修改 Java 业务规则、数据库、Flyway、Maven 依赖、环境变量或外部服务。

## 最近验证

- JavaScript 语法、`git diff --check` 和定向 `HomeControllerTests,HelpControllerTests` 通过：4 个测试，0 失败、0 错误。
- 按 KI-005 的本机回环测试库进程级 URL 执行 `.\mvnw.cmd test`：114 个测试，0 失败、0 错误；Flyway V1–V3 校验正常。
- 使用相同安全边界执行 `.\mvnw.cmd package`：114 个测试全部通过并生成可执行 JAR。
- Edge/Chromium 真实浏览器矩阵覆盖 1440×1000、390×844、320×640；静态/模糊命令、收藏直搜、最近条目、方向键、Enter、Escape、焦点归还、44px 与无横向溢出均通过。
- 单独复核减少动态效果与无 JavaScript；动画结束后的桌面/移动截图目视确认层级、对比度和密度正常。
- 临时条目 ID 916–919 已全部删除并返回 404；验收应用进程停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响本地收藏与 M13。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，产品限制为 UTF-8 255 字节；M13 未修改该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

不自动开始 M14。用户已明确里程碑粒度：完整 M13、M14 各自才是一个需要保存、上传和暂停的阶段，不再使用字母子阶段作为暂停点。收到下一条指令后先只读复核 Git 与文档，再把目标收敛为完整 M14；M14 完成前允许在里程碑内部连续开发与本地检查，但只在整个里程碑完成后等待指令。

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
