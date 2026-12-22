# 抢单并发用状态条件更新控制，不引入版本号字段或分布式锁

多个骑手同时抢同一订单时，用一条带状态前置条件的更新语句决定胜负：`UPDATE delivery_order SET rider_id = ?, status = '已接单', accept_time = ? WHERE id = ? AND status = '待接单'`，业务层只看影响行数——为 1 即抢单成功，为 0 则返回"手慢了，订单已被接走"。

订单状态本身就是版本语义，再叠加 `version` 字段等于用两套机制表达同一件事；而 Redis 分布式锁或 `SELECT ... FOR UPDATE` 会把单机单库、低并发的课程项目复杂化，且答辩时需要额外解释锁的失效与超时。

**Considered Options**：订单表加 `version` 乐观锁字段、`SELECT ... FOR UPDATE` 悲观锁、Redis 分布式锁。

**Consequences**：该顺序唯一的失效场景是有人绕过状态直接改库，因此所有订单状态流转都必须走同一套"带前置状态条件"的更新语句。
