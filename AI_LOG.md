# AI 协作日志（AI_LOG.md）

## 说明

- 项目：校园实验室设备借用管理系统（`JAVAEE-cd-2026-24110741049-zhangxinya`，学号 24110741049，姓名张馨娅）。
- 原则：**基线优先、人工负责、逐行审查、留痕可追溯**。所有 AI 输出先解释「每段代码在做什么、为什么这样写」，确认符合 Java EE 8 基线（`javax.servlet.*`、Tomcat 9、JSTL 1.2、JDK 8）、安全规范与事务一致性后方可采纳；核心业务规则、状态机、事务边界与数据库结构由本人设计与实现。
- 基线阶段：实验一~三（2026-09-18 ~ 2026-10-14）全程手工编码与调试，**未使用 AI**，用于建立基线。
- 来源与条目数：下表共 **11 条**，与课程配套文档 `docs/07-AI使用日志.docx` 中的时间线（实验四~八、v1.0 交付共 6 个 AI 辅助阶段）、关键提示词与修正记录 `LOG-01 ~ LOG-08`（8 条，按阶段归入下表）以及本次 README/AI_LOG 生成记录一一对应，无虚构条目。

## AI 协作逐条记录

| 时间 | 工具名称 | 使用目的 | 提示要点 | 产出摘要 | 采纳与修改情况 |
|---|---|---|---|---|---|
| 2026-10-21 | 通义灵码 v2.1.0 | 实验四：生成查询设备列表 Servlet（LOG-01） | 生成 JavaEE8 Servlet 查询设备列表并转发 JSP | 默认 `import jakarta.servlet.http.*`，建议 Tomcat 10+ / Spring Boot 3 | 拒绝并改回 `javax.servlet.*` 与 `@WebServlet` 注解；Tomcat 9 无法加载 `jakarta.*`，课程基线禁止 JakartaEE |
| 2026-10-21 | 通义灵码 v2.1.0 | 实验四：生成设备表 JDBC DAO（LOG-02） | 为设备表生成 JDBC DAO（按名称模糊查询） | 使用 `Statement` 字符串拼接 `LIKE` 条件（`" + keyword + "`） | 改为 `PreparedStatement` + `WHERE name LIKE ?` 参数绑定，防止 SQL 注入 |
| 2026-10-21 | 通义灵码 v2.1.0 | 实验四：生成设备列表 JSP（LOG-03） | 生成设备列表 JSP 并用 JSTL 渲染状态列 | taglib URI 写成 `jakarta.tags.core`，建议 jstl 3.0 | 改回 `java.sun.com/jsp/jstl/core` 与 `taglibs-standard 1.2.5` |
| 2026-10-21 | 通义灵码 v2.1.0 | 实验四：生成实体类简化写法（LOG-06） | 生成实体类简化写法 | 使用 JDK 16+ `record` 关键字 | 改回 JDK 8 兼容 POJO，并补充 `getStatusText()` / `getStatusCss()` 展示方法 |
| 2026-10-28 | 通义灵码 | 实验五：审批通过逻辑审查（LOG-04） | 生成审批通过逻辑（扣库存 + 改单据） | 先 `update borrow_record` 再 `update device`，无事务包裹 | 按人工设计重写为 `DBUtil.begin()/commit()/rollback()`，且先条件扣库存 `available_qty >= ?`，防止中间态与超借 |
| 2026-10-28 | 通义灵码 | 实验五：归还结算与罚金计算（LOG-05） | 生成归还结算与罚金计算 | 按小时计算罚金，未处理损坏扣减台账 | 改为自然日口径 `DateUtil.overdueDays()` 与 MySQL `DATEDIFF` 一致；公式 `1.00 × 天数 × 数量`；`damageQty` 扣减 `total_qty` |
| 2026-11-04 | 通义灵码 | 实验六：配对部署报错排查（LOG-07） | 解释 Tomcat 启动 `ClassNotFoundException` | 定位到 mysql-connector 驱动类名 / 依赖缺失 | 核对 `pom.xml` 并保留 `mysql-connector-java 8.0.33`，确认 JDBC driver 为 `com.mysql.cj.jdbc.Driver`；采纳排查思路 |
| 2026-11-18 | 通义灵码 | 实验七：部署加固与文档整理（LOG-08） | 整理部署文档与常见问题 | 给出泛化步骤，未体现 `finalName=lab-equipment` 与 3306 端口冲突 | 人工补充上下文路径 `/lab-equipment`、演示账号、端口排查与 DOCTYPE 约束说明，部分采纳 |
| 2026-11-20 | 通义灵码 | 实验八：AI 使用总结与配对部署反思 | 整理 AI 使用总结、配对部署反思文字 | 生成总结与反思草稿 | 仅作文字润色，人工核对后采纳，技术结论以实际提交为准 |
| 2026-12-23 | CodeBuddy | v1.0 交付：八份实验报告、插图、发布包整理与事实核对 | 依据源码、SQL、文档与提交记录整理交付物并核对事实 | 输出 8 份 DOCX 实验报告、16 张插图与 v1.0 发布包清单 | 人工核对后采纳；对应 2026-12-23 归档工程文档到 `docs/需求`、`docs/设计`、`docs/测试` 的提交 |
| 2026-12-24 | CodeBuddy | 生成本仓库 `README.md` 与 `AI_LOG.md` | 读取 `src/main`、`sql`、`pom.xml`、`docs` 及现有 docx 文档，生成可复现说明与协作日志 | 输出 `README.md`（题目与抽题编号、技术栈、环境要求、完整运行步骤、数据库初始化、目录结构、AI 使用声明）与 `AI_LOG.md` | 仅新增这两个文件，未改动其他已有文件；提交信息 `docs: 添加 README 与 AI 协作日志` |

## 冲突与拒绝记录（摘要）

| 冲突类别 | AI 默认输出 | 项目基线 | 处理 |
|---|---|---|---|
| Servlet API | `jakarta.servlet-api 6.x` | `javax.servlet-api 4.0.1` + Tomcat 9 | 拒绝并改回 `javax.*` |
| 框架倾向 | Spring Boot 3 / MyBatis | 原生 Servlet + JSP + JDBC | 拒绝，保持分层 POJO |
| JSTL | `jakarta.tags.core` / jstl 3.0 | `taglibs-standard 1.2.5` | 拒绝并改回 1.2 URI |
| JDK 语法 | `record`、`var`、switch 表达式 | JDK 8 编译目标 | 拒绝，改回 POJO 与传统语法 |
| 数据访问 | `Statement` 字符串拼接 | `PreparedStatement` 参数化 | 拒绝并重写 |
| 事务边界 | 两步更新无事务 | `DBUtil` ThreadLocal 事务 + 条件更新 | 拒绝并重写 |

## 规范与反思

- 代码归属：提交代码全部由本人逐行审查与调试，AI 生成的样板片段均经过基线校正与人工修正；核心业务规则、状态机、事务边界与数据库结构为自主设计与实现。
- 风险边界：AI 容易默认最新技术栈（JakartaEE、Spring Boot 3、JDK 17+），与课程基线冲突；AI 生成的事务与并发处理常忽略中间态，必须结合业务逐条核查。
- 合规声明：本日志如实记录 AI 辅助过程，未隐瞒 AI 参与，未直接提交未经审查的 AI 生成代码。
