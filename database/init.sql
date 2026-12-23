-- 在本机 SQL Server 中先创建专用登录 thesis_app。凭据由管理员在 SSMS 中配置。
USE [master];
GO
IF DB_ID(N'ThesisSystem') IS NULL
    CREATE DATABASE [ThesisSystem];
GO
USE [ThesisSystem];
GO
IF SUSER_ID(N'thesis_app') IS NULL
    THROW 50001, N'请先在 SSMS 中创建登录 thesis_app', 1;
IF USER_ID(N'thesis_app') IS NULL
    CREATE USER [thesis_app] FOR LOGIN [thesis_app] WITH DEFAULT_SCHEMA = [dbo];
IF IS_ROLEMEMBER(N'db_datareader', N'thesis_app') <> 1
    ALTER ROLE [db_datareader] ADD MEMBER [thesis_app];
IF IS_ROLEMEMBER(N'db_datawriter', N'thesis_app') <> 1
    ALTER ROLE [db_datawriter] ADD MEMBER [thesis_app];
-- 开发库由 Hibernate 按实体建表。
GRANT CREATE TABLE TO [thesis_app];
GRANT ALTER, REFERENCES ON SCHEMA::[dbo] TO [thesis_app];
GO
