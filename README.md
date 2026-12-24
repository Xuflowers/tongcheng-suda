# 同城速送平台

《Java EE 企业级应用开发》期末项目。覆盖寄件人、骑手、平台管理员三类角色，实现"下单 - 接单 - 取件 - 配送 - 签收"全流程线上化管理。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.2 + MyBatis（XML mapper）+ Spring MVC |
| 前端 | Vue 3 + Vite + Element Plus（单工程，按角色三套路由） |
| 数据库 | MySQL 8.0 |
| 构建 | Maven 3.9（后端）、npm（前端） |
| JDK | 21 |

## 目录结构

```
tongcheng-suda/
├── backend/                 # Spring Boot 后端
│   └── src/main/resources/db/schema.sql   # 建表脚本
├── frontend/                # Vue 3 前端（寄件人端 / 骑手端 / 管理后台）
├── docs/
│   ├── adr/                 # 架构决策记录
│   └── report/              # 设计报告
└── GLOSSARY.md              # 项目术语表
```

## 本地启动

1. 执行建表脚本：`mysql -u root -p < backend/src/main/resources/db/schema.sql`
2. 按本机 MySQL 账号修改 `backend/src/main/resources/application.yml` 中的 `username` / `password`
3. 启动后端：`cd backend && mvn spring-boot:run`（需 JDK 21），健康检查：`http://localhost:8080/api/health`
4. 启动前端：`cd frontend && npm install && npm run dev`，访问 `http://localhost:5173`

## 当前进度

- [x] 脚手架（分层结构、统一响应、全局异常、跨域、MyBatis XML 链路、前端三端路由与登录页）
- [x] 账号与登录（注册 / 登录 / 当前用户，JWT 令牌 + 拦截器鉴权，前端登录页与注册页）
- [ ] 地址簿、下单与模拟支付（甲）
- [ ] 骑手审核（甲）
- [ ] 抢单、取件、送达（乙）
- [ ] 计价规则与统计报表（乙）
- [ ] 系统测试与设计报告
