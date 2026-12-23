# 毕业论文选题系统

学生可以浏览课题、申请选题和提交阶段材料。教师可以申报课题、查看学生申请并处理双选。管理员可以审核课题。

| 目录 | 用途 |
| --- | --- |
| [graduation-thesis-frontend](graduation-thesis-frontend/) | Vue 3、TypeScript、Element Plus 与 Vite |
| [graduation-thesis-backend](graduation-thesis-backend/) | Java 17、Spring Boot、Spring Data JPA |
| [database](database/) | 本地 SQL Server 初始化脚本 |

## 先验证构建

使用 JDK 17、Maven 3.9 和 Node.js 24。在两个独立终端中，从仓库根目录分别运行以下命令。

```sh
cd graduation-thesis-backend
mvn test
```

测试使用内存 H2 的 SQL Server 兼容模式，无需连接真实业务库。也可用 Windows 的 `mvnw.cmd test` 或 macOS 和 Linux 的 `./mvnw test`。

```sh
cd graduation-thesis-frontend
npm ci
npm run build
```

## 本机运行

1. 在 SQL Server 中启用 TCP/IP 和 SQL 身份验证。使用 SSMS 创建专用登录 `thesis_app` 并为其设置独立密码。以管理员身份在本机开发实例运行 [database/init.sql](database/init.sql)。初次启动时 Hibernate 在 `ThesisSystem` 中创建表。
2. 在后端终端设置环境变量。以下是 PowerShell 示例，默认使用本机 1433 端口。若使用命名实例，请按实际情况修改 `SPRING_DATASOURCE_URL`。

```powershell
$env:SPRING_DATASOURCE_USERNAME = 'thesis_app'
$env:SPRING_DATASOURCE_PASSWORD = (Get-Credential -UserName 'thesis_app' -Message '输入本机数据库密码').GetNetworkCredential().Password
$env:SPRING_DATASOURCE_URL = 'jdbc:sqlserver://localhost:1433;databaseName=ThesisSystem;encrypt=true;trustServerCertificate=true'
mvn spring-boot:run
```

3. 在前端终端运行 `npm run dev`，打开 <http://127.0.0.1:5173>。开发服务器将 `/api` 代理到本机 8080 端口。可通过 `VITE_API_BASE_URL` 更换后端地址。
4. 使用注册页面创建测试账号。学生提交材料前需要先完成选题确认。单个附件最多 10 MiB，附件保存在开发数据库中。

## 使用范围

本项目用于本地教学演示。用户权限管理、数据备份、管理员进度页和独立的项目展示页仍有模拟数据。原有接口的权限校验尚不完整，请只使用测试数据并保持本机访问。不要将服务直接暴露在公网。旧的本机数据库配置、日志、源码压缩备份和排障笔记不进入版本库。
