# ✈️ 机票预订信息管理系统 (Flight Booking System)

> 基于 JavaFX + Java + SQL Server 开发的桌面端（C/S架构）机票预订系统，实现旅客、航空公司、管理员三种角色的多端交互与业务闭环。

## 📝 项目简介
本项目为本科《数据库系统原理》课程设计。系统严格按照软件工程规范进行需求分析、总体设计与编码实现。不仅实现了基础的增删改查（CRUD），还在底层数据库重点应用了**触发器、存储过程、视图**等高级特性，完美解决了高并发下的**机票超卖问题**与**数据安全加密**需求。

## ✨ 核心特性 (Features)

*   **👥 多角色权限隔离**：
    *   **旅客**：注册登录、航班多条件模糊查询、预订机票、查看个人订单、退票。
    *   **航空公司**：管理本公司航班信息、查看销售报表。
    *   **管理员**：航班信息全局维护（新增/修改/删除）、系统日志监控、订单审核。
*   **🛡️ 数据库高级特性应用**：
    *   **防超卖触发器 (Trigger)**：基于集合更新，利用 `INSERTED` 虚拟表精准控制余票扣减，杜绝并发超卖。
    *   **退票座位回滚触发器**：订单状态变更时自动回收座位，并防止重复取消。
    *   **复杂查询视图 (View)**：封装多表联查（如 `v_flight_details`），简化后端代码，提升查询效率。
    *   **业务逻辑封装存储过程 (Stored Procedure)**：一键完成订票、退票的复杂事务处理。
*   **🔒 安全防护**：
    *   用户密码采用 **SHA-256 哈希算法** 进行不可逆加密存储，杜绝明文密码泄露风险。
    *   采用 JDBC `PreparedStatement` 防止 SQL 注入。

## 🛠️ 技术栈 (Tech Stack)
*   **前端界面**：JavaFX (FXML + CSS)
*   **后端语言**：Java (JDK 17)
*   **数据库**：Microsoft SQL Server 2022
*   **数据访问**：JDBC (Microsoft JDBC Driver)
*   **开发工具**：Visual Studio Code
*   **架构模式**：三层架构 (UI层 / 业务逻辑层 / 数据访问层) + MVC

## 🚀 快速启动指南 (How to Run)

### 1. 初始化数据库
1. 打开 SQL Server Management Studio (SSMS)。
2. 新建查询，执行根目录下的 `database.sql` (或者你整理好的建库建表脚本)。
3. 确保已经创建了 `FlightBookingSystem` 数据库，并生成了 8 张业务表及触发器、视图。

### 2. 配置项目
1. 克隆本仓库到本地：`git clone [你的仓库地址]`
2. 确保 `lib` 文件夹下包含所需的依赖包（JavaFX SDK jar包 和 `mssql-jdbc.jar`）。
3. 打开 `src/com/example/util/DBUtil.java`，修改你本地的 SQL Server 账号和密码：
   ```java
   private static final String USER = "sa";       
   private static final String PASSWORD = "你的数据库密码"; 
3. 运行程序
运行 src/com/example/Main.java 即可启动系统。

测试账号：

管理员：admin / 123456

航空公司：MU_Admin / 123456

旅客：19388888888 / 123456


📄 开源协议
本项目基于 MIT License 开源，仅供学习交流使用。
