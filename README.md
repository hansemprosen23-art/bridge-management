# Bridge Management System

<p align="center">
  <b>公路桥梁初始检查信息管理系统 — Web 版</b>
</p>

## 项目概述

本项目是一款基于 **Spring Boot** 开发的 Web 版公路桥梁信息管理系统，服务于桥梁管养单位的日常业务需求。系统采用 **Spring MVC + Thymeleaf** 服务端渲染架构，以 **SQL Server** 作为数据存储，实现了桥梁档案管理、初始检查、定期检查、基础信息卡片、附件上传、统计报表等核心功能模块。

相比桌面版，Web 版具备更好的**跨平台访问能力**和**协作支持**，无需安装客户端，浏览器即可使用。

---

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| **Spring Boot** | 2.7.18 | 核心框架，自动配置 |
| **Java** | 17 | 开发语言 |
| **Thymeleaf** | 3.x | 服务端模板引擎，渲染 HTML |
| **Spring JDBC** | — | 数据库访问（原生 SQL） |
| **SQL Server** | 2019+ | 关系型数据库 |
| **Bootstrap** | 5.x | 前端 UI 框架 |
| **Maven** | 3.x | 构建工具 |

---

## 功能模块

### 1. 桥梁档案管理
- 完整的桥梁 CRUD 操作
- 支持按名称、编号、路线名**模糊搜索**
- 24+ 字段信息卡片：编号、名称、路线等级、桥型、结构形式、跨径组合、荷载等级等
- 桥梁长度、最大跨径等数值字段自动格式化处理

### 2. 初始检查
- 桥梁初始检查记录录入
- 检查历史列表，按时间倒序排列
- 检查详情查看

### 3. 定期检查
- 周期性检查任务管理
- 检查频率跟踪
- 与初始检查数据联动

### 4. 基础信息卡片
- 桥梁基本状况卡片（Basic Card）
- 结构化卡片数据展示
- 卡片历史快照

### 5. 附件管理
- 照片、文档等文件上传
- 附件列表查看
- 支持批量上传（最大 20MB / 50MB 请求）

### 6. 用户与权限
- 用户注册 / 登录
- `AuthInterceptor` 拦截器实现登录态校验
- 403/404/500 错误页面

### 7. 数据库迁移
- 自定义 Migration 类实现数据库版本管理
- 支持增量迁移：
  - V2：结构化基础卡片
  - V3：定期检查模板
  - V4：检查表头快照
  - V5：每桥仅允许一个初始检查

### 8. 统计报表
- 桥梁数量统计
- 技术状况分布
- 数据可视化图表

---

## 项目结构

```
Bridge Management System2/
├── pom.xml                         # Maven 配置
├── mvnw / mvnw.cmd                 # Maven Wrapper
├── run.cmd                         # 一键启动脚本
├── open-browser.cmd                # 自动打开浏览器
├── setup-wrapper.cmd               # 环境初始化
├── config/
│   └── java-security-overrides.properties
├── database/
│   ├── schema.sql                  # 数据库建表脚本
│   ├── seed.sql                    # 初始数据
│   └── migrations/                 # 增量迁移脚本
│       ├── V2__structured_basic_card.sql
│       ├── V3__periodic_inspection_templates.sql
│       ├── V4__inspection_header_snapshots.sql
│       └── V5__one_initial_inspection_per_bridge.sql
├── src/main/java/com/codex/bridge/
│   ├── BridgeManagementSystemApplication.java   # 启动类
│   ├── config/
│   │   ├── WebConfig.java                       # Web 配置
│   │   ├── StructuredBasicCardMigration.java    # V2 迁移
│   │   ├── PeriodicInspectionMigration.java     # V3 迁移
│   │   ├── InspectionHeaderSnapshotMigration.java # V4 迁移
│   │   └── InitialInspectionUniqueMigration.java  # V5 迁移
│   ├── controller/
│   │   ├── AuthController.java      # 登录/注册
│   │   ├── BridgeController.java    # 桥梁档案 CRUD
│   │   ├── BasicCardController.java # 基础卡片
│   │   ├── InitialInspectionController.java  # 初始检查
│   │   ├── PeriodicInspectionController.java # 定期检查
│   │   ├── AttachmentController.java         # 附件上传
│   │   ├── StatisticsController.java         # 统计报表
│   │   ├── DashboardController.java          # 首页仪表盘
│   │   └── UserController.java               # 用户管理
│   ├── util/
│   │   ├── PasswordUtil.java        # 密码加密
│   │   ├── SecurityUtil.java        # 安全工具
│   │   └── SqlConstants.java        # SQL 语句常量
│   └── web/
│       ├── AuthInterceptor.java     # 登录拦截器
│       ├── GlobalExceptionHandler.java  # 全局异常处理
│       ├── GlobalModelAdvice.java   # 全局模型属性
│       └── OperationLogInterceptor.java # 操作日志拦截
├── src/main/resources/
│   ├── application.properties       # 应用配置
│   ├── static/                      # 静态资源
│   │   └── public/
│   │       ├── css/app.css          # 自定义样式
│   │       ├── js/app.js            # 自定义脚本
│   │       └── vendor/              # Bootstrap 等第三方库
│   └── templates/                   # Thymeleaf 模板
│       ├── auth/
│       │   ├── login.html
│       │   └── register.html
│       ├── bridges/
│       │   ├── list.html            # 桥梁列表
│       │   ├── form.html            # 新增/编辑表单
│       │   └── detail.html          # 详情页
│       ├── initialInspections/
│       │   ├── list.html
│       │   ├── form.html
│       │   └── detail.html
│       ├── periodicInspections/
│       │   └── ...
│       ├── basicCards/
│       │   └── ...
│       ├── attachments/
│       │   └── list.html
│       ├── statistics/
│       │   └── index.html
│       ├── users/
│       │   ├── list.html
│       │   └── form.html
│       ├── dashboard/
│       │   └── index.html           # 首页仪表盘
│       ├── partials/
│       │   ├── header.html          # 公共头部
│       │   └── footer.html          # 公共底部
│       └── error/
│           ├── 403.html
│           ├── 404.html
│           └── 500.html
├── uploads/                         # 上传文件目录
├── reports/                         # 报告文档
├── SQLBackups/                      # 数据库备份
└── .gitignore
```

