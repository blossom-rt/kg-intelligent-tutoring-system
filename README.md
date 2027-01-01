# 知径 — 面向课程教学的智能导学系统

基于知识图谱（DAG）的智能导学系统，面向学生、教师与管理员三类角色，实现「知识组织 → 拓扑路径生成 → 节点学习与刷题 → 测评反馈 → 学情分析与 AI 诊断」的完整教学闭环。

## 界面预览

![学生端 3D 知识图谱](docs/assets/kg-3d-graph.jpg)
*学生端 3D 知识图谱（Three.js + OrbitControls）：支持拖拽旋转与滚轮缩放、按课程与章节筛选；节点颜色与尺寸区分难度等级，透明度区分已掌握/路径中/未学习状态，连线呈现前置依赖关系。*

![个性化学习路径详情](docs/assets/learning-path.jpg)
*拓扑排序生成的个性化学习路径：按章节分组展示前置知识点与完成进度，支持逐节点解锁及一键导出 PNG 思维导图。*

![教师端班级学情统计](docs/assets/teacher-analysis.jpg)
*教师端班级学情统计（ECharts 6）：汇总班级掌握度分布、知识点平均正确率排行与薄弱知识点榜单，支撑精准教学干预。*

<details>
<summary>查看更多角色界面（学生首页、教师图谱编辑、管理员后台）</summary>

![学生首页仪表盘](docs/assets/student-home.jpg)
*学生首页仪表盘：展示快捷续学进度条、学情概览指标、薄弱知识点提示与常用入口。*

![教师端知识图谱编辑](docs/assets/teacher-graph-edit.jpg)
*教师端知识图谱编辑（D3.js）：支持浏览/编辑模式切换，可视化维护知识点前置依赖边并校验环依赖。*

![管理员运维后台](docs/assets/admin-home.jpg)
*管理员后台总览：集中展示平台用户、角色、公告与操作审计日志统计，并提供快速运维入口。*

</details>

## 系统架构

![知径六层技术架构图](docs/assets/tech-architecture.png)
*六层前后端分离架构：覆盖访问层、Vue 3 前端与可视化层、三端功能模块层、核心业务服务层、Spring Boot 3.5 中间件层以及 MySQL 8.0 / Docker / DeepSeek 外部服务层。*

## 技术栈

| 层级 | 核心技术与版本 |
|------|----------------|
| 后端框架 | Java 21 + Spring Boot 3.5.16 + MyBatis-Plus 3.5.5 |
| 数据库 | MySQL 8.0.46（22 张关系表）+ HikariCP 连接池 |
| 安全与审计 | JWT（jjwt 0.11.5）+ MD5 密码加密 + Spring AOP 操作日志 |
| 前端框架 | Vue 3.5 + Vite 8 + Pinia 3 + Vue Router 5 + Element Plus 2.14 |
| 数据可视化 | Three.js（3D 知识图谱）、D3.js（教师端图谱编辑）、ECharts 6（学情分析） |
| AI 与邮件 | DeepSeek API（`deepseek-chat`）+ Spring Mail（SMTP 验证码） |
| 容器部署 | Docker Compose 多阶段构建 |

## 功能总览

### 学生端

| 功能 | 说明 |
|------|------|
| 3D 知识图谱 | Three.js 交互式 3D 图谱，支持按课程/章节筛选，颜色与尺寸编码难度、透明度编码掌握状态 |
| 学习路径 | 基于前置依赖 DAG 拓扑排序自动生成，按章节分组展示进度并支持逐节点解锁 |
| 知识点学习 | 图文学习 + 前置知识回顾卡片 + AI 划重点 + AI 答疑 + 配套练习 |
| 在线练习 | 支持单选、多选、判断三种题型，逐题作答并即时判分 |
| 在线测评 | 计时作答、自动判分，调用 DeepSeek AI 生成学情诊断报告 |
| 错题本与收藏夹 | 自动收录错题并支持 AI 错题讲解与重做；收藏重点知识点 |
| 跨学科主题 | 多学科知识融合主题探究，自动生成跨学科学习路径 |
| 思维导图导出 | 将学习路径导出为 PNG 树形图 |
| 个性化推荐 | 基于学习记录提供关联课程与知识点推荐 |

