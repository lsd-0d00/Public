# 青藤社团云 —— 社团活动报名与签到管理系统

Java Web 课程设计项目（选题 4）。技术栈：**Servlet 3.1 + JSP/JSTL + JDBC（DBUtils）+ MySQL 8 + Tomcat 8.5+**，采用 MVC 三层架构（JSP/EL 表示层 → Servlet/Filter/Listener 控制层 → Service/DAO 业务与数据层），**不使用 Spring Boot、MyBatis、Vue/React** 等框架替代 Java Web 基础内容。

## 1. 角色与核心流程

| 角色 | 主要能力 |
| --- | --- |
| 普通学生 | 浏览/筛选活动、报名（满额自动关闭、同一活动不可重复报名）、报名截止前取消、签到码或表单签到、查看我的报名与签到状态 |
| 社团负责人 | 维护社团资料、提交发布权限申请、activity 草稿的新建与编辑、发布/取消/归档活动、开启/关闭签到、刷新 6 位签到码、查看名单、补签、导出 CSV 签到表 |
| 社团管理员 | 新建社团及负责人账号、启用/停用社团账号（停用强制下线）、重置负责人密码、审核/驳回发布权限申请（驳回须填意见）、撤销发布权限、查询审计日志 |

核心业务规则（与数据库约束、Service 校验、SQL 条件更新三层一致）：

- 活动主状态：`DRAFT → PUBLISHED → ENDED → ARCHIVED`，`PUBLISHED → CANCELLED → ARCHIVED`；"未开始/报名中/名额已满/已截止"为实时计算的报名子状态，不落库。
- 报名记录状态：`SIGNED / CHECKED_IN / ABSENT / CANCELLED`；`CANCELLED` 在报名窗口内重新报名时恢复为 `SIGNED`；`ABSENT` 归档前可由负责人补签为 `CHECKED_IN(MANUAL)`。
- 发布权限：`NONE → PENDING → APPROVED / REJECTED`，`APPROVED → REVOKED`；仅 `APPROVED` 且账号启用的社团可以发布活动。
- 并发控制：报名使用条件 `UPDATE activity SET registered_count = registered_count + 1 WHERE ... AND registered_count < capacity ...` 原子占座，配合 `UNIQUE (activity_id, student_id)` 与事务回滚；签到/补签使用 `UPDATE ... WHERE reg_id = ? AND status = 'SIGNED'` 防止重复签到。
- 签到窗口：活动开始前 30 分钟至活动结束；签到会话需负责人开启；CODE 模式签到码 6 位数字、有效期 120 秒，数据库仅存 `SHA-256(code + ":" + activityId)`，明文只保存在负责人当前 HttpSession 中用于展示。
- 定时任务：`AppContextListener` 启动每分钟执行一次幂等结算——到期活动置 `ENDED`、关闭相关签到会话、把仍未签到的 `SIGNED` 记录标记为 `ABSENT`，并写入系统审计日志。
- 安全：PBKDF2-HMAC-SHA256（120000 次迭代、16 字节随机盐）存密码；`AuthFilter → RoleFilter → CsrfFilter` 分别负责登录校验、角色鉴权（越权 403）与同步令牌校验；所有 SQL 使用可绑定参数（`?`）；JSP 一律 `<c:out>` 输出；CSV 导出加 UTF-8 BOM 并防护公式注入（`= + - @` 开头加 `'`）；服务端不信任前端传入的角色、用户 ID、名额与时间，统一由 Service 重新校验。

## 2. 目录结构

