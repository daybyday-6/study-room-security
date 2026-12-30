# 更新日志

## v1.1.0（2026-12-24）单端口生产部署 / 免费云上线准备

### 新增
- 前端构建产物内嵌后端（`backend/src/main/resources/static`）：一个 jar 同时提供页面与 `/api/**` 接口
- 单页应用路由回退 `SpaController`：直达或刷新 `/login`、`/dashboard` 等前端路由不再 404
- `render.yaml`：Render Blueprint，可免费部署单端口服务（外部云 MySQL 如 TiDB Cloud Serverless）
- `DEPLOY.md` 新增「六、零成本上线：免费托管平台」完整步骤
- 数据库连接参数支持 `DB_PARAMS` 环境变量（云 MySQL 可配置 TLS）

### 变更
- 端口支持托管平台自动注入的 `PORT`：`server.port: ${SERVER_PORT:${PORT:8080}}`
- `backend/Dockerfile` 改为多阶段构建（Maven 编译 → JRE 运行），不依赖本地预打包产物
- 移除旧的根路径后端说明页（HomeController，含演示账号文案），`/` 直接返回系统首页
- 登录页不再显示演示账号与默认密码提示（账号保留）

### 验证
- 单端口生产模式（`PORT=8080`）下：`/` 返回系统首页、`/dashboard` 与 `/login` 路由回退 200、入口 JS 200、`/api/health` 为 UP、登录成功
- `docs/verify.py` 26 项断言全部通过

## v1.0.0（2026-12-24）首个可发布版本

### 新增
- 健康检查接口 `GET /api/health`（含数据库连通性检测，无需登录）
- 修改密码功能：`POST /api/user/change-password`，个人中心页面新增「修改密码」表单
- Docker 化部署：`backend/Dockerfile`、`frontend/Dockerfile`（多阶段构建 + nginx）
- `deploy/docker-compose.yml`：MySQL + 后端 + 前端一键编排，带健康检查与数据卷
- `deploy/.env.example`：数据库密码、JWT 密钥、端口、JVM 参数全部外置
- `DEPLOY.md` 部署文档、`LICENSE`（MIT）

### 变更
- `application.yml` 支持环境变量覆盖：`SERVER_PORT`、`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USER`、`DB_PASSWORD`、`JWT_SECRET`、`JWT_EXPIRATION`、`LOG_LEVEL`
- 默认日志级别由 `debug` 调整为 `info`

### 安全能力（v1.0.0 已包含）
- 目录与资源权限管理
- SQL 注入检测与拦截
- 基于角色的访问控制（RBAC）
- 敏感字段分级脱敏展示
- 操作审计日志
- 异常预约行为检测与告警
