# 校园实验室设备借用管理系统

> Java EE 及高级开发课程设计项目（`com.campus:lab-equipment-borrow:1.0.0`）
> 仓库：`JAVAEE-cd-2026-24110741049-zhangxinya`

## 1. 题目与抽题信息

| 项目 | 内容 |
|---|---|
| 抽题序号 | 10 |
| 学号 / 姓名 | 24110741049 / 张馨娅（24软工1班） |
| 题目类别 | 设备监控与物联网 |
| 题量 | 11 |
| 难度分布 | 基础 / 综合 / 挑战 = 2 / 5 / 4 |
| 典型题目 | 实验室设备状态监测、机房能耗采集与告警、设备借用登记 |

本仓库对应上述抽题信息下的「校园实验室设备借用管理系统」实现，围绕**设备台账与状态监测**、**设备借用登记**、**审批与归还结算**、**逾期告警与站内通知**构建完整业务闭环。其中「实验室设备状态监测」（`AVAILABLE / MAINTENANCE / SCRAPPED` 三态与库存实时联动）与「设备借用登记」（申请—审批—借出—归还—逾期告警）在本版本中已实现；同类别的「机房能耗采集与告警」未包含独立能耗采集模块，逾期扫描与站内提醒承担了设备运维告警职责。

## 2. 技术栈（以实际代码与 `pom.xml` 为准）

系统采用**原生 Java EE 8 三层架构**，未使用 Struts2、Spring、MyBatis 或 JakartaEE。

| 层次 / 组件 | 选型与版本 | 说明 |
|---|---|---|
| 编译与运行 | JDK 8 编译目标（`maven.compiler.source/target = 1.8`），JDK 8+ 可运行 | 源码仅使用 JDK 8 语法，无 `record`/`var` 等新特性 |
| 构建工具 | Maven 3.6+ | `war` 打包，`finalName = lab-equipment` |
| Web 容器 | Apache Tomcat 9.x（9.0.83 已验证） | 实现 Servlet 4.0 / JSP 2.3；**不可使用 Tomcat 10+**（`javax.servlet.*` 与 `jakarta.*` 不兼容） |
| 控制器 | 原生 Servlet + `@WebServlet` 注解 | `javax.servlet-api 4.0.1`（`provided`）；`BaseServlet` 统一分发 |
| 视图 | JSP + JSTL 1.2 + EL | `taglibs-standard-spec / impl 1.2.5`，URI `java.sun.com/jsp/jstl/core` |
| 业务层 | POJO Service | 基于 `DBUtil` 的 `ThreadLocal<Connection>` 手工事务 |
| 持久层 | JDBC + Alibaba Druid `1.2.20` | `mysql-connector-java 8.0.33`；DAO 全部使用 `PreparedStatement` |
| 数据库 | MySQL 5.7 / 8.0（8.0.36 已验证） | InnoDB，字符集 `utf8mb4`，6 张表，逻辑外键 |
| 后台任务 | `ServletContextListener` + 守护线程 | 启动 10 秒后每 1800 秒执行逾期扫描与到期预警 |
| 日志 | `java.util.logging` + `operation_log` 表 | 系统异常与业务操作审计 |

核心业务规则集中定义在 `src/main/java/com/campus/lab/util/Constants.java`：每页 10 条、单次最长 30 天、单次 1~3 台、每人未结清 < 3 单、逾期罚金 1.00 元/天/台、到期前 24 小时预警、扫描周期 1800 秒（首次延迟 10 秒）。

## 3. 环境要求

| 组件 | 最低版本 | 推荐 / 已验证版本 |
|---|---|---|
| JDK | 1.8 | 11.0.21（编译目标始终为 1.8） |
| Maven | 3.6 | 3.8.8 |
| Apache Tomcat | 9.x | 9.0.83（**必须 9.x，不能 10+**） |
| MySQL | 5.7 / 8.0 | 8.0.36（`utf8mb4`，需 `CREATE DATABASE` 权限） |
| 浏览器 | 支持 HTML5 的现代浏览器 | Chrome / Edge 最新版 |
| 端口 | Tomcat `8080`、MySQL `3306` | 冲突时按第 4.6 节调整 |

## 4. 完整运行步骤（可在另一台机器复现）

以下命令在仓库根目录执行。Windows 与 Linux/macOS 均适用，路径按实际安装位置替换。

### 4.1 获取源码

```bash
git clone https://github.com/zxya888/JAVAEE-cd-2026-24110741049-zhangxinya.git
cd JAVAEE-cd-2026-24110741049-zhangxinya
```

### 4.2 导入数据库脚本

`sql/schema.sql` 内含 `CREATE DATABASE IF NOT EXISTS lab_equipment`，会按依赖逆序 `DROP TABLE IF EXISTS` 并重建 6 张表，可重复执行；`sql/init.sql` 写入演示数据。

