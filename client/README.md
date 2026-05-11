# 学院事务一站式服务平台 - 前端

## 项目简介

基于 Vue 3 + Element Plus 的学院事务平台前端项目，访问后端 API 获取数据。

## 技术栈

- Vue 3 (Composition API)
- Vue Router 4
- Pinia (状态管理)
- Axios (HTTP 客户端)
- Element Plus (UI 组件库)
- ECharts (图表库)
- Vite (构建工具)

## 快速开始

### 1. 安装依赖

```bash
cd client
npm install
```

### 2. 开发环境运行

```bash
npm run dev
```

访问 http://localhost:3000

### 3. 生产环境打包

```bash
npm run build
```

## 项目结构

```
client/
├── src/
│   ├── api/              # API 接口封装
│   │   ├── auth.js       # 认证模块
│   │   ├── common.js     # 公共模块
│   │   ├── workorder.js  # 工单模块
│   │   ├── message.js    # 消息模块
│   │   └── admin.js      # 管理模块
│   ├── assets/           # 静态资源
│   ├── components/       # 公共组件
│   ├── router/           # 路由配置
│   ├── stores/           # Pinia 状态管理
│   │   ├── user.js       # 用户状态
│   │   └── message.js    # 消息状态
│   ├── styles/           # 全局样式
│   ├── utils/            # 工具函数
│   │   ├── request.js    # Axios 封装
│   │   └── constants.js  # 常量定义
│   ├── views/            # 页面组件
│   │   ├── admin/        # 管理端页面
│   │   ├── apply/        # 申请页面
│   │   ├── home/         # 首页
│   │   ├── layout/       # 布局组件
│   │   ├── login/        # 登录页
│   │   ├── message/      # 消息页面
│   │   └── workorder/    # 工单页面
│   ├── App.vue
│   └── main.js
├── index.html
├── package.json
└── vite.config.js
```

## 页面路由

| 路由 | 页面 | 角色 |
|------|------|------|
| /login | 登录页 | 公开 |
| /home | 首页 | 所有用户 |
| /apply | 选择申请类型 | 师生 |
| /apply/:typeId | 填写表单 | 师生 |
| /my-applications | 我的申请 | 师生 |
| /application/:id | 申请详情 | 申请人 |
| /workorders | 工单列表 | 处理人员 |
| /workorder/:id/handle | 工单处理 | 处理人员 |
| /messages | 站内消息 | 所有用户 |
| /admin/dashboard | 数据看板 | 管理员 |
| /admin/users | 用户管理 | 管理员 |
| /admin/departments | 部门管理 | 管理员 |
| /admin/roles | 角色管理 | 管理员 |
| /admin/form-types | 表单类型管理 | 管理员 |
| /admin/orders | 工单管理 | 管理员 |
| /admin/announcements | 公告管理 | 管理员 |
| /admin/reviews | 评价管理 | 管理员 |

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 超级管理员 | admin | 123456 |

## 配置说明

### 接口代理

项目默认代理到 `http://localhost:8080`，如需修改，编辑 `vite.config.js`：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',  // 修改为后端地址
      changeOrigin: true
    }
  }
}
```

### 权限说明

- `student` - 学生
- `teacher` - 教师
- `handler_it` - IT运维
- `handler_logistics` - 后勤
- `admin_staff` - 行政人员
- `admin_super` - 超级管理员

## 开发指南

### 添加新页面

1. 在 `views/` 下创建页面组件
2. 在 `router/index.js` 中添加路由
3. 如需权限控制，设置 `meta.requiresAuth`、`meta.requiresAdmin` 等

### 添加新 API

在 `api/` 目录下创建或扩展接口文件，使用 `request.js` 封装的方法：

```javascript
import request from '@/utils/request'

export function getExample(params) {
  return request({
    url: '/example',
    method: 'get',
    params
  })
}
```

## 构建部署

### 构建

```bash
npm run build
```

产物在 `dist/` 目录

### 部署

将 `dist/` 目录部署到 Nginx 等 Web 服务器：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://backend:8080;
    }
}
```