### 教师端

| 功能 | 说明 |
|------|------|
| 课程与章节管理 | 维护课程信息，支持章节增删改查、拖拽排序与教学目标配置 |
| 知识点管理 | 课程 → 章节 → 知识点三级级联管理，配置学习资料与难度等级 |
| 图谱编辑 | 基于 D3.js 可视化维护知识点依赖关系，自动校验有向无环图约束 |
| 题库与测评管理 | 题目增删改查、创建测评并智能选题覆盖知识点 |
| 跨学科主题管理 | 发布跨学科探究主题并关联多学科知识点 |
| 学情分析与督导 | ECharts 展示班级掌握度分布、知识点正确率、薄弱点诊断及学生路径完成进度 |

### 管理员端

| 功能 | 说明 |
|------|------|
| 用户与角色管理 | 基于 RBAC 管理学生/教师账号状态与系统角色 |
| 课程与公告管理 | 全平台课程维护，发布、编辑和管理系统公告 |
| 操作日志审计 | 基于 Spring AOP 记录全模块关键操作日志并支持筛选追溯 |
| AI 调用监控 | 查看 DeepSeek AI 接口调用明细、场景与状态 |

## 数据库结构（22 张表）

| 分类 | 表名 | 说明 |
|------|------|------|
| 用户体系 | `sys_role` | 系统角色 |
| | `sys_user` | 用户账号 |
| | `sys_email_code` | 邮箱验证码 |
| 知识图谱 | `course` | 课程 |
| | `chapter` | 章节（支持排序） |
| | `knowledge_node` | 知识点（关联章节与难度） |
| | `learning_resource` | 知识点学习资源 |
| | `knowledge_edge` | 前置依赖有向边 |
| | `user_favorite` | 用户收藏 |
| 学习与练习 | `question` | 习题库（`single` / `multi` / `judge`） |
| | `study_record` | 学习与掌握度记录 |
| | `study_path` | 学习路径主表 |
| | `path_detail` | 学习路径节点明细 |
| 测评与错题 | `exam` | 测评定义 |
| | `exam_question` | 测评与题目关联 |
| | `exam_record` | 测评作答记录与 AI 诊断 |
| | `wrong_question` | 错题本 |
| 跨学科 | `cross_subject_theme` | 跨学科主题 |
| | `cross_theme_node` | 主题与知识点关联 |
| 系统运维 | `sys_notice` | 系统公告 |
| | `sys_oper_log` | AOP 操作审计日志 |
| | `ai_call_log` | AI 调用记录日志 |

演示数据初始化后包含 9 门课程、56 个知识点、55 条依赖边（含跨学科支撑边）、3 个跨学科主题、3 份测评及 18 个测试账号，详细建库与迁移说明见 [`db/README.md`](db/README.md)。

## 快速启动

### 方式一：本地开发启动

1. 初始化数据库（详见 [`db/README.md`](db/README.md)）：

```bash
mysql -u root -p < db/init_full.sql
```

2. 配置并启动后端（Java 21 + Spring Boot，默认端口 `8080`）：

公共非密钥配置位于仓库追踪的 `kg-tutoring-backend/src/main/resources/application.properties`，启动时会自动导入同目录被忽略的 `application-local.properties`（旧环境请先将原有的本地 `application.properties` 重命名为 `application-local.properties` 再执行 `git pull`）：

```bash
cd kg-tutoring-backend
cp src/main/resources/application-template.properties src/main/resources/application-local.properties
# 在 application-local.properties 中填写 spring.datasource.password、jwt.secret（必填）以及可选的 deepseek.api.key 与邮箱授权码
./mvnw spring-boot:run
```

生成 `jwt.secret`（解码后至少 32 字节的 Base64 字符串）：

```bash
# Linux / macOS
openssl rand -base64 48
```

```powershell
# Windows PowerShell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
```