```bash
mysql -uroot -p < sql/schema.sql
mysql -uroot -p < sql/init.sql
```

或在 MySQL 客户端中：

```sql
SOURCE sql/schema.sql;
SOURCE sql/init.sql;
```

验证：

```bash
mysql -uroot -p -e "USE lab_equipment; SHOW TABLES; SELECT id, username, role FROM lab_user;"
```

### 4.3 配置数据库连接

按本机 MySQL 实际情况修改 `src/main/resources/db.properties`（打包后对应 `WEB-INF/classes/db.properties`）：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/lab_equipment?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=123456
pool.initialSize=3
pool.minIdle=3
pool.maxActive=20
```

> 若 MySQL 不在本机、端口非 3306 或账号密码不同，只需同步修改 `jdbc.url`、`jdbc.username`、`jdbc.password`；`DBUtil` 固定 `maxWait=10000`、`validationQuery=SELECT 1`、`testWhileIdle=true`。

### 4.4 Maven 打包

```bash
mvn clean package -DskipTests
```

产物为 `target/lab-equipment.war`（项目无 `src/test` 目录，故无单元测试；`-DskipTests` 可省略）。所有 Servlet 均通过 `@WebServlet` 注解注册，`web.xml` 中不含 `<servlet-mapping>`，请勿删除类上的注解。

### 4.5 部署到 Tomcat 9 并启动

```bash
# Windows（将 TOMCAT_HOME 替换为实际目录）
copy target\lab-equipment.war D:\apache-tomcat-9.0.83\webapps\
D:\apache-tomcat-9.0.83\bin\startup.bat

# Linux / macOS
cp target/lab-equipment.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh

# 观察启动日志，确认无异常且 OverdueReminderListener 已启动
tail -f $CATALINA_HOME/logs/catalina.out
```

### 4.6 启动与访问地址

浏览器打开 **`http://localhost:8080/lab-equipment/`**，`index.jsp` 自动重定向至 `/dashboard`；未登录时由 `AuthFilter` 引导到 `/login`。

演示账号（与 `sql/init.sql` 一致，正式上线前请修改）：

| 账号 | 密码 | 角色 | 验收功能 |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | 全部功能：用户/分类管理、设备删除、审批与归还、操作日志 |
| `teacher` | `teacher123` | TEACHER | 设备增改/状态、审批与归还、staff 看板区 |
| `student` | `student123` | STUDENT | 设备浏览、借用申请、我的借用、站内通知 |
| `wangwu` | `student123` | STUDENT | 含一条 `PENDING` 借用单，便于审批演示 |

建议验收路径：登录 → 设备台账（含状态监测与库存）→ 借用申请 → 管理员审批 → 归还登记 → 站内通知与逾期提醒。启动约 10 秒后 `OverdueReminderListener` 执行首次扫描，演示逾期单 `JY202611010001` 会被标记为 `OVERDUE` 并刷新罚金。

若 8080 / 3306 端口被占用：修改 Tomcat `conf/server.xml` 的 `Connector port`，或调整 MySQL 端口并同步 `jdbc.url` 后重新打包。

## 5. 数据库初始化说明

数据库名 `lab_equipment`，6 张 InnoDB 表，字符集 `utf8mb4`、排序规则 `utf8mb4_unicode_ci`：

| 表名 | 含义 | 主要索引 |
|---|---|---|
| `lab_user` | 系统用户（学生/教师/管理员，MD5 口令） | `UNIQUE(username)`、`idx_role` |
| `device_category` | 设备分类 | `UNIQUE(name)` |
| `device` | 实验室设备台账（总量/可借量/状态） | `UNIQUE(asset_no)`、`idx_category`、`idx_status` |
| `borrow_record` | 借用单（6 种状态、逾期天数与罚金） | `UNIQUE(borrow_no)`、`idx_user`、`idx_device`、`idx_status_due`、`idx_create` |
| `notice` | 站内通知（含去重维度） | `idx_user_read`、`idx_dedup` |
| `operation_log` | 操作日志审计 | `idx_create` |

- 采用**逻辑外键**（显式 `*_id` 列 + 索引 + Service 层删除保护），保证初始化与测试数据导入顺序灵活；参照完整性由应用层校验（如分类下有设备禁止删除、设备存在在途借用单禁止删除、至少保留一名启用管理员）。
- `sql/schema.sql` 可重复执行，但**会先删除已有表**，升级或重跑前请先备份：`mysqldump -uroot -p lab_equipment > backup.sql`。
- `sql/init.sql` 预置 4 个账号、5 个分类、10 台设备（含 1 台 `MAINTENANCE`）、4 条借用单（逾期/待审批/即将到期/已归还四类场景）与 2 条通知。
- 事务一致性：审批、归还、逾期扫描在 Service 层开启 `DBUtil.begin()/commit()/rollback()`；审批通过采用条件更新 `UPDATE device SET available_qty = available_qty - ? WHERE id = ? AND available_qty >= ?` 防止并发超借；罚金按自然日口径 `GREATEST(DATEDIFF(NOW(), due_date), 1) × quantity × 1.00` 计算，与 `DateUtil.overdueDays()` 一致。

