# 公司员工管理系统（Java 版）

课程设计项目，使用 **Spring Boot + MyBatis-Plus + MySQL + Thymeleaf** 实现，功能与原 Python/Flask 版本一致。

## 技术栈

- Java 17
- Spring Boot 3.5.16
- MyBatis-Plus 3.5.19
- MySQL 8.x
- Thymeleaf
- Maven

## 功能

- 登录、注册、退出；基于 Session 的权限控制
- 工作台：部门数、在职/试用/离职人数、任职变动数、部门在岗人数、最近入职员工
- 部门管理：树形列表、新增、编辑、删除（包含外键约束处理）
- 员工管理：按工号/姓名/手机号、部门、状态筛选，新增、编辑
- 任职变动：按工号/姓名、变动类型筛选，新增入职/转正/调岗/晋升/离职记录
- 账号管理：仅管理员可查看
- 角色：管理员（admin）、人事专员（hr）、普通员工（staff）

## 数据库

数据库脚本位于：

```text
src/main/resources/db/company_manage.sql
```

脚本会创建数据库 `company_manage`，包含 5 张基本表和 3 个视图：

- `department` 部门
- `position` 岗位
- `employee` 员工
- `employment_history` 任职变动
- `sys_user` 系统账号
- `v_emp_detail` 员工明细视图
- `v_dept_headcount` 部门在岗人数视图
- `v_emp_history` 任职变动视图

导入方式（任选一种）：

```bash
mysql -u root -p < src/main/resources/db/company_manage.sql
```

或使用 Navicat 导入该 SQL 文件。

默认账号：

| 用户名 | 密码 | 角色 |
|---|---|---|
| admin | admin123 | 管理员 |
| hr_li | hr123456 | 人事专员 |
| staff_wj | emp123456 | 普通员工 |

## 运行

### 一键启动（Windows）

如果本机已有 MySQL 8.x 并且数据库 `company_manage` 已导入，直接双击项目根目录下的：

```text
启动公司员工管理系统.bat
```

脚本会检查 JDK 和 MySQL 3306 端口，启动系统，并在约 10 秒后自动打开浏览器。启动后会弹出一个标题为 `Company Manage Java` 的 Java 窗口，**保持该窗口开启**；关闭它即停止系统。

如果从源码压缩包重新解压，请先确认 `target\company-manage-java.jar` 存在；若不存在，按下面的步骤执行一次 Maven 构建。

### 手动启动

1. 确保本机已安装 MySQL 8.x，并导入上面的 SQL 脚本。
2. 修改 `src/main/resources/application.yml` 中的数据库账号密码：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/company_manage?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&sslMode=DISABLED&allowPublicKeyRetrieval=true
    username: root
    password: "123456"
```

3. 确保使用 JDK 17 或更高版本。如果系统默认 `java` 是 JDK 8，请先设置 `JAVA_HOME`：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
mvn -B -DskipTests clean package
java -jar target\company-manage-java.jar
```

4. 浏览器访问：

```text
http://127.0.0.1:8080
```

## 项目结构

```text
company_manage_java
├─ pom.xml
├─ README.md
├─ .gitignore
├─ 启动公司员工管理系统.bat
└─ src/main
   ├─ java/com/company/manage
   │  ├─ CompanyManageApplication.java
   │  ├─ annotation/       权限注解 @RequireRole
   │  ├─ common/           异常、加密、日期、编号、提示消息等工具
   │  ├─ config/           登录拦截器、全局模型、MVC 配置
   │  ├─ controller/       登录、工作台、部门、员工、任职、账号
   │  ├─ entity/           5 个实体类
   │  ├─ form/             页面表单对象
   │  ├─ mapper/           MyBatis-Plus Mapper 与自定义查询
   │  ├─ service/          业务逻辑
   │  └─ vo/               页面展示对象
   └─ resources
      ├─ application.yml
      ├─ db/company_manage.sql
      ├─ static/style.css
      └─ templates/        Thymeleaf 页面
```

## 实现说明

- 页面层使用 Thymeleaf，沿用原系统的 CSS 和页面风格。
- 登录状态保存在 HttpSession 中，`AuthInterceptor` 负责拦截未登录请求，`@RequireRole` 负责角色校验。
- 密码使用 `SHA-256("company_salt:" + 明文)` 计算，与原数据库中的账号口令保持一致。
- MyBatis-Plus 负责基本表 CRUD；员工明细、部门在岗人数、任职变动视图通过 Mapper 中的自定义 SQL 查询。
- 部门删除时捕获 `DataIntegrityViolationException`，并向页面返回外键约束提示。

