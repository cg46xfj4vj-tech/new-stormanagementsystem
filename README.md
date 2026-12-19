# 商店管理系统

基于 **JavaFX + MySQL** 的桌面端进销存管理系统，覆盖商品、供应商、进货、销售与数据统计，支持库存自动联动和数据库事务回滚。

`Java 25` · `JavaFX 21` · `MySQL 8` · `JDBC` · `Maven` · `JPMS`

## 功能

- **商品管理**：新增、编辑、删除，按商品 ID 或名称模糊查询
- **供应商管理**：新增、编辑、删除，按供应商 ID 或名称模糊查询，支持生产商、批发商、零售商
- **进销存记录**：新增、编辑、删除，按记录 ID、商品 ID、供应商 ID 查询，区分进货与销售
- **库存联动**：已完成的进货/销售自动增减库存并刷新库存状态；销售库存不足时拦截
- **事务保障**：记录与库存的变更在同一事务中提交，异常整体回滚
- **数据统计**：饼图展示各商品品类或各供应商的进销金额占比

## 技术栈

| 类别 | 技术 |
|---|---|
| 语言 / JDK | Java 25 |
| 界面 | JavaFX 21.0.6、FXML |
| 数据库 | MySQL 8 |
| 数据访问 | JDBC、PreparedStatement |
| 构建 | Maven Wrapper |
| 模块化 | JPMS（`module-info.java`） |

## 系统结构

```mermaid
flowchart LR
    UI["Front：FXML + Controller"] --> SVC["StockRecordService 事务"]
    UI --> DAO["End.Dao：DAO"]
    SVC --> BEAN["End.Bean：实体"]
    SVC --> DAO
    DAO --> DB[("MySQL store_management")]
```

- **Front**：FXML 描述界面，Controller 负责取值、校验、调用后端并刷新表格
- **End.Bean**：商品、供应商、进销存实体，包含库存变更等业务方法
- **End.Service**：进销存的事务边界与库存联动
- **End.Dao**：JDBC 访问，使用 `PreparedStatement` 防注入
- **End.DB**：读取 `db.properties` 并统一管理连接

## 快速开始

### 环境要求

- JDK 25（`java -version` 可验证）
- MySQL 8，服务已启动
- 无需单独安装 Maven，仓库已包含 Maven Wrapper

### 1. 初始化数据库

依次执行 `sql/` 下的脚本（`stock_record.sql` 会创建数据库，必须最先执行）：

```bash
mysql -u root -p < sql/stock_record.sql
mysql -u root -p < sql/product.sql
mysql -u root -p < sql/supplier.sql
```

### 2. 配置数据库连接

在 `src/main/resources/` 下创建 `db.properties`（已被 `.gitignore` 忽略，不会提交）：

```properties
jdbc.url=jdbc:mysql://127.0.0.1:3306/store_management?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的密码
```

### 3. 编译并运行

Windows PowerShell：

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd javafx:run
```

macOS / Linux / Git Bash：

```bash
./mvnw clean compile
./mvnw javafx:run
```

也可以在 IDEA 中直接运行 `Launcher` 或 `HelloApplication`。若终端提示找不到 Java，请先设置 `JAVA_HOME` 指向 JDK 25。

程序启动后数据库为空表，可在各页面直接录入数据。

## 项目结构

```
src/main/java/com/storemanagement
├── Front                       界面层
│   ├── Launcher.java           启动入口
│   ├── HelloApplication.java   JavaFX Application
│   ├── StockRecordController   进销存记录
│   ├── ProductController       商品
│   ├── SupplierController      供应商
│   ├── StatisticsController    数据统计
│   └── DataRefresh.java        页面间刷新通知
└── End                         后端层
    ├── Bean                    Product / StockRecord / Supplier
    ├── Exception               自定义异常
    ├── DB                      DBUtil
    ├── Dao                     StockRecordDao / ProductDao / SupplierDao / StatisticsDao
    └── Service                 StockRecordService
```

## 核心业务规则

- 只有状态为“已完成”的进销存记录才会影响库存，“未完成”仅保存记录
- 销售时库存不足会抛出异常，事务回滚，记录不会写入
- 编辑或删除已完成记录时，先撤销旧记录的库存影响，再应用新值
- 进销存记录与商品库存的变更在同一个数据库事务中完成

## 已知限制

- 暂无登录与权限控制
- 未建立数据库外键，删除商品或供应商不会级联处理历史记录
- 自定义异常目前主要声明在方法签名中，实际校验集中在 Controller
- 尚未编写单元测试
- 统计页需要手动点击“刷新”

## 说明

本项目为课程实践项目，用于练习 JavaFX 界面开发、面向对象设计、JDBC 数据库访问与事务处理。
