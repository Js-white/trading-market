# 企业内部闲置物品交易市场 - 开发需求文档

## 📋 项目概述

本项目是一个企业内部二手交易平台，具备完整的商品发布、交易、订单管理和后台管理功能。

## 🛠 技术栈

| 分类 | 技术 | 版本 | 选型理由 |
|------|------|------|----------|
| 后端框架 | Spring Boot | 2.7.18 | 企业级成熟框架，兼容Java 8 |
| 数据库 | MySQL | 5.7 | 支持悲观锁FOR UPDATE，适合订单场景 |
| 缓存 | Redis | 7.0+ | 购物车存储、Session管理 |
| 前端框架 | Vue | 3.4.x | 组合式API，开发效率高 |
| UI样式 | TailwindCSS | 3.x | 原子化CSS，快速构建精美页面 |
| 图表库 | ECharts | 5.x | 强大的数据可视化能力 |
| 鉴权 | JWT | - | 无状态鉴权，适合分布式场景 |

## 📁 项目目录结构

```
trading_market_pro/
├── backend/                    # Spring Boot后端
│   ├── src/main/java/com/example/app/
│   │   ├── controller/         # REST API控制层
│   │   ├── service/            # 业务逻辑层
│   │   ├── repository/         # 数据访问层
│   │   ├── entity/             # 实体类
│   │   ├── dto/                # 数据传输对象
│   │   ├── config/             # 配置类
│   │   ├── security/           # JWT鉴权
│   │   ├── scheduler/          # 定时任务
│   │   └── enums/              # 枚举类
│   └── src/main/resources/
│       ├── application.yml     # 应用配置
│       └── schema.sql          # 数据库初始化脚本
├── src/                        # Vue前端
│   ├── components/             # 公共组件
│   ├── views/                  # 页面视图
│   │   └── admin/              # 管理后台
│   ├── router/                 # 路由配置
│   ├── api/                    # API封装
│   └── App.vue                 # 根组件
├── package.json                # 前端依赖
├── vite.config.js              # Vite配置
├── tailwind.config.js          # TailwindCSS配置
└── postcss.config.js           # PostCSS配置
```

## 🗄 数据库表结构

### 表清单

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| `users` | 用户信息表 | id, username, password, role_id, status |
| `roles` | 角色表 | id, name, description |
| `categories` | 商品分类表 | id, name, description |
| `products` | 商品表 | id, title, price, description, images, status, stock, version |
| `comments` | 评论表 | id, product_id, user_id, content |
| `cart_items` | 购物车项表 | id, user_id, product_id, quantity |
| `orders` | 订单主表 | id, order_no, user_id, total_amount, status |
| `order_items` | 订单项表 | id, order_id, product_id, price, quantity |
| `payments` | 支付记录表 | id, order_id, pay_no, amount, status |

### 初始化数据

```sql
-- 角色
INSERT INTO roles (id, name, description) VALUES (1, 'ADMIN', '管理员');
INSERT INTO roles (id, name, description) VALUES (2, 'USER', '普通用户');

-- 分类
INSERT INTO categories (name, description) VALUES ('电子产品', '手机、电脑、平板等');
INSERT INTO categories (name, description) VALUES ('家居用品', '家具、厨具、装饰品等');
INSERT INTO categories (name, description) VALUES ('服装配饰', '衣服、鞋子、包包等');
INSERT INTO categories (name, description) VALUES ('图书教材', '书籍、教材、学习资料等');
INSERT INTO categories (name, description) VALUES ('运动户外', '运动器材、户外装备等');
INSERT INTO categories (name, description) VALUES ('其他', '其他闲置物品');
```

## 🔌 API接口清单

### 认证接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户注册 | POST | /api/auth/register | 用户名、密码、邮箱等 |
| 用户登录 | POST | /api/auth/login | 返回JWT Token |

### 商品接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取商品列表 | GET | /api/products | 支持分页、搜索、分类筛选 |
| 获取商品详情 | GET | /api/products/{id} | 包含评论列表 |
| 发布商品 | POST | /api/products | 支持多图上传 |
| 更新商品状态 | PUT | /api/products/{id}/status | 在售/已售出 |
| 删除商品 | DELETE | /api/products/{id} | 需权限验证 |

### 购物车接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取购物车 | GET | /api/cart | 当前用户购物车 |
| 添加商品 | POST | /api/cart | 商品ID、数量 |
| 更新数量 | PUT | /api/cart/{itemId} | 修改数量 |
| 删除商品 | DELETE | /api/cart/{productId} | 从购物车移除 |