---

## 数据库设计

### 核心表

| 表名 | 说明 |
|------|------|
| `bridges` | 桥梁主表（24+ 字段） |
| `bridge_basic_cards` | 基础信息卡片 |
| `initial_inspections` | 初始检查记录 |
| `periodic_inspections` | 定期检查记录 |
| `attachments` | 附件表 |
| `users` | 用户表 |

### 连接配置
```properties
spring.datasource.url=jdbc:sqlserver://localhost;databaseName=BridgeInspectionDB;encrypt=false;trustServerCertificate=true;integratedSecurity=true
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver
```

使用 **Windows 集成认证**（`integratedSecurity=true`），无需在配置文件中硬编码密码。

---

## 运行方式

### 环境要求
- JDK 17+
- Maven 3.6+
- SQL Server 2019+（启用 TCP/IP，数据库 `BridgeInspectionDB`）

### 快速启动
```bash
# 方式 1：使用一键脚本（Windows）
run.cmd

# 方式 2：手动启动
cd "Bridge Management System2"
mvnw spring-boot:run

# 方式 3：打包后运行
mvnw clean package
java -jar target/bridge-management-system2-1.0.0.jar
```

访问：http://localhost:3000

### 数据库初始化
1. 创建数据库 `BridgeInspectionDB`
2. 执行 `database/schema.sql` 建表
3. 执行 `database/seed.sql` 导入初始数据
4. 启动应用后自动执行 Migration（V2~V5）

---

## 核心代码亮点

### BridgeController — 简洁的 CRUD 实现
```java
@Controller
@RequestMapping("/bridges")
public class BridgeController {
    private final JdbcTemplate jdbc;

    @GetMapping
    public String list(String keyword, Model model) {
        String search = "%" + (keyword == null ? "" : keyword) + "%";
        model.addAttribute("bridges", jdbc.queryForList("""
            SELECT TOP 100 * FROM bridges
            WHERE bridge_name LIKE ? OR bridge_no LIKE ? OR route_name LIKE ?
            ORDER BY updated_at DESC, id DESC
        """, search, search, search));
        return "bridges/list";
    }
}
```

使用 **Java 15 Text Blocks** 书写 SQL，结合 `JdbcTemplate` 实现轻量级数据访问，无需引入 JPA/Hibernate。

### AuthInterceptor — 统一的登录校验
```java
@Override
public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
    if (req.getSession().getAttribute("user") == null) {
        res.sendRedirect("/login");
        return false;
    }
    return true;
}
```

所有需要登录的页面统一拦截，未登录自动跳转登录页。

---

## 截图预览

> （待补充：登录页、桥梁列表、详情页、统计报表）

---

## 待改进方向

- [ ] 引入 Spring Security 替代自定义拦截器
- [ ] 使用 MyBatis 或 JPA 替代原生 JDBC
- [ ] 添加 RESTful API 接口，支持前后端分离
- [ ] 引入 Redis 缓存热点数据
- [ ] 添加定时任务自动备份数据库
- [ ] 集成 Spring Boot Admin 监控

---

> 本项目为课程设计实践项目，代码仅供学习参考。
