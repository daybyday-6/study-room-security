# 部署上线指南

本项目支持两种上线方式：**Docker Compose 一键部署（推荐）** 和 **裸机部署**，并附带备案、HTTPS、备份与安全检查清单。

## 0. 准备构建产物

后端可执行 jar 与前端源文件需就绪：

```bash
# 后端（IDEA 自带 Maven；也可用你自己的 mvn）
MVN="/e/IDEA/IntelliJ IDEA Community Edition 2025.2.6.2/plugins/maven/lib/maven3/bin/mvn"
cd backend && "$MVN" -s "../.mvn/settings.xml" -q -DskipTests clean package
# 产物：backend/target/study-room-security-1.0.0.jar

# 前端（Docker 方式会在镜像里自动 build，无需本地 build）
cd frontend && npm ci && npm run build    # 产物：frontend/dist
```

服务器上只需：`backend/`、`frontend/`、`docs/init.sql`、`deploy/`。

---

## 一、Docker Compose 部署（推荐）

适用：一台 Linux 云服务器（Ubuntu 22.04，2C2G 起步）。

### 1. 服务器准备

- 安全组/防火墙：只放行 `22`、`80`（或自定义 `WEB_PORT`）、`443`；**不要**对公网开放 `3306`、`8080`。
- 安装 Docker（官方一键脚本）：

```bash
curl -fsSL https://get.docker.com | sh
systemctl enable --now docker
```

### 2. 上传代码

把项目目录上传到服务器（`scp` / `rsync` / git），确保 `backend/target/study-room-security-1.0.0.jar` 存在。

### 3. 配置环境变量

```bash
cd deploy
cp .env.example .env
sed -i "s|^DB_PASSWORD=.*|DB_PASSWORD=$(openssl rand -hex 16)|" .env
sed -i "s|^JWT_SECRET=.*|JWT_SECRET=$(openssl rand -hex 32)|" .env
```

### 4. 启动

```bash
docker compose up -d --build
docker compose ps
```

访问 `http://<服务器IP>`（若改了 `WEB_PORT`，用 `http://<服务器IP>:<WEB_PORT>`）。

- 首次启动 MySQL 会自动执行 `docs/init.sql` 建库建表并写入初始数据（仅数据卷为空时执行一次）。
- 重新初始化（**会清空数据**）：`docker compose down -v && docker compose up -d`。

### 5. 查看日志与健康状态

```bash
docker compose logs -f backend
curl http://<服务器IP>/api/health
```

正常返回：

```json
{"status":"UP","database":"UP","service":"study-room-security","time":"..."}
```

> 直接访问 `http://<服务器IP>:8080/` 是后端落地说明页；对外只应暴露 web 的 80/443。

### 6. 默认账号（首次登录后请立刻改密码）

| 账号 | 角色 |
|---|---|
| `admin` | 管理员 |
| `teacher` | 教师 |
| `student` / `student2` | 学生 |
| `demo` | 学生（演示账号） |

初始密码均为 `123456`。登录后到「个人信息 → 修改密码」修改（密码以 BCrypt 哈希入库）。

> 启动时 `DataInitializer` 会把仍为占位值的密码重置为 `123456`，这是首次初始化行为；已用 BCrypt 改过的密码不会被重置。

---

## 二、裸机部署（不用 Docker）

前置：JDK 11、MySQL 8、Nginx。

```bash
# 1) 初始化数据库（仅首次）
mysql -uroot -p < docs/init.sql

# 2) 构建前端静态文件
cd frontend && npm ci && npm run build      # 产出 frontend/dist

# 3) 启动后端
cd backend
export DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=study_room_security DB_USER=root DB_PASSWORD='你的强密码'
export JWT_SECRET="$(openssl rand -hex 32)"
export SERVER_PORT=8080
nohup java -jar target/study-room-security-1.0.0.jar > backend.log 2>&1 &
```

Nginx 配置：把 `frontend/dist` 设为站点根目录，`/api/` 反向代理到 `http://127.0.0.1:8080`（即复用 `frontend/nginx.conf`，把 `backend` 改为 `127.0.0.1`）。

systemd 服务样例（`/etc/systemd/system/study-room.service`）：

