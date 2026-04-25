# 助农扶贫系统

## 项目简介

助农扶贫系统是一个完整的前后端分离系统，旨在助力乡村振兴，连接城乡，帮助农户销售农产品，管理扶贫项目。

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis-Plus 3.5.3.1
- **安全**: Spring Security + JWT
- **数据库**: MySQL 8.x
- **API文档**: Knife4j (Swagger)
- **工具库**: Hutool

### 前端
- **框架**: Vue 3
- **UI组件**: Element Plus
- **路由**: Vue Router 4
- **状态管理**: Pinia
- **HTTP客户端**: Axios
- **构建工具**: Vite

## 功能模块

### 1. 农户信息管理
- 农户基本信息登记与维护
- 贫困等级管理（一般贫困、中度贫困、重度贫困）
- 帮扶历史记录追踪
- 农户统计信息

### 2. 农产品管理
- 农产品信息发布
- 产品上架/下架管理
- 库存管理
- 质检证明上传
- 产品审核流程
- 分类管理

### 3. 扶贫项目管理
- 项目立项与审批
- 资金拨付追踪
- 资金使用记录
- 项目进度跟踪
- 项目统计信息

### 4. 在线商城
- 商品展示（推荐、热销、新品）
- 购物车管理
- 收货地址管理
- 下单购买
- 支持个人用户和企业批量采购

### 5. 订单管理
- 订单创建
- 订单支付
- 订单发货
- 订单签收
- 订单取消
- 退款申请与处理
- 订单状态日志追踪

## 项目结构

```
├── backend/                          # 后端项目
│   ├── pom.xml                       # Maven配置
│   └── src/main/
│       ├── java/com/poverty/
│       │   ├── PovertyAlleviationApplication.java  # 启动类
│       │   ├── common/              # 公共模块
│       │   │   ├── Result.java      # 统一响应
│       │   │   ├── PageResult.java  # 分页响应
│       │   │   └── ErrorCode.java   # 错误码枚举
│       │   ├── config/              # 配置类
│       │   │   ├── MybatisPlusConfig.java
│       │   │   ├── CorsConfig.java
│       │   │   └── Knife4jConfig.java
│       │   ├── controller/          # 控制器
│       │   ├── dto/                 # 数据传输对象
│       │   ├── entity/              # 实体类
│       │   ├── exception/           # 异常处理
│       │   ├── mapper/              # 数据访问层
│       │   ├── security/            # 安全模块
│       │   ├── service/             # 业务逻辑层
│       │   └── util/                # 工具类
│       └── resources/
│           └── application.yml      # 配置文件
│
├── frontend/                         # 前端项目
│   ├── package.json                  # 依赖配置
│   ├── vite.config.js                # Vite配置
│   ├── index.html                    # 入口HTML
│   └── src/
│       ├── main.js                   # 入口JS
│       ├── App.vue                   # 根组件
│       ├── api/                      # API接口
│       ├── layouts/                  # 布局组件
│       │   ├── MainLayout.vue       # 前台布局
│       │   ├── AdminLayout.vue      # 管理员布局
│       │   └── FarmerLayout.vue     # 农户布局
│       ├── router/                   # 路由配置
│       ├── store/                    # 状态管理
│       ├── styles/                   # 样式文件
│       ├── utils/                    # 工具函数
│       └── views/                    # 页面组件
│
└── docs/
    └── database/
        └── poverty_alleviation.sql   # 数据库脚本
```

## 快速开始

### 环境要求
- JDK 1.8+
- Node.js 16+
- MySQL 8.x
- Maven 3.6+

### 后端启动

1. **创建数据库**
```sql
-- 执行数据库脚本
mysql -u root -p < docs/database/poverty_alleviation.sql
```

2. **修改配置**
```yaml
# backend/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/poverty_alleviation?useUnicode=true&characterEncoding=utf-8
    username: root
    password: your_password  # 修改为你的密码
```

3. **启动后端**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

4. **访问API文档**
- 接口文档: http://localhost:8080/doc.html

### 前端启动

1. **安装依赖**
```bash
cd frontend
npm install
```

2. **启动开发服务器**
```bash
npm run dev
```

3. **访问系统**
- 前台地址: http://localhost:3000

4. **生产构建**
```bash
npm run build
```

## 默认账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员 |

## API接口

### 认证接口
- `POST /api/auth/login` - 登录
- `POST /api/auth/register` - 注册
- `GET /api/auth/info` - 获取用户信息
- `POST /api/auth/logout` - 登出

### 农户管理
- `GET /api/farmer/page` - 分页查询农户列表
- `GET /api/farmer/{id}` - 查询农户详情
- `POST /api/farmer` - 新增农户
- `PUT /api/farmer` - 更新农户
- `DELETE /api/farmer/{id}` - 删除农户

### 农产品管理
- `GET /api/product/page` - 分页查询产品列表
- `GET /api/product/detail/{id}` - 查询产品详情
- `GET /api/product/recommend` - 获取推荐商品
- `GET /api/product/hot` - 获取热销商品
- `POST /api/product` - 新增产品
- `PUT /api/product/status/{id}` - 上架/下架

### 订单管理
- `GET /api/order/page` - 分页查询订单
- `GET /api/order/{id}` - 查询订单详情
- `POST /api/order/create` - 创建订单
- `POST /api/order/pay/{id}` - 支付订单
- `POST /api/order/ship/{id}` - 发货
- `POST /api/order/receive/{id}` - 确认收货
- `POST /api/order/cancel/{id}` - 取消订单

## 订单状态流转

```
待付款(PENDING_PAYMENT)
    ↓ 支付
已付款(PAID)
    ↓ 发货
已发货(SHIPPED)
    ↓ 签收
已签收(DELIVERED) ── 订单完成

待付款(PENDING_PAYMENT)
    ↓ 取消
已取消(CANCELLED)

已付款(PAID)/已发货(SHIPPED)/已签收(DELIVERED)
    ↓ 申请退款
退款中(REFUNDING)
    ↓ 同意退款
已退款(REFUNDED)
```

## 角色权限

| 角色 | 权限 |
|------|------|
| ADMIN | 全部权限，包括用户管理、系统配置等 |
| FARMER | 农户信息维护、产品管理、订单查看 |
| USER | 商品浏览、购物车、下单、订单管理 |
| ENTERPRISE | 企业用户，支持批量采购 |

## 注意事项

1. 首次运行前，请确保已执行数据库脚本
2. 请修改数据库连接密码为实际密码
3. JWT密钥请在生产环境中修改为安全的密钥
4. 文件上传大小限制可在application.yml中配置

## 技术支持

如有问题，请查看：
- 后端日志
- 浏览器控制台
- API文档: http://localhost:8080/doc.html
