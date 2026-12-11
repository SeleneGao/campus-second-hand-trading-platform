# 校园二手交易平台 (Campus Secondhand Trading Platform)

## 📖 项目简介
本项目是一个面向高校师生的校园二手交易平台，旨在提供一个安全、便捷、可信的闲置物品交易环境。系统包含用户端（买家/卖家）和管理员端，涵盖商品发布、浏览、购买、订单管理及后台审核等核心功能。

## 🛠️ 技术栈
- **前端**：Vue 3 + Element Plus + Axios + Vue Router
- **后端**：Java 8 + Spring Boot + MyBatis-Plus + JWT
- **数据库**：MySQL 8.0 + Redis 7.2.4
- **开发工具**：IntelliJ IDEA, VS Code, Navicat

## ✨ 核心功能
1. **普通用户（买家/卖家）**：
   - 注册/登录、个人信息管理
   - 商品浏览、搜索、分类筛选
   - 发布商品、管理自己的商品（上下架）
   - 收藏/想要互动、评论互动
   - 下单支付、订单状态流转、申请退款
2. **系统管理员**：
   - 数据仪表盘查看
   - 用户管理（封禁/解封）
   - 商品审核与下架
   - 评论管理与日志审计

## 🚀 本地运行指南
### 1. 环境准备
- 安装 JDK 1.8、Maven 3.6+
- 安装 Node.js 16+
- 安装并启动 MySQL 8.0 和 Redis

### 2. 后端启动 (backend)
1. 导入项目到 IDEA，等待 Maven 依赖下载完毕。
2. 修改 `src/main/resources/application.yml` 中的数据库和 Redis 连接配置。
3. 运行 `CampusProductApplication.java` 主启动类。

### 3. 前端启动 (frontend)
1. 在终端进入前端目录。
2. 执行 `npm install` 安装依赖。
3. 执行 `npm run dev` 启动项目。
4. 浏览器访问终端中显示的地址。