```
club-activity/
├─ README.md
├─ db.properties.example            位于 src/main/resources 下的配置模板
├─ dist/club-activity.war           已编译打包的可部署 WAR（可选，直接用 Tomcat 部署）
├─ sql/init.sql                     建库、7 张表、索引、外键、CHECK 约束、演示数据
└─ src/main/
   ├─ java/cn/edu/club/
   │  ├─ web/servlet/   AuthServlet、ActivityServlet、StudentRegistrationServlet、StudentCheckinServlet、
   │  │                 LeaderActivityServlet、LeaderCheckinServlet、LeaderRosterServlet、LeaderClubServlet、
   │  │                 AdminClubServlet、AdminPermissionServlet、AdminAuditServlet、BaseServlet
   │  ├─ web/filter/    EncodingFilter、AuthFilter、RoleFilter、CsrfFilter
   │  ├─ web/listener/  AppContextListener、OnlineUserListener、SessionRegistry
   │  ├─ service/       AuthService、ClubService、ActivityService、RegistrationService、CheckinService、AdminService
   │  ├─ dao/           UserDao、ClubDao、ApplyDao、ActivityDao、RegistrationDao、CheckinSessionDao、AuditLogDao
   │  ├─ domain/        User、Club、ClubPublishApply、Activity、Registration、CheckinSession、AuditLog
   │  ├─ enums/         Role、ActivityStatus、RegistrationStatus、PublishStatus、AccountStatus、ApplyStatus、RegState
   │  ├─ tx/            TransactionManager（ThreadLocal Connection，begin/commit/rollback/close）
   │  ├─ util/          PasswordUtil、CheckinCodeUtil、CsvUtil、DateTimes、SqlErrors、RowMappers、WebUtil
   │  └─ exception/     BizException、SystemException
   ├─ resources/db.properties.example
   └─ webapp/
      ├─ index.jsp
      ├─ WEB-INF/web.xml
      ├─ WEB-INF/lib/   mysql-connector-j-8.0.33、commons-dbutils-1.7、commons-dbcp2-2.9.0、
      │                 commons-pool2-2.11.1、commons-logging-1.2、jstl-1.2（servlet-api 由 Tomcat 提供）
      ├─ WEB-INF/views/ auth、student、leader、admin、common（含 error/403.jsp、404.jsp、500.jsp）
      └─ static/        css/app.css、js/app.js
```

## 3. 运行环境

- JDK 8（编译目标 1.8；JDK 11 也可运行）
- Apache Tomcat 8.5.x 或 9.x（Servlet 3.1）
- MySQL 8.0.16 及以上（脚本使用 `utf8mb4_0900_ai_ci` 与 `CHECK` 约束）
- 浏览器：Chrome / Edge 等现代浏览器

## 4. 部署步骤

1. **初始化数据库**（已有同名库会被重建，请勿在生产库执行）：

   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 < sql/init.sql
   ```

   或在 Navicat / MySQL Workbench 中打开 `sql/init.sql` 全选执行。执行后库名 `club_activity`，含 7 张表与 4 个演示账号。

2. **配置数据库连接**：复制 `src/main/resources/db.properties.example` 为 `src/main/resources/db.properties`，按本机环境修改 `jdbc.url / jdbc.username / jdbc.password`（`db.properties` 不要提交到 Git）。

3. **部署方式 A（直接部署 WAR）**：将 `dist/club-activity.war` 复制到 `%TOMCAT_HOME%\webapps\`，启动 Tomcat。注意：该 WAR 内未包含 `db.properties`，需先解压或在 `WEB-INF/classes/` 放入配置文件；推荐使用方式 B 或 C。

   **方式 B（IDEA，文档采用的工程结构）**：IntelliJ IDEA → `File → Open` 打开 `club-activity` 目录，`Project Structure` 中设置 JDK 8、Project output 为 `out`（或 `target/classes`）；`Modules → Web` 添加 Web facet，Web Resource Directory 指向 `src/main/webapp`，`Web.xml` 指向 `src/main/webapp/WEB-INF/web.xml`，`WEB-INF/lib` 与 `WEB-INF/classes` 已自动就绪；配置本地 Tomcat 8.5 Run Configuration，Application context 填 `/club-activity`，启动即可。

   **方式 C（手工编译 + Tomcat）**：

   ```bash
   javac -encoding UTF-8 -source 1.8 -target 1.8 \
         -cp "src/main/webapp/WEB-INF/lib/*" \
         -d src/main/webapp/WEB-INF/classes $(find src/main/java -name "*.java")
   ```

   将 `src/main/webapp` 整体复制为 `%TOMCAT_HOME%\webapps\club-activity\`，把 `db.properties` 放到 `WEB-INF\classes\`，启动 Tomcat。

4. **访问**：`http://localhost:8080/club-activity/`（首页自动跳转到活动大厅）。

### 演示账号（仅本地验收）

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 社团管理员 | admin | Admin@123 |
| 社团负责人 | leader01（程序设计协会） | Leader@123 |
| 普通学生 | student01（陈思远） | Student@123 |
| 普通学生 | student02（周雨桐） | Student@123 |

演示数据中已有 1 个已通过审核的社团（发布权限 `APPROVED`）、1 个已发布活动"第四届校园编程马拉松"（60 个名额、签到码模式、2 人已报名）。可直接用 admin 新建社团/审核权限，用 leader01 新建草稿并发布、或把演示活动的时间字段调到当前时间附近开展签到演示；可用 student01/student02 注册新学生账号进行报名与签到。

## 5. 路由速查

