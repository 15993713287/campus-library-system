# 校园图书借阅管理系统

> 软件工程项目实训作品 · 前后端分离 · Spring Boot 3 + Vue 3
> 研发组：软件工程2301-第3组（提交前请把文件夹名、本文档中的班级/组号/成员改成自己的真实信息）

---

## 一、运行环境（本机已验证的实际版本）

| 软件 | 版本 | 说明 |
|---|---|---|
| JDK | 17.0.21（Temurin） | Spring Boot 3 最低要求 JDK 17，**不能用 JDK 8/11** |
| Maven | 3.9.16 | 打包后端 |
| MySQL | 8.0.39 | 需要 8.0.16 以上（用到了 CHECK 约束、生成列） |
| Node.js | 22.23.2 | 运行前端 |
| npm | 10.9.8 | 安装前端依赖 |
| 浏览器 | Chrome / Edge 最新版 | 演示用 |

后端端口 **8081**（8080 在本机被别的软件占用，如被占用改成 8082，同时改
`frontend/vite.config.js` 里的 proxy target）。
前端端口 **5173**。

---

## 二、目录结构

```
软件工程2301-第3组/
├── backend/                    后端源码（Spring Boot 3 + MyBatis-Plus）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/library/
│       │   ├── controller/     接口层：Auth / Book / Reader / Borrow / Stat
│       │   ├── service/        业务层（借还书的事务与规则都在这里）
│       │   ├── mapper/         数据访问层（MyBatis-Plus + 自定义 SQL）
│       │   ├── entity/         与数据库表一一对应的实体
│       │   ├── dto/ vo/        请求参数对象 / 返回展示对象
│       │   ├── common/         统一返回 Result、全局异常处理
│       │   ├── config/         MyBatis-Plus 分页、拦截器注册、跨域
│       │   ├── interceptor/    登录拦截器
│       │   └── util/           token 存储
│       └── resources/
│           ├── application.yml 数据源、端口、MyBatis 配置
│           └── mapper/BorrowRecordMapper.xml  多表关联查询 / 统计 SQL
├── frontend/                   前端源码（Vue 3 + Vite + Element Plus）
│   └── src/
│       ├── api/                axios 封装 + 接口定义
│       ├── views/              5 个页面
│       ├── layout/             侧边栏 + 顶栏布局
│       └── router/             路由与登录守卫
├── db/library.sql              建库建表 + 初始数据（一次执行成功）
└── docs/                       答辩 PPT、贡献信息表、AI 使用记录表、个人代码说明
```

> 提交压缩包时**不要**带 `frontend/node_modules`、`backend/target`（已按老师要求排除）。

---

## 三、数据库导入（先做这一步）

1. 启动 MySQL 8（Windows 服务名一般是 `MySQL80`）。
2. 用命令行或 Navicat 执行 `db/library.sql`：

```bash
# 命令行方式（在仓库根目录执行，-p 后面直接跟自己的密码）
mysql -uroot -p123456 --default-character-set=utf8mb4 < db/library.sql
```

或在 Navicat 里新建连接 → 打开 `library.sql` → 全选 → 运行。
脚本第一句是 `DROP DATABASE IF EXISTS library_db`，可反复执行，不会残留脏数据。

3. 脚本会自动创建数据库 `library_db`、4 张表、初始数据（12 本图书、6 位读者、6 条借阅记录）。

**修改数据库密码**：如果本机 MySQL 密码不是 `123456`，改
`backend/src/main/resources/application.yml` 中的 `spring.datasource.password`。

---

## 四、启动后端

方式一（IDEA，推荐给答辩现场）：
1. 用 IntelliJ IDEA 打开 `backend` 目录，确认 Project SDK 为 JDK 17。
2. 运行 `com.example.library.LibraryApplication`。
3. 控制台出现 `Tomcat started on port 8081` 即启动成功。

方式二（命令行）：

```bash
cd backend
mvn clean package -DskipTests
java -jar target/library-backend.jar
```

自检：浏览器访问 `http://localhost:8081/api/book/page` 应返回
`{"code":401,"msg":"登录已失效，请重新登录"}`（说明接口通了，只是没登录）。

---

## 五、启动前端

```bash
cd frontend
npm install          # 国内网络慢可加 --registry=https://registry.npmmirror.com
npm run dev
```

浏览器打开 `http://localhost:5173`。

如果需要打包成静态文件：`npm run build`，产物在 `frontend/dist`。

**默认账号：`admin` / 密码：`123456`**

---

## 六、功能清单（对应老师“登录 + 1 个核心模块完整增删改查 + 1 个统计”的要求）