## 6. 目录结构说明

```text
JAVAEE-cd-2026-24110741049-zhangxinya/
├── README.md                          # 本文件：项目说明与复现步骤
├── AI_LOG.md                          # AI 协作逐条记录
├── pom.xml                            # Maven 坐标、依赖与 war 打包配置
├── sql/
│   ├── schema.sql                     # 建库建表脚本（6 张 InnoDB 表）
│   └── init.sql                       # 演示数据脚本
├── src/main/
│   ├── java/com/campus/lab/
│   │   ├── entity/                    # 6 个 POJO：User/Device/Borrow/Category/Notice/OperationLog
│   │   ├── dao/                       # 7 个 DAO：Borrow/Device/User/Category/Notice/Log/Stat
│   │   ├── service/                   # 6 个 Service：Borrow/Device/User/Category/Notice/Stat
│   │   ├── web/                       # 8 个业务 Servlet + BaseServlet + filter/(AuthFilter, EncodingFilter)
│   │   ├── listener/                  # OverdueReminderListener（定时逾期扫描与到期预警）
│   │   └── util/                      # 8 个工具类：DBUtil/DaoSupport/RowMapper/Constants/DateUtil/Md5Util/PageBean/BizException
│   ├── resources/
│   │   └── db.properties              # 数据库连接与 Druid 连接池配置
│   └── webapp/
│       ├── index.jsp                  # 入口页，重定向到 /dashboard
│       ├── static/css/style.css       # 全站唯一样式表
│       └── WEB-INF/
│           ├── web.xml                # Servlet 4.0 配置、过滤器链、Listener、会话与错误页
│           └── views/                 # 19 个 JSP（含 _header/_footer/_pager 公共片段）
└── docs/
    ├── 需求/01-需求规格说明书.docx
    ├── 设计/02-架构设计说明书.docx、03-数据库设计说明书.docx、04-接口清单.docx
    └── 测试/05-测试用例与报告.docx
```

统计：39 个 Java 源文件、19 个 JSP + 1 个 CSS、2 个 SQL 脚本、5 份工程文档；8 个业务 Servlet（约 30 个 action 入口）；49 条手工测试用例（通过率 100%，无 JUnit 自动化测试）。

## 7. AI 工具使用声明

本项目在开发过程中使用了 AI 编程助手辅助，遵循「基线优先、人工负责、逐行审查、留痕可追溯」原则：

- **主要工具**：IntelliJ IDEA 插件「通义灵码 v2.1.0」，辅以对话式 AI 助手（含 CodeBuddy）完成报错解释、SQL/JSP 片段生成、代码审查、文档整理与事实核对。
- **使用范围**：实验一~三全程手工编码以建立基线；实验四起引入 AI 辅助，核心业务规则、状态机、事务边界与数据库结构由本人自主设计与实现，AI 主要承担样板代码与「第二双眼睛」式审查。
- **基线校正**：AI 默认输出常倾向于 `jakarta.servlet.*`、Tomcat 10+、Spring Boot 3、`Statement` 字符串拼接、无事务两步更新与 JDK 16+ 语法；所有输出均经人工逐行审查并改回课程基线（`javax.servlet.*`、Tomcat 9、原生 Servlet + JSP + JDBC、`PreparedStatement` 参数化、`DBUtil` 事务、JDK 8 POJO）后方可用。
- **合规声明**：未隐瞒 AI 参与，未直接提交未经审查的 AI 生成代码。逐条时间、工具、目的、提示要点、产出摘要与采纳/修改情况见 [`AI_LOG.md`](AI_LOG.md)。

## 8. 已知事项与参考

- 本期不含独立「设备预约」模块，以「借用申请（`PENDING`）」覆盖预约诉求；无 JSON REST API，采用页面路由 + 表单提交。
- 安全基线：无盐 MD5、未启用 CSRF Token 与验证码，生产环境建议升级为 BCrypt 加盐哈希并补充 CSRF/限流防护；数据库采用逻辑外键，后续可补充物理外键与 Flyway 迁移。
- 测试与交付：无 JUnit 自动化测试，v1.0 验收依据 49 条手工用例；完整部署排错、配置项与改进计划见 `docs/` 下各说明书及课程配套《部署说明》《工程总结报告》。
