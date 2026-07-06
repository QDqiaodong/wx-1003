# wx-1003 小区非机动车停车棚充电桩楼栋关联分组系统

## 项目简介

小区非机动车停车棚充电桩楼栋关联分组系统，用于管理楼栋、停车棚、充电桩档案、双重分组绑定和功率分类模板。

## 技术栈

- 前端：Vue 3 + Vite + Element Plus
- 后端：Spring Boot 3.3 + JDK 17 + Spring Data JPA
- 数据库：MySQL 8
- 缓存：Redis
- 部署：Docker + Docker Compose + Nginx

## 端口说明

| 服务 | 地址 |
| --- | --- |
| 前端 | http://localhost:3103 |
| 后端 API | http://localhost:8103/api |
| MySQL | 127.0.0.1:3313 |
| Redis | 127.0.0.1:6413 |

## 启动方式

```bash
docker compose up -d --build
```

## 单独编译

```bash
cd backend && mvn compile -q
cd ../frontend && npm ci && npm run build
```

## Docker 构建说明

前后端 Dockerfile 已按依赖层和源码层分离。首次构建会下载 Maven/npm 依赖，后续只改业务源码时会复用 Docker 原生分层缓存。

## 常见排错

- 端口占用：检查 `.env` 中的 `FRONTEND_PORT`、`BACKEND_PORT`、`MYSQL_PORT`、`REDIS_PORT`。
- 后端编译失败：先执行 `mvn -version`，再检查 JDK、Lombok 和 `maven-compiler-plugin`。
- 前端构建失败：先执行 `npm ci`，再按 Vite 输出检查 import、组件导出名和环境变量。
