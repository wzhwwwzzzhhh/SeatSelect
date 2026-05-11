# 📚 自习室座位预约系统

基于 **Spring Boot + Vue.js + MySQL** 开发的自习室座位预约管理系统，支持学生在线预约座位、管理员后台管理。

---

## 🚀 快速开始

### 环境要求

| 环境 | 版本 |
|:----|:----|
| JDK | 1.8+ |
| MySQL | 5.7+ |
| Node.js | 16+ |
| Maven | 3.6+ |

### 1️⃣ 初始化数据库

```sql
source sql/seat01.sql
```

### 2️⃣ 配置数据库连接

```bash
# 复制数据库配置模板
cp backend/src/main/resources/application-mysql.yml.template \
   backend/src/main/resources/application-mysql.yml

# 编辑配置文件，修改为自己的数据库密码
# password: your_password_here
```

### 3️⃣ 启动后端

```bash
cd backend
mvn package -DskipTests
java -jar target/seat-selection-1.0.0.jar
```

### 4️⃣ 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 5️⃣ 访问系统

打开浏览器访问 **http://localhost:5173**

---

## 🔑 测试账号

| 角色 | 用户名 | 密码 |
|:----:|:------:|:----:|
| 👑 管理员 | admin | admin123 |
| 👤 学生 | 2024001 | student123 |
| 👤 学生 | 2024002 | student123 |

---

## 📖 功能演示流程

### 学生端

```
登录 → 选择自习室 → 选择座位 → 确认预约 → 签到（扫码/手动）
                                                    ↓
                                              查看预约记录
```

### 管理端

```
登录（admin/admin123）→ 仪表盘（数据概览）
                       → 自习室管理（CRUD + 开关）
                       → 座位管理（单个/批量生成 + 二维码下载）
                       → 预约记录（查看所有预约）
                       → 用户管理（启用/禁用 + 重置违约）
```

---

## 🏗️ 项目结构

```
SeatSelection/
├── backend/                    # 后端（Spring Boot）
│   ├── src/main/java/          # Java 源码
│   │   ├── common/             # 通用响应体、状态码
│   │   ├── config/             # 配置类（Security、CORS、JWT）
│   │   ├── controller/         # 控制器（REST API）
│   │   ├── dto/                # 数据传输对象
│   │   ├── entity/             # 实体类
│   │   ├── mapper/             # MyBatis 接口
│   │   ├── service/            # 业务逻辑层
│   │   ├── task/               # 定时任务（自动签到检查）
│   │   └── util/               # 工具类（JWT、二维码生成）
│   ├── src/main/resources/     # 配置文件
│   │   ├── mapper/             # MyBatis XML映射
│   │   └── application.yml     # 主配置
│   └── pom.xml
├── frontend/                   # 前端（Vue 3 + Element Plus）
│   ├── src/
│   │   ├── api/                # API接口封装
│   │   ├── router/             # 路由配置
│   │   ├── stores/             # Pinia 状态管理
│   │   ├── views/              # 页面组件
│   │   │   ├── admin/          # 管理端页面
│   │   │   ├── student/        # 学生端页面
│   │   │   ├── Login.vue       # 登录页
│   │   │   └── Register.vue    # 注册页
│   │   └── assets/             # 全局样式
│   └── package.json
└── sql/                        # 数据库脚本
    └── seat01.sql              # 建表 + 初始数据
```

---

## ⚙️ 技术栈

| 层次 | 技术 |
|:----|:-----|
| 🖥️ 后端框架 | Spring Boot 2.7 + MyBatis |
| 🔐 安全认证 | Spring Security + JWT |
| 🗄️ 数据库 | MySQL 8.0 （支持 H2 演示模式） |
| 🎨 前端框架 | Vue 3 (Composition API) |
| 📦 UI 组件库 | Element Plus |
| 🛣️ 路由 | Vue Router 4 |
| 🏪 状态管理 | Pinia |
| 🔗 HTTP 请求 | Axios |
| 📱 二维码 | ZXing |

---

## 🎨 功能特性

### 学生端
- 自习室列表展示（楼栋、楼层、座位数、开放时间）
- 座位可视化布局（区分区域、插座、靠窗）
- 座位预约（选择日期、时间段）
- 我的预约（签到、取消、二维码凭证）
- 扫码签到演示（摄像头扫码 + 手动输入）
- 个人资料修改

### 管理端
- 仪表盘（自习室数、总座位、今日预约、用户数）
- 自习室管理（新增、编辑、删除、开关）
- 座位管理（单个/批量生成、启用/维护、二维码下载）
- 预约记录查看
- 用户管理（启用/禁用、重置违约）
- 创建管理员

### 特色功能
- ⏰ 自动签到检查（定时任务处理超时未签到）
- ⚠️ 违约机制（累计3次封禁7天）
- 📱 二维码生成（可打印张贴在座位上）
- 📢 系统公告展示

---

## 📊 数据库设计

| 表名 | 说明 |
|:----|:-----|
| `user` | 用户（学生/管理员） |
| `room` | 自习室 |
| `seat` | 座位 |
| `reservation` | 预约记录 |
| `notice` | 公告 |
| `violation_record` | 违约记录 |

---

## 📝 项目信息

- **课程**：Java 全栈开发
- **开发者**：wzhwwwzzzhhh