### 订单接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 创建订单 | POST | /api/orders | 从购物车生成订单 |
| 获取订单列表 | GET | /api/orders | 当前用户订单 |
| 获取订单详情 | GET | /api/orders/{id} | 订单详情与商品列表 |
| 更新订单状态 | PUT | /api/orders/{id}/status | 状态流转 |

### 支付接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 创建支付 | POST | /api/payment/create/{orderId} | 生成支付订单 |
| 模拟支付 | POST | /api/payment/pay | 完成支付 |
| 支付回调 | POST | /api/payment/webhook | Webhook通知 |

### 管理后台接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取图表数据 | GET | /admin/chart-data | 销量趋势、品类占比、Top10 |
| 获取所有订单 | GET | /admin/orders | 管理员查看所有订单 |
| 导出订单 | GET | /admin/export/orders | Excel导出 |

## 🎯 核心功能

### 1. 用户系统
- ✅ JWT无状态鉴权
- ✅ RBAC角色权限控制（管理员/普通用户）
- ✅ 注册/登录流程

### 2. 商品管理
- ✅ 商品发布（支持多图上传）
- ✅ 商品列表（网格布局、关键词搜索、分类筛选）
- ✅ 商品详情（大图展示、评论区）
- ✅ 状态管理（在售/已售出）

### 3. 购物车
- ✅ 添加商品到购物车
- ✅ 修改数量、移除商品
- ✅ 清空购物车

### 4. 订单系统
- ✅ 事务下单（生成订单+扣库存+清购物车）
- ✅ 订单状态机（待支付→已支付→发货中→已完成/已取消）
- ✅ 超时自动取消（15分钟未支付）
- ✅ 悲观锁防超卖

### 5. 支付模块
- ✅ Mock支付服务
- ✅ Webhook回调与验签

### 6. 管理后台
- ✅ 数据可视化大屏
  - 销量趋势折线图（近7天）
  - 品类占比饼图
  - 销量Top10商品排行榜
- ✅ 订单管理
- ✅ Excel报表导出

## 🔄 订单状态流转

```
待支付 (1)
   │
   ├── 支付成功 → 已支付 (2)
   │       │
   │       └── 商家发货 → 发货中 (3)
   │               │
   │               └── 用户确认 → 已完成 (4)
   │
   └── 超时/取消 → 已取消 (5)
```

## 🚀 启动步骤

### 环境准备
1. **MySQL 5.7**：创建数据库 `trading_market`
2. **Redis**：启动Redis服务（默认端口6379）

### 数据库初始化
```bash
mysql -u root -p trading_market < backend/src/main/resources/schema.sql
```

### 配置修改
修改 `backend/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    username: your_username
    password: your_password
```

### 启动后端
```bash
cd backend
mvn spring-boot:run
```

### 启动前端
```bash
npm install
npm run dev
```

## 🌐 访问地址

| 服务 | 地址 |
|------|------|
| 前端首页 | http://localhost:5173 |
| 后端API | http://localhost:8080 |
| Swagger文档 | http://localhost:8080/swagger-ui.html |

## 🔐 创建管理员账号

注册普通用户后，在数据库中修改角色：
```sql
UPDATE users SET role_id = 1 WHERE username = 'your_username';
```

## 📝 任务开发清单

| 阶段 | 任务 | 状态 |
|------|------|------|
| Phase 1 | 初始化项目结构，配置MySQL和Redis | ✅ |
| Phase 2 | 设计并创建数据库表结构 | ✅ |
| Phase 3 | 实现JWT鉴权框架 | ✅ |
| Phase 4 | RBAC权限配置与拦截 | ✅ |
| Phase 5 | 商品CRUD接口 | ✅ |
| Phase 6 | 评论模块与文件上传服务 | ✅ |
| Phase 7 | 购物车功能 | ✅ |
| Phase 8 | 订单系统（事务下单/状态机/超时取消） | ✅ |
| Phase 9 | 并发控制与防超卖 | ✅ |
| Phase 10 | Mock支付服务与Webhook回调 | ✅ |
| Phase 11 | 前端Vue项目初始化与用户端页面 | ✅ |
| Phase 12 | 管理后台（数据可视化大屏/报表导出） | ✅ |

---

**版本**: 1.0.0  
**创建日期**: 2024年  
**作者**: Development Team