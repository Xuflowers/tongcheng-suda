# 同城速送平台 需求规格（SPEC）

本文件是开发与验收的唯一依据：所有 issue、分支、PR 都必须引用本文中的功能编号（F01~F12）或接口编号（A01~A32）。
术语以 [GLOSSARY.md](../GLOSSARY.md) 为准，关键取舍见 [docs/adr](./adr/)。

## 1. 范围

- 覆盖：寄件人端、骑手端、管理后台三端，围绕"下单 → 接单 → 取件 → 配送 → 签收"闭环
- 不覆盖：评价评分、钱包/充值/提现/真实退款、第三方地图 API、一单多件与改派、登录图形验证码（见 ADR 0005）

## 2. 角色与权限

| 能力 | 寄件人（任何登录账号） | 骑手（审核通过 + 接单开关开启） | 管理员 |
| --- | --- | --- | --- |
| 下单 / 支付 / 取消自己的订单 | ✅ | ✅ | ❌ |
| 抢单 / 取件 / 送达 | ❌ | ✅ | ❌ |
| 审核骑手、维护计价规则、查看全量订单与统计 | ❌ | ❌ | ✅ |

## 3. 订单状态机

```
待接单 → 已接单 → 配送中 → 已签收
   ↓        ↓
 已取消   待接单（放弃接单，违约 +1）
   ↓
 已关闭（待接单超时 30 分钟，系统关闭）
```

- 状态流转只能通过带前置状态条件的更新语句完成（ADR 0003），禁止直接 SET status
- `已取消` 仅寄件人在待接单阶段可发起；`已关闭` 仅系统定时任务可触发
- 支付状态 `UNPAID / PAID` 与订单状态正交：只有 `PAID + 待接单` 的订单进入抢单池

## 4. 功能清单与验收标准

每项的"完成定义（DoD）"= 接口可调用 + 前端页面可用 + 下方验收标准逐条通过 + 有测试记录。

| 编号 | 功能 | 验收标准 | 负责 |
| --- | --- | --- | --- |
| F01 | 账号认证 | 手机号唯一；密码 BCrypt 存储；未登录访问受保护接口返回 401；骑手注册后 `audit_status=PENDING` | @Xuflowers |
| F02 | 地址簿 | 可增删改查与设默认；同一账号仅一个默认地址；删除默认地址后默认标记清空 | @Xuflowers |
| F03 | 下单 | 下单前可试算；订单号唯一；签收码为 4 位数字；地址与物品信息按下单时快照保存；计价明细（起步价/里程/超重/夜间）随订单落库 | @Xuflowers |
| F04 | 模拟支付 | 全额支付一次生效；重复支付返回既有结果不重复写流水；取消订单写入 `refund_amount` | @Xuflowers |
| F05 | 骑手审核 | 仅管理员可操作；驳回必须填原因；驳回后骑手无法开启接单开关 | @Xuflowers |
| F06 | 寄件人订单视图 | 按状态筛选自己的订单；详情含签收码；仅待接单可取消 | @Xuflowers |
| F07 | 抢单 | 仅展示 `PAID + 待接单`；并发抢单只有一人成功，失败返回 409 文案"手慢了"；未审核或开关关闭的骑手看不到也抢不到 | @shangfendaji |
| F08 | 取件与送达 | 仅接单骑手可操作；取件后状态为配送中；签收码错误不得送达；放弃接单后订单回到待接单且违约 +1 | @shangfendaji |
| F09 | 骑手工作台 | 我的配送/历史订单分页正确；收入 = 已签收订单配送费之和；审核未通过时开关不可开启 | @shangfendaji |
| F10 | 计价规则与算法 | 参数可改且仅对新订单生效；距离 = Haversine 直线距离 × 1.3；试算结果与下单落库金额一致 | @shangfendaji |
| F11 | 订单监控 | 支持按状态/寄件人手机号/骑手/时间范围分页查询；详情显示完整状态轨迹时间 | @shangfendaji |
| F12 | 统计报表 | 当日订单量、完成率（已签收/当日创建）、骑手接单排行、当日配送费总额四项口径固定，且与库内数据一致 | @shangfendaji |

## 5. 接口契约

通用约定：统一前缀 `/api`；响应体 `{code, message, data}`；`code=200` 成功，`400` 参数或业务校验失败，`401` 未登录/令牌失效，`403` 无权限，`409` 并发冲突。除标注"公开"外均需 `Authorization: Bearer <token>`。

### 5.1 账号认证（F01）

| 编号 | 方法 | 路径 | 权限 | 关键入参 | 关键出参 | 主要错误 |
| --- | --- | --- | --- | --- | --- | --- |
| A01 | POST | /auth/register | 公开 | phone, password, nickname? | userId | 400 手机号已注册 / 格式错误 |
| A02 | POST | /auth/register/rider | 公开 | phone, password, realName, idCard, healthCertNo? | userId | 400 手机号已注册 / 身份证格式错误 |
| A03 | POST | /auth/login | 公开 | phone, password | userId, token, role, nickname, auditStatus | 400 手机号或密码错误；403 账号已禁用 |
| A04 | GET | /auth/me | 登录 | 无 | id, phone, nickname, role, auditStatus?, acceptEnabled? | 401 |

### 5.2 地址簿（F02）