| 模块 | 功能 |
|---|---|
| 登录 | 账号密码登录（MD5 校验）、token 鉴权、拦截器保护所有业务接口、退出登录 |
| 图书管理 | 分页条件查询（书名/作者/ISBN/分类/状态）、新增、修改、删除、上架/下架；**同一 ISBN 不可重复登记** |
| 读者管理 | 分页条件查询、新增、修改、删除、停用；借书证号唯一；有未还图书不能停用 |
| 借书还书 | 借书（校验读者、库存、借阅上限、重复借阅）、还书（库存回补、防重复归还） |
| 借阅记录 | 按书名/ISBN/读者/证号/状态/借出日期区间分页查询，自动标记逾期天数 |
| 数据概览（统计） | 馆藏种类/册数/可借数/读者数/在借数/逾期数、最近 7 天借阅趋势图、借阅排行 Top5、逾期提醒 |

业务规则（老师答辩必问，可在代码里对应找到）：

1. **同一 ISBN 不可重复登记**：`BookServiceImpl.save/update` 先查一次 → 数据库 `uk_isbn` 唯一索引兜底。
2. **已借出不可再借**：同一读者 + 同一本书 + 未归还 → 拒绝；数据库层用生成列 `active_key` + 唯一索引
   `uk_active_borrow` 再兜底一次。
3. **库存扣减防并发**：不用“先 select 再 update”，而是
   `UPDATE book SET available_stock = available_stock - 1 WHERE id = ? AND available_stock > 0`，
   受影响行数为 0 就抛异常回滚，由 InnoDB 行锁保证只成功一次。
4. **还书防重复**：`UPDATE borrow_record SET status=1 ... WHERE id=? AND status=0`，更新到 0 行说明已还过。
5. **数据一致性**：借书、还书各是一个 `@Transactional` 事务（更新库存 + 写/改记录要么都成功要么都回滚）；
   `CHECK (available_stock BETWEEN 0 AND total_stock)` 保证不会出现负数或超卖。
6. **流水不删**：有借阅记录的图书/读者不允许删除（外键 + 业务校验），保证历史可追溯。

---

## 七、接口一览

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 登录，返回 token |
| POST | `/api/auth/logout` | 退出登录 |
| GET | `/api/book/page` | 图书分页查询 |
| GET | `/api/book/{id}` | 图书详情 |
| POST | `/api/book` | 新增图书 |
| PUT | `/api/book` | 修改图书 |
| DELETE | `/api/book/{id}` | 删除图书 |
| GET | `/api/book/options` | 可借图书下拉 |
| GET | `/api/book/categories` | 分类下拉 |
| GET | `/api/reader/page` | 读者分页查询 |
| POST/PUT | `/api/reader` | 新增 / 修改读者 |
| DELETE | `/api/reader/{id}` | 删除读者 |
| GET | `/api/reader/options` | 正常读者下拉 |
| POST | `/api/borrow` | 借书 `{readerId, bookId}` |
| POST | `/api/borrow/return/{id}` | 还书（记录 id） |
| GET | `/api/borrow/page` | 借阅记录查询（keyword/state/bookId/readerId/startDate/endDate） |
| GET | `/api/stat/overview` | 统计概览 |
| GET | `/api/stat/hot-books` | 借阅排行 |
| GET | `/api/stat/trend` | 最近 N 天借阅趋势 |

统一返回结构：`{ code, msg, data }`，`code=200` 成功、`401` 未登录、`500` 业务异常。

---

## 八、数据库表设计

| 表 | 作用 | 关键约束 |
|---|---|---|
| `sys_user` | 后台登录用户 | `uk_username` 唯一 |
| `book` | 图书 | `uk_isbn` 唯一、`chk_stock` 库存范围检查 |
| `reader` | 读者（借书证） | `uk_reader_no` 唯一 |
| `borrow_record` | 借阅流水 | 外键关联 book/reader、`uk_active_borrow` 保证同一读者同一本书只有一条在借记录 |

关系：`book 1 —— n borrow_record n —— 1 reader`（借阅记录是图书与读者的多对多关联，还带借出/应还/归还时间）。

---

## 九、常见问题

| 现象 | 原因与处理 |
|---|---|
| 启动报 `Port 8081 was already in use` | 端口被占，改 `application.yml` 的 `server.port`，同时改前端 proxy |
| 启动报 `Access denied for user 'root'` | `application.yml` 里的数据库密码与本机不一致 |
| 报 `Unknown database 'library_db'` | 还没执行 `db/library.sql` |
| 前端页面空白/接口 500 | 先确认后端已启动在 8081；打开浏览器 F12 看 Network |
| 中文乱码 | 数据库、连接串、表都是 utf8mb4；导入时加 `--default-character-set=utf8mb4` |
| 登录后刷新需要重新登录 | 正常现象：登录态存在后端内存（简易 token），重启后端需要重新登录，答辩时如实说明即可 |

---

## 十、未完成部分（答辩如实说明）

- 没有做读者自助端（只做了管理员后台），原因是时间有限，优先保证核心借还流程跑通。
- 没有做逾期罚金计算、图书预约、续借，原因同上，属于“功能范围宁少勿多”的取舍。
- 登录态用内存 Map 存 token，未引入 Redis/JWT，重启后端需要重新登录。
