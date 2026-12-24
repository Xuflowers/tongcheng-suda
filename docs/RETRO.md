# 项目复盘（RETRO）

每合入一个 PR 追加一轮，格式：事实 → 问题 → 改法 → 下轮动作。避免流水账，只记“下次会更好”的部分。

---

## 第 1 轮：脚手架与仓库初始化

**做了什么**：确定技术栈与领域模型（术语表 + 6 份 ADR）→ 建 Spring Boot 3.2 后端分层骨架与 Vue3 三端路由骨架 → 建库建表 → 建 GitHub 公开仓库 → 任务分配表（PR #1）。

**问题与改法**

| 现象 | 根因 | 改法 |
| --- | --- | --- |
| `gh auth login --web` 的一次性验证码两次被 GitHub 判为 not_found | 授权码有效期短（约 15 分钟），其间在排查浏览器自动化，码已过期 | 拿到码后先完成浏览器输入再排查其它问题；失效就立刻重新生成，不要复用 |
| 验证码输入页 8 个分格框逐格 type 失败（焦点跳格） | 分段输入控件在每输入 1 字符后转移焦点 | 直接向第一格粘贴整串（Ctrl+V），一次成功 |
| `gh pr create --reviewer shangfendaji` 不报错但评审人没加上 | 评审人只能从仓库协作者中选，当时对方未接受邀请 | 先看 `gh api repos/../collaborators`，邀请被接受后再补 `gh pr edit --add-reviewer` |
| `gh pr merge --delete-branch` 合并成功但分支未删 | 合并已经生效，删分支这步被本地沙箱权限拦截 | 合并与清理拆开执行，清理失败单独补 `git push origin --delete` + `git branch -D` |

**下轮动作**：合并类操作拆成“合并”和“清理”两步，各自校验结果。

---

## 第 2 轮：账号认证（PR #2）

**做了什么**：JWT 签发/解析、拦截器与 `UserContext`、注册（寄件人/骑手）、登录、当前用户、BCrypt 加密、前端登录页与注册页。10 条接口用例本地实测通过。

**问题与改法**

| 现象 | 根因 | 改法 |
| --- | --- | --- |
| `mvn compile` 首次失败，提示无法解析 `maven.aliyun.com` | 依赖下载时 DNS 瞬时失败，非代码问题 | 先 `mvn dependency:resolve` 重试一次即可，不要急着改 pom |
| PowerShell 5 执行带中文注释的 `.ps1` 报 `Unexpected token '}'` | 脚本文件为 UTF-8 无 BOM，PS5 按 GBK 解析导致引号错位 | 测试脚本一律纯 ASCII，或显式写出 UTF-8 BOM |
| 控制台中文返回乱码，但接口实际正确 | PS5 控制台编码与响应 UTF-8 不一致 | 以“code 字段 + 关键英文值”做断言，不靠肉眼看中文 |
| 先查后插的注册逻辑存在并发窗口 | 无锁校验，两个请求可能同时通过 | 保留 `uk_phone` 唯一索引兜底，并加 `DuplicateKeyException` 处理返回 400 |

**流程问题（本轮最大缺口）**：直接从一句话开工，没有 issue、没有关联票号，结束后也没有复盘。→ 已补建 13 张 issue（#3~#15）并新增 [SPEC.md](./SPEC.md)。

**下轮动作**：每个功能严格按 `issue → feature/issue-<n>-<slug> → 实现 → PR(Closes #n) → 评审 → 合并 → 本轮追加`。

---

## 第 3 轮：SPEC 与流程补齐（PR #16）

**做了什么**：新建 [SPEC.md](./SPEC.md)（12 功能验收标准 + 32 接口契约）、新建本文、补建 13 张 issue（#3~#15）并指派到人，README 增加协作流程。

**犯的错**

| 现象 | 根因 | 改法 |
| --- | --- | --- |
| 文档 PR #16 夹带了 26 个认证代码文件，PR #2 因此变成空差异并被关闭 | 切 `docs/spec-and-retro` 时人在 `feature/auth` 分支上，基线错误，把未合入的功能提交也带走了 | **切分支前必须显式回到 main 并 pull**：`git checkout main && git pull && git checkout -b <type>/<slug>`，切完用 `git log --oneline main..HEAD` 确认只含本次提交 |

**教训**：PR 标题写的范围和实际 diff 必须一致。合入前检查 `gh pr view --json changedFiles` 与文件清单，发现夹带立即改基线重开，而不是合并后再补救。

**下轮动作**：每个 PR 合入前执行一次“范围自检”：分支起点是否为 main、diff 文件是否都属于本票、PR 描述是否 `Closes #<n>`。

---

## 第 4 轮：地址簿（#4 / PR #18）

**做了什么**：`AddressBook` 实体与 Mapper（含动态 SQL 更新）、`AddressService` 三个不变量（仅本人可操作 / 最多一个默认 / 首个地址自动默认）、5 个接口、前端地址簿页与路由。

**问题与改法**

| 现象 | 根因 | 改法 |
| --- | --- | --- |
| 测试脚本里 `defaultCount` 输出为空，但接口返回 200 | PowerShell 把单元素结果与数组混用，`.Count` 拿不到值 | 断言以数据库为准（`SELECT is_default` 复核），脚本只用 `code` + 明确字段做判定 |
| 编辑默认地址时把开关关掉，会出现"一个默认地址都没有" | 更新接口按传入值覆盖 `is_default`，未做"至少保留一个默认"的保护 | 规格已允许零默认（SPEC F02 只要求"至多一个"），前端在关闭默认时给出提示；若后续需要强制保留默认，改服务层即可 |

**下轮动作**：涉及计数的断言统一走数据库复核，避免脚本层的 PowerShell 类型陷阱。

---

## 流程检查表（每个 PR 自检）

- [ ] 有对应 issue，PR 描述含 `Closes #<n>`
- [ ] 分支名 `feature/issue-<n>-<slug>`
- [ ] 提交信息以 `feat:` / `fix:` / `docs:` / `chore:` 开头
- [ ] `mvn compile` 与 `npm run build` 通过
- [ ] 接口用例有结果记录（贴进 PR 描述）
- [ ] 至少 1 人评审（或明确记录“经双方同意跳过评审”）
- [ ] 合并后在本文追加一轮复盘