| 编号 | 方法 | 路径 | 权限 | 关键入参 | 关键出参 | 主要错误 |
| --- | --- | --- | --- | --- | --- | --- |
| A05 | GET | /addresses | 登录 | 无 | 地址列表 | 401 |
| A06 | POST | /addresses | 登录 | contactName, contactPhone, detailAddress, longitude, latitude, isDefault | 地址 id | 400 经纬度缺失 |
| A07 | PUT | /addresses/{id} | 登录 | 同上 | 无 | 403 非本人地址 |
| A08 | DELETE | /addresses/{id} | 登录 | 无 | 无 | 403 非本人地址 |
| A09 | PUT | /addresses/{id}/default | 登录 | 无 | 无 | 403 非本人地址 |

### 5.3 下单与支付（F03、F04、F06）

| 编号 | 方法 | 路径 | 权限 | 关键入参 | 关键出参 | 主要错误 |
| --- | --- | --- | --- | --- | --- | --- |
| A10 | POST | /orders/quote | 登录 | 取件/送达经纬度, itemWeight | distance, 各段费用, totalFee | 400 经纬度缺失 |
| A11 | POST | /orders | 登录 | 两端地址与联系人, itemType, itemWeight, itemRemark, itemPhoto? | orderId, orderNo, totalFee, signCode | 400 参数校验失败 |
| A12 | GET | /orders/my | 登录 | status?, page, size | 分页列表 | 401 |
| A13 | GET | /orders/{id} | 登录 | 无 | 订单详情（含 signCode、状态时间） | 403 非本人订单 |
| A14 | POST | /orders/{id}/pay | 登录 | 无 | payStatus, payTime | 409 非待支付 / 重复支付 |
| A15 | POST | /orders/{id}/cancel | 登录 | cancelReason? | status=已取消, refundAmount | 409 非待接单不可取消 |

### 5.4 骑手审核（F05）

| 编号 | 方法 | 路径 | 权限 | 关键入参 | 关键出参 | 主要错误 |
| --- | --- | --- | --- | --- | --- | --- |
| A16 | GET | /admin/riders | 管理员 | auditStatus?, keyword?, page, size | 分页列表 | 403 |
| A17 | POST | /admin/riders/{userId}/audit | 管理员 | approved: true/false, remark | 无 | 400 驳回未填原因；409 已审核 |

### 5.5 抢单与配送（F07、F08、F09）

| 编号 | 方法 | 路径 | 权限 | 关键入参 | 关键出参 | 主要错误 |
| --- | --- | --- | --- | --- | --- | --- |
| A18 | GET | /rider/orders/pool | 骑手 | page, size | 待接单列表（不含签收码） | 403 未审核/开关关闭 |
| A19 | POST | /rider/orders/{id}/accept | 骑手 | 无 | status=已接单 | 409 手慢了（已被抢） |
| A20 | POST | /rider/orders/{id}/pickup | 骑手 | 无 | status=配送中, pickupTime | 409 状态不符；403 非本单骑手 |
| A21 | POST | /rider/orders/{id}/sign | 骑手 | signCode | status=已签收, signTime | 400 签收码错误；409 状态不符 |
| A22 | POST | /rider/orders/{id}/abandon | 骑手 | 无 | status=待接单, violationCount+1 | 409 已取件不可放弃 |
| A23 | GET | /rider/orders | 骑手 | status?, page, size | 分页列表 | 403 |
| A24 | GET | /rider/orders/{id} | 骑手 | 无 | 订单详情（含签收码） | 403 非本单骑手 |
| A25 | GET | /rider/income | 骑手 | 无 | 累计配送费, 已完成单数 | 403 |
| A26 | GET | /rider/profile | 骑手 | 无 | 实名信息, auditStatus, acceptEnabled, 违约次数 | 403 |
| A27 | PUT | /rider/accept-switch | 骑手 | enabled: true/false | acceptEnabled | 403 审核未通过 |

### 5.6 计价规则（F10）

| 编号 | 方法 | 路径 | 权限 | 关键入参 | 关键出参 | 主要错误 |
| --- | --- | --- | --- | --- | --- | --- |
| A28 | GET | /admin/pricing | 管理员 | 无 | 起步价/含里程/每公里/免费重量/每公斤/夜间时段与加价 | 403 |
| A29 | PUT | /admin/pricing | 管理员 | 上述参数 | 无 | 400 参数非正数；仅对新订单生效 |

### 5.7 订单监控与统计（F11、F12）

| 编号 | 方法 | 路径 | 权限 | 关键入参 | 关键出参 | 主要错误 |
| --- | --- | --- | --- | --- | --- | --- |
| A30 | GET | /admin/orders | 管理员 | status?, senderPhone?, riderId?, startTime?, endTime?, page, size | 分页列表 | 403 |
| A31 | GET | /admin/orders/{id} | 管理员 | 无 | 详情 + 状态轨迹 | 404 |
| A32 | GET | /admin/stats/overview | 管理员 | 无 | 当日订单量, 完成率, 骑手排行[], 当日配送费总额 | 403 |

## 6. 非功能要求

- 编码：UTF-8；前后端交互 JSON；时间格式 `yyyy-MM-dd HH:mm:ss`（Asia/Shanghai）
- 安全：密码不明文存储、不回传；令牌 12 小时有效；所有归属类接口必须校验"是不是你的订单/地址"
- 一致性：订单状态只允许条件更新；支付表 `order_id` 唯一索引保证幂等
- 数据：演示数据脚本可重复执行（先删后插），至少含管理员 1、寄件人 3、骑手 4（2 通过 / 1 待审 / 1 驳回）、福州地址 10 条、跨状态订单 30 条

## 7. 交付与提交

- 每个功能一个 issue → `feature/issue-<n>-<slug>` 分支 → PR 描述写 `Closes #<n>` → 评审（至少 1 人）→ 合并 → 在 [RETRO.md](./RETRO.md) 追加该轮复盘
- 报告与任务分配表见 `docs/report/`