```ini
[Unit]
Description=Study Room Security Backend
After=network.target

[Service]
WorkingDirectory=/opt/study-room/backend
Environment=DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=study_room_security DB_USER=root DB_PASSWORD=你的密码 JWT_SECRET=你的密钥
ExecStart=/usr/bin/java -Xms256m -Xmx512m -jar /opt/study-room/backend/target/study-room-security-1.0.0.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

```bash
systemctl daemon-reload && systemctl enable --now study-room
```

---

## 三、域名、HTTPS 与备案（中国大陆服务器）

1. 域名解析一条 A 记录指向服务器公网 IP。
2. **个人 ICP 备案**：在云厂商备案系统提交（需域名实名、服务器为国内），免费，约 1–20 个工作日；备案通过前域名访问通常会被拦截（可用 IP 先内测）。
3. 网站上线后 30 日内完成**公安联网备案**。
4. HTTPS（二选一）：
   - 云厂商免费 SSL 证书 → Nginx 加 `listen 443 ssl` 配置；
   - 或用 Caddy 自动证书，一行 `reverse_proxy 127.0.0.1:80` 即可。

> 注意：个人备案网站不得涉及经营性内容；如要在线收费，需企业主体及 ICP 许可证。详见项目讨论结论。

---

## 四、数据备份与恢复

```bash
# 备份
docker compose exec -T mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" study_room_security' > backup-$(date +%F).sql

# 恢复
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" study_room_security' < backup-2026-12-24.sql
```

建议 crontab 每天凌晨备份并保留 7 天。

---

## 五、发布前安全检查清单

- [ ] 改掉 `.env` 的 `DB_PASSWORD`、`JWT_SECRET`（不要用示例值）
- [ ] 修改 `admin` / `teacher` / `student` 的默认密码
- [ ] 安全组只开 `22 / 80 / 443`，`3306 / 8080` 不暴露公网
- [ ] 启用 HTTPS
- [ ] 内测/公开阶段按需限制自助注册
- [ ] 清理测试数据与无用文件
- [ ] 配置数据库定时备份

---

## 六、零成本上线：免费托管平台（Render + 云 MySQL）

适合演示、答辩、小规模内测，0 元。**前端已构建并内嵌进后端 jar**（`backend/src/main/resources/static`），后端一个进程同时提供页面与 `/api/**` 接口，所以只需部署一个服务、一个地址。

> 代码仓库已托管在 Gitee：<https://gitee.com/Ymrrrrrr/study-room-security>（公开仓库，Render 可直接拉取）。

### 1. 准备好三样东西（都在浏览器/本机完成）

1. **Gitee 仓库**：已推送（`.gitignore` 已排除 node_modules、target、日志；`backend/src/main/resources/static` 是构建产物，需要随仓库提交）
2. **免费云 MySQL**：TiDB Cloud Starter（原 Serverless，免费 5GB，MySQL 协议）或 Aiven MySQL 免费档，创建后记下 host、port（TiDB 为 4000）、用户名、密码
3. **初始化数据库**：把 `docs/init.sql` 导入云数据库（TiDB Cloud 控制台 SQL Editor 粘贴执行，或用 mysql 客户端 `mysql -h <host> -P <port> -u <user> -p < docs/init.sql`）

### 2. 在 Render 部署

1. 注册/登录 Render（可用 GitHub 账号）→ New → **Public Git repository**，粘贴 `https://gitee.com/Ymrrrrrr/study-room-security` → Create（若提示识别到 `render.yaml`，按 Blueprint 填写即可）
2. 按提示填写环境变量（标了 `sync: false` 的几项）：

| 变量 | 说明 | 示例 |
|---|---|---|
| `DB_HOST` | 云 MySQL 地址 | `gateway01.ap-southeast-1.prod.aws.tidbcloud.com` |
| `DB_PORT` | 端口 | `4000` |
| `DB_NAME` | 库名 | `study_room_security` |
| `DB_USER` | 用户名（TiDB 形如 `xxxx.root`） | `abcd1234.root` |
| `DB_PASSWORD` | 数据库密码 | （控制台生成的密码） |
| `DB_PARAMS` | JDBC 连接参数（云上需 TLS） | `useSSL=true&sslMode=REQUIRED` |
| `JWT_SECRET` | 已自动随机生成 | — |

3. 部署完成后访问 `https://<服务名>.onrender.com`；打开 `/api/health` 返回 `"status":"UP"` 即部署成功。

### 3. 备选平台：Zeabur

New Project → 连接 Git 仓库（Gitee/GitHub 均可，或直接用公开仓库地址）→ 选 Docker 方式，Root Directory 填 `backend`，环境变量同上。其他支持 Docker 的平台（Koyeb 等）配置相同。

### 4. 注意事项

- **免费实例会休眠**：约 15 分钟无访问后休眠，再次打开需等 30 秒左右冷启动，之后正常。
- **端口不用配**：应用读取平台自动注入的 `PORT`（`application.yml` 中 `${SERVER_PORT:${PORT:8080}}`）。
- **单端口**：Spring Boot 同时提供 `/` 页面与 `/api/**` 接口；`/login`、`/dashboard` 等前端路由已做回退（`SpaController`）。
- **上线后立刻改密码**：用 `admin/123456` 登录 → 个人信息 → 修改密码；不要把管理员密码告诉测试者。
- 仅用于演示/内测；若面向全校长期使用，按上文云服务器 + 备案方式部署。
