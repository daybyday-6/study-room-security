# 基于 Spring Boot 的校园自习室信息安全访问控制系统

一个**安全增强版**的校园自习室预约系统。在预约主流程（登录注册、选座预约、取消、签到）之上，实现了 6 项面向数据安全的能力：目录与资源权限管理、SQL 注入检测拦截、基于角色的访问控制、敏感字段脱敏、操作审计日志、异常预约行为检测。

> 技术栈：**Spring Boot 2.7.18 + Vue 3 + Vite + MyBatis + MySQL 8.1 + JWT**（Java 11）
>
> 部署上线请看 [DEPLOY.md](DEPLOY.md)（Docker Compose 一键部署 / 裸机部署），更新记录见 [CHANGELOG.md](CHANGELOG.md)，开源协议 [MIT](LICENSE)。

---

## 一、目录结构

```
E:\校园自习室预约系统\
├── backend\                       # Spring Boot 后端
│   ├── src\main\java\com\studyroom\
│   │   ├── annotation\            # @Audit 审计注解
│   │   ├── common\                # 统一响应 / 异常 / 分页
│   │   ├── config\                # 安全配置：JWT拦截器、注入过滤、审计切面、脱敏初始化
│   │   ├── controller\            # REST 接口
│   │   ├── dto\                   # 请求对象 / VO
│   │   ├── entity\                # 实体
│   │   ├── mapper\                # MyBatis 注解 SQL
│   │   ├── service\               # 业务与安全逻辑
│   │   ├── util\                  # JWT / 脱敏 / IP 工具
│   │   └── StudyRoomApplication.java
│   ├── src\main\resources\application.yml
│   └── target\study-room-security-1.0.0.jar
├── frontend\                      # Vue 3 前端
│   ├── src\views\                 # 登录 / 布局 / 首页 / 预约 / 我的预约 / 个人信息 / 审计 / 安全中心
│   ├── src\api\                   # axios 封装
│   ├── src\router\                # 路由与守卫
│   ├── src\store\                 # Pinia 状态
│   └── dist\                      # 构建产物
├── docs\
│   ├── init.sql                   # 数据库初始化脚本
│   ├── verify.py                  # 端到端验证脚本（26 项断言）
│   └── login-preview.png          # 登录页效果图
└── README.md
```

---

## 二、环境与端口

| 项 | 值 |
|---|---|
| JDK | `E:\java`（Java 11.0.1） |
| Maven | IDEA 自带：`E:\IDEA\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn` |
| Maven 本地仓库 | `E:\校园自习室预约系统\.mvn\repository`（已重定向，避免 C 盘爆满） |
| MySQL | 服务名 `MySQL81`，端口 3306，用户 `root`，密码 `123456789` |
| 后端 | http://localhost:8080 |
| 前端 | http://localhost:5173 |

---

## 三、一键启动（当前已在运行）

### 1. 后端

```bash
cd /e/校园自习室预约系统/backend
/e/java/bin/java -jar target/study-room-security-1.0.0.jar
```

如需重新打包（IDEA 自带 Maven，已配阿里云镜像）：

```bash
MVN="/e/IDEA/IntelliJ IDEA Community Edition 2025.2.6.2/plugins/maven/lib/maven3/bin/mvn"
cd /e/校园自习室预约系统/backend
"$MVN" -s "/e/校园自习室预约系统/.mvn/settings.xml" -q -DskipTests clean package
```

### 2. 前端

```bash
cd /e/校园自习室预约系统/frontend
npm run dev        # 开发模式，http://localhost:5173
# 或
npm run preview    # 预览构建产物 dist/
```

> 前端 Vite 已配置 `/api` 代理到 `http://localhost:8080`，无需关心跨域。
>
> 后端 jar 已内嵌前端构建产物：直接访问 `http://localhost:8080/` 就是系统页面（与 5173 等效），单端口即可对外提供服务。开发阶段仍推荐用 `npm run dev` 的 5173（热更新）；前端改动后重新构建时，执行 `npm run build` 并把 `dist` 内容复制到 `backend/src/main/resources/static` 再打包后端。

### 3. 数据库（已初始化，仅重建时需要）

```bash
export MYSQL_PWD='123456789'
"/c/Program Files/MySQL/MySQL Server 8.1/bin/mysql.exe" -uroot \
  --default-character-set=utf8mb4 < "/e/校园自习室预约系统/docs/init.sql"
```

> 应用启动时会通过 `DataInitializer` 自动把所有账号密码重置为 BCrypt 哈希（明文 `123456`）。