| URL | 方法 | 说明 |
| --- | --- | --- |
| `/login`、`/logout`、`/register` | GET/POST | 认证与注册（POST 均校验 CSRF） |
| `/activities` | GET | 活动大厅（`keyword/category/state`），`?action=detail&id=` 查看详情 |
| `/student/registrations` | GET/POST | 我的报名；POST `action=register/cancel` |
| `/student/checkin` | GET/POST | 签到页；按活动签到方式提交签到码或表单确认 |
| `/leader/activities` | GET/POST | 活动列表/编辑表单；POST `action=save/publish/cancel/archive` |
| `/leader/checkin` | GET/POST | 签到管理台；POST `action=open/refresh/close/manual` |
| `/leader/roster` | GET | 名单与统计；`?action=export` 导出 CSV 签到表 |
| `/leader/club` | GET/POST | 社团资料；POST `action=update/apply` |
| `/admin/clubs` | GET/POST | 社团账号列表；POST `action=create/toggle/reset` |
| `/admin/permissions` | GET/POST | 权限申请列表/详情；POST `action=review/revoke` |
| `/admin/audit` | GET | 审计日志查询（`action/operator/from/to/page`） |

## 6. 数据库表

| 表名 | 说明 |
| --- | --- |
| `sys_user` | 用户（学生/负责人/管理员），`role + status`，PBKDF2 密码哈希 |
| `club` | 社团，一个负责人账号对应一个社团；`account_status`、`publish_status` |
| `club_publish_apply` | 发布权限申请单；驳回必须填写审核意见（业务校验） |
| `activity` | 活动；CHECK 约束保证时间顺序、名额 1-500、`registered_count <= capacity` |
| `activity_registration` | 报名/考勤记录；`UNIQUE(activity_id, student_id)` |
| `checkin_session` | 每个活动一条签到会话；保存 `code_hash` 与过期时间 |
| `audit_log` | 审计日志，只增不改，系统任务 `operator_id` 为 NULL、`operator_role='SYSTEM'` |

## 7. 测试与验收要点

- 账号停用后无法登录；管理员停用社团时负责人会话立即失效（`SessionRegistry.kick`）。
- 发布权限未通过时无法发布活动（Service 校验 + 页面提示）；驳回申请不填意见会被拒绝。
- 名额已满或报名窗口外报名，分别得到"名额已满，报名自动关闭""报名尚未开始/已截止"等准确提示。
- 同一学生对同一活动重复报名被拦截（条件更新 + 唯一键双保险）；取消报名后名额归还，窗口内可重新报名。
- 签到码错误/过期/已签到/未开启/不在时段内均给出明确提示；补签仅在归档前允许；归档后任何名单与签到变更均被拒绝。
- CSV 导出为 UTF-8（带 BOM），列含学号、姓名、报名状态、报名时间、签到时间、签到方式；导出行为记录审计日志。
- 越权访问（学生访问 `/leader/*` 或 `/admin/*`、负责人访问 `/admin/*`）返回 403；未登录访问受保护地址跳转登录并在登录后回到原页面；POST 缺少或伪造 `_csrf` 返回 403。
- 实测记录：已在 JDK 8（Corretto 1.8.0_514）+ Tomcat 9.0.30 + MySQL 8.0.44 环境下完成主要流程联调（三角色登录、活动保存与发布、学生报名与重复报名拦截、开启签到会话、签到码签到、名单 CSV 导出、到期定时结算、活动归档、管理员新建社团、审核发布权限、停用社团强制下线）；性能压测与界面截图可在本机按第 4 节步骤补做，并填入期末文档第 6 章"运行验证/测试用例"。

## 8. 常见问题

1. **启动报 `未找到 db.properties`**：确认 `src/main/resources/db.properties` 存在并已被复制到 `WEB-INF/classes`。
2. **`Public Key Retrieval is not allowed`**：`jdbc.url` 需带 `allowPublicKeyRetrieval=true`（模板已含），或使用 `useSSL=false`。
3. **中文乱码**：数据库、表、连接串、`web.xml` 与 JSP 均须为 UTF-8；命令行执行 SQL 时加 `--default-character-set=utf8mb4`。
4. **`ClassNotFoundException: com.mysql.cj.jdbc.Driver`**：`WEB-INF/lib` 下缺少 `mysql-connector-j-8.0.33.jar`。
5. **POST 请求返回 403 "表单已过期或来源不明"**：页面停留过久导致 Session 失效，重新登录并刷新页面后再提交。
6. **扫码签到码过期**：签到码 120 秒有效，点击"刷新签到码"生成新码；前端倒计时仅作提示，服务端以 `code_expire_at` 为准。
