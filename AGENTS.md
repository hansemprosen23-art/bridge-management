# Bridge Management System2 - AI 代理指南

本文档为编码代理提供项目背景、结构、构建步骤和约定。

## 项目概述

公路桥梁初始检查信息管理系统（Java 后端版），基于 Spring Boot 2.7 + Thymeleaf + SQL Server 2022，实现桥梁档案、基本状况卡片、初始检查、定期检查、附件管理、统计分析、用户管理和操作日志等功能。

## 技术栈

- **语言**: Java 17+
- **框架**: Spring Boot 2.7.18, Spring MVC, Spring JDBC Template
- **模板引擎**: Thymeleaf
- **前端**: Bootstrap 5 + Bootstrap Icons（已本地化到 `static/public/vendor/`，无 CDN 依赖）+ 自定义 CSS/JS
- **数据库**: SQL Server 2022 Developer（Windows 身份验证）
- **构建工具**: Maven Wrapper

## 项目结构

```
├── src/main/java/com/codex/bridge/
│   ├── BridgeManagementSystemApplication.java   # 启动类
│   ├── config/                                  # 启动时自动迁移配置
│   ├── controller/                              # MVC 控制器
│   ├── util/                                    # 工具类（密码、SQL 常量、安全）
│   └── web/                                     # 拦截器、异常处理
├── src/main/resources/
│   ├── application.properties                   # 数据库与服务器配置
│   ├── static/public/                           # CSS/JS 静态资源
│   └── templates/                               # Thymeleaf 模板
│       ├── auth/                                # 登录/注册
│       ├── bridges/                             # 桥梁档案
│       ├── basicCards/                          # 基本状况卡片
│       ├── initialInspections/                  # 初始检查
│       ├── periodicInspections/                 # 定期检查
│       ├── attachments/                         # 附件管理
│       ├── users/                               # 用户管理
│       ├── statistics/                          # 统计分析
│       ├── dashboard/                           # 工作台
│       ├── error/                               # 错误页（403/404/500）
│       └── partials/                            # 页头/页脚
├── database/
│   ├── schema.sql                               # 建库脚本
│   ├── seed.sql                                 # 初始数据脚本
│   └── migrations/                              # 人工迁移脚本
├── SQLBackups/                                  # 数据库备份（.bak）
├── uploads/                                     # 图片附件存储（运行时生成）
├── target/                                      # Maven 构建输出
├── pom.xml                                      # Maven 配置
├── run.cmd                                      # Windows 一键启动脚本（自动适配 JDK 版本、自动打开浏览器）
├── restore-db.cmd                               # 一键还原数据库备份（免 SSMS）
├── open-browser.cmd                             # 等待应用就绪后自动打开浏览器（由 run.cmd 调用）
└── setup-wrapper.cmd                            # Maven Wrapper 下载脚本
```

## 构建与运行

### 先决条件

- JDK 17 或更高版本
- SQL Server 2022+（本地默认实例或修改 `application.properties` 中的连接串）
- Windows 身份验证账户需对 `BridgeInspectionDB` 有访问权限

### 初始化数据库

新机器首次部署最快捷的方式是双击 `restore-db.cmd`，直接从 `SQLBackups` 中的发布备份还原（无需 SSMS）。

如需手工重建空库，使用 SQL Server Management Studio (SSMS) 或 `sqlcmd` 执行：

```cmd
sqlcmd -S localhost -E -C -i database/schema.sql
sqlcmd -S localhost -E -C -i database/seed.sql
```

### 启动应用

```cmd
run.cmd
```

或在 Git Bash / CMD 中：

```cmd
mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-Djava.library.path=target/native --enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow"
```

> `run.cmd` 会自动检测 Java 主版本，仅在 JDK 24+ 时附加 `--enable-native-access` 和 `--sun-misc-unsafe-memory-access` 参数；手工执行 mvnw 且使用 JDK 17 时请移除这两个参数。

访问 `http://localhost:3000`，默认账号 `admin` / `admin123`。

### 编译

```cmd
mvnw.cmd clean compile
```

### 测试

当前项目暂无自动化测试。如需添加，在 `src/test/java` 下创建测试类并使用 `mvnw.cmd test`。

## 数据库配置

配置文件：`src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:sqlserver://localhost;databaseName=BridgeInspectionDB;encrypt=false;trustServerCertificate=true;integratedSecurity=true
```

若使用命名实例（如 `SQL2022`），添加 `instanceName=SQL2022`；若使用 `SQLEXPRESS`，改为 `instanceName=SQLEXPRESS`。

## 代码风格与约定

- 使用 `JdbcTemplate` 直接编写 SQL，避免引入 ORM。
- 控制器方法通过 `HttpServletRequest` 获取表单参数，保持与原 Node.js 版本行为一致。
- 所有检查记录保存时写入表头快照（snapshot），防止后续修改桥梁档案影响历史记录。
- 定期检查根据桥梁类型自动选择 JTG 5120-2021 附录 C 的 C-1~C-6 模板。
- 图片附件限制为 JPG/PNG/WEBP，单张不超过 20MB，存储于 `uploads/` 目录。

## 安全注意事项

- 密码使用加盐 SHA-256 哈希（`PasswordUtil.hash(username, password)`）。
- 登录/注册/静态资源/上传文件无需认证；其他请求需登录。
- `viewer` 角色为只读用户，通过 `AuthInterceptor` 拦截非 GET 请求并重定向编辑页。
- 新增用户仅 `admin` 可操作，普通用户注册入口仅创建 `viewer`。

## 常用命令速查

| 命令 | 说明 |
|------|------|
| `run.cmd` | 一键下载依赖并启动应用 |
| `mvnw.cmd clean compile` | 清理并编译项目 |
| `mvnw.cmd dependency:copy -Dartifact=... -DoutputDirectory=target\native` | 下载 SQL Server 身份验证 DLL |
| `sqlcmd -S localhost -E -C -Q "SELECT * FROM users"` | 查询用户表 |

## 相关文档

- `README.md` - 项目简介与快速开始
- `桥梁检查系统_本地部署与运行说明.docx` - 详细部署手册
- `database/schema.sql` - 数据库结构
- `database/migrations/` - 结构迁移脚本