3. 启动前端（Node.js 22+，默认访问 `http://localhost:5173`）：

```bash
cd kg-tutoring-frontend
npm install
npm run dev
```

### 方式二：Docker Compose 一键部署

1. 复制环境变量模板并填写密钥（`.env` 已被 `.gitignore` 排除，切勿提交）：

```bash
cp .env.example .env
# 必填：MYSQL_ROOT_PASSWORD（随机密码）与 JWT_SECRET（生成命令同上）
# 可选：DEEPSEEK_API_KEY（留空走本地兜底模板）、SPRING_MAIL_USERNAME / SPRING_MAIL_PASSWORD（留空不影响启动，发验证码时返回未配置提示）
```

2. 启动服务：

```bash
docker compose up -d --build
```

启动后访问 `http://localhost`（MySQL 映射至宿主机 `3307`，后端 `8080`，前端 Nginx `80`）。

3. 已有 `mysql_data` 老数据卷更换密码（二选一）：

- **清空重建（仅限本地开发，按 `db/` 脚本重新初始化数据）**：

```bash
docker compose down -v
docker compose up -d --build
```

- **保留已有数据（先在容器内改密，再同步 `.env` 与本地 `application-local.properties`）**：

```bash
docker compose exec mysql mysql -uroot -p<旧密码> -e "ALTER USER 'root'@'%' IDENTIFIED BY '<新密码>'; ALTER USER 'root'@'localhost' IDENTIFIED BY '<新密码>'; FLUSH PRIVILEGES;"
docker compose up -d --build
```

## 项目结构

```text
kg-tutoring-backend/         Spring Boot 3.5 后端
  src/main/java/com/cupk/
    controller/              REST 控制器
    service/                 业务逻辑与拓扑路径服务
    mapper/                  MyBatis-Plus Mapper
    pojo/                    数据库实体
    ai/                      DeepSeek AI 服务封装
    config/                  JWT 鉴权、跨域与安全配置
    aspect/                  AOP 操作审计切面

kg-tutoring-frontend/        Vue 3.5 前端
  src/views/student/         学生端页面（含 Three.js 3D 图谱）
  src/views/teacher/         教师端页面（含 D3 图谱编辑与 ECharts 学情分析）
  src/views/admin/           管理员端页面
  src/api/                   Axios API 封装
  src/router/                路由与角色权限守卫

db/                          数据库建表、种子数据与迁移脚本
docs/                        接口文档、架构图与界面资源
```

## 测试账号

| 账号 | 密码 | 角色 |
|------|------|------|
| `student` | `123456` | 学生 |
| `teacher` | `123456` | 教师 |
| `admin` | `admin123` | 管理员 |

更多演示教师和学生账号（`teacher_math`、`teacher_science`、`teacher_it`、`student01`–`student12`）见 [`db/README.md`](db/README.md)。

## 用户流程

学生：注册登录 → 浏览 3D 知识图谱 → 选择目标知识点 → 拓扑生成学习路径 → 逐节点学习与刷题 → 参加在线测评 → 查看 AI 诊断报告 → 错题本巩固

教师：维护课程与章节 → 配置知识点与依赖边 → 管理题库 → 组卷发布测评 → 查看班级学情分析 → 督导学生学习路径

管理员：管理用户账号与角色权限 → 维护全平台课程 → 发布系统公告 → 审计操作日志与 AI 调用记录

## 文档索引

| 文档 | 用途 |
|------|------|
| [接口文档](docs/api.md) | 后端 REST 接口明细 |
| [数据库说明](db/README.md) | 初始化、迁移、重置与数据统计 |
| [开发与维护指南](docs/开发与维护指南.md) | 环境配置、前后端联调与排错 |

## 致谢

此项目由 [sjh](https://github.com/blossom-rt)、[sxy](https://github.com/Shixianyi831)、[ls](https://github.com/hahedaftyudu-ly) 倾尽十天心血制作，谨在此纪念我们能在 20 岁的年纪仍在努力。  
革命尚未成功，同志仍需努力。这一杯，敬自由! 🍻
