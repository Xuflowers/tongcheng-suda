# 后端采用 Spring Boot 3.2 + MyBatis XML + Spring MVC 注解，前端为独立 Vue3 单页应用

课程考核要求同时体现 MyBatis、Spring、Spring MVC、Spring Boot 与 Maven 的使用能力。我们选择 Spring Boot 3.2 作为运行主干，持久层用 MyBatis 的 XML mapper 编写（而非注解或 MyBatis-Plus），Web 层用 Spring MVC 注解式控制器对外提供纯 REST 接口，前端单独为 Vue3 + Vite + Element Plus 工程，按角色渲染寄件人端、骑手端、管理后台三套路由。

选 XML mapper 是因为考核报告明确要求展示"持久层核心代码"与动态 SQL，注解与 MyBatis-Plus 会把这些实现藏进框架，答辩时讲不出所以然。选前后端分离而非 Thymeleaf，是因为报告需要一整节"接口设计"（接口名/URL/方法/参数/返回值），REST 接口天然就是这张表。

**Considered Options**：传统 SSM（Spring XML 配置 + SpringMVC）、Spring Boot + MyBatis-Plus、Thymeleaf 服务端渲染。传统 SSM 配置量大且与课程已讲授的 Spring Boot 路径重复；MyBatis-Plus 与 Thymeleaf 的取舍理由同上。

**Consequences**：Maven 必须锁定 JDK 21 —— 本机 Maven 默认运行在 JDK 23 上，而 Spring Boot 3.2 不保证在该版本上可用。