---

## 四、演示账号（密码统一为 `123456`）

| 账号 | 角色 | 说明 |
|---|---|---|
| `admin` | 管理员 ADMIN | 全部权限，可见完整敏感字段，可访问安全中心与审计日志 |
| `teacher` | 教师 TEACHER | 可查看全部预约，不可访问安全中心/审计日志 |
| `student` / `student2` | 学生 STUDENT | 只能访问本人预约数据，敏感字段脱敏 |

浏览器打开 http://localhost:5173 即可登录使用。

---

## 五、6 大安全功能说明与验证方式

| # | 功能 | 实现位置 | 如何验证 |
|---|---|---|---|
| 1 | 目录与资源权限管理 | `JwtInterceptor` + `access_rule` 表 + `dir:others` 规则 | 学生调用 `/api/user/other/{id}` 被 403 拦截；学生无法取消他人预约 |
| 2 | SQL 注入检测与拦截 | `SqlInjectionUtil` + `SqlInjectionFilter` + MyBatis `#{}` 预编译 | 查询参数传 `' OR '1'='1` / `UNION SELECT`，返回 400 且写入 `attack_log` |
| 3 | 基于角色的访问控制 RBAC | `JwtInterceptor` + `access_rule` 表 + 路由守卫 | 学生访问 `/api/security/**`、教师访问 `/api/audit/**` 均被 403 拦截 |
| 4 | 敏感字段脱敏展示 | `MaskUtil` + `AuthService.toVO()` | 学生登录看到 `2026****1001`；管理员登录看到完整 `2026001001` |
| 5 | 操作审计日志 | `@Audit` + `AuditAspect` + `audit_log` 表 | 登录/预约/取消后，`/api/audit/list` 可按用户、时间检索到记录 |
| 6 | 异常预约行为检测 | `AnomalyDetectService` + `detect_rule` / `anomaly_alert` 表 | 短时间频繁取消预约 → 自动生成 PENDING 告警；同 IP 多账号登录触发告警 |

一键运行全部 26 项验证（需前后端均已启动）：

```bash
cd /e/校园自习室预约系统
python docs/verify.py
```

---

## 六、接口一览

| 模块 | 方法 | 路径 | 权限 |
|---|---|---|---|
| 登录 | POST | `/api/auth/login` | 公开 |
| 注册 | POST | `/api/auth/register` | 公开 |
| 自习室列表 | GET | `/api/room/list` | 登录 |
| 座位列表 | GET | `/api/room/seats/{roomId}` | 登录 |
| 可用座位 | GET | `/api/room/available?roomId=&date=&slot=` | 登录 |
| 预约 | POST | `/api/reservation/book` | 登录 |
| 取消 | POST | `/api/reservation/cancel/{id}` | 本人/管理员 |
| 签到 | POST | `/api/reservation/checkin/{id}` | 本人/管理员 |
| 我的预约 | GET | `/api/reservation/mine` | 登录 |
| 全部预约 | GET | `/api/reservation/all` | 教师/管理员 |
| 用户列表 | GET | `/api/user/list` | 登录（脱敏） |
| 审计日志 | GET | `/api/audit/list` | 管理员 |
| 安全概览 | GET | `/api/security/overview` | 管理员 |
| 权限规则 | GET/POST/DELETE | `/api/security/rules` | 管理员 |
| 攻击日志 | GET | `/api/security/attacks` | 管理员 |
| 异常告警 | GET | `/api/security/alerts` | 管理员 |
| 检测规则 | GET | `/api/security/detect-rules` | 管理员 |

---

## 七、验证结果

`python docs/verify.py` 运行结果：**26 项全部通过**，覆盖登录注册、脱敏、SQL 注入拦截、RBAC、越权拦截、预约主流程、审计日志、异常告警。

---

## 八、常见问题

1. **后端启动报端口占用**：`netstat -ano | findstr :8080` 找到 PID 后 `taskkill /PID <pid> /F`。
2. **数据库连接失败**：确认 `MySQL81` 服务在运行，密码为 `123456789`；配置在 `backend/src/main/resources/application.yml`。
3. **打包时 jar 被占用**：先停止正在运行的后端进程，再执行 `clean package`。
4. **前端白屏**：确认用 `npm run dev` 启动而非直接打开 `dist/index.html`；Vite 代理需后端同时在线。
5. **npm 装依赖慢**：项目 `.npmrc` 已指向 `registry.npmmirror.com`，缓存放在 E 盘。
