# 360 智慧生活去广告 · 发布手册

本文件是**手工发布**的完整操作手册。按顺序做即可，每步都写了校验方法。

---

## 0. 已经准备好的东西

| 项目 | 位置 / 值 |
|---|---|
| 模块包名（Application ID） | `io.github.includewins0ck2.noads360` |
| 版本 | versionCode `1` / versionName `1.0` |
| 发布 APK（已签名） | `dist/io.github.includewins0ck2.noads360-1.0.apk` |
| 签名密钥 | `keystore/noads360-release.jks`（口令见 `keystore.properties`） |
| 证书 SHA-256 | `0ee874c47415aebccc4b42d115f78344152d3f1afe33fc7d2dd4588a4abbd089` |
| APK SHA-256 | 见 `dist/` 目录，或重新执行出包脚本查看 |
| Release tag | `1-1.0`（规则：`<versionCode>-<versionName>`） |
| 一键出包脚本 | `tools/build-release.sh` |

> ⚠️ **先做一件事**：把 `keystore/noads360-release.jks` 和 `keystore.properties` 复制到网盘 / 私密位置备份。
> 这个密钥一旦丢失，已发布的模块**永远无法再更新**（签名不一致，LSPosed 会拒绝覆盖安装）。

---

## 1. 官方要求速览（来自 Xposed-Modules-Repo/submission）

| 要求 | 说明 |
|---|---|
| 提交方式 | 在 [Xposed-Modules-Repo/submission](https://github.com/Xposed-Modules-Repo/submission/issues) 开 issue，标题 `[submission] <包名>` |
| 受理后 | 机器人自动创建同名仓库，并邀请你成为 maintainer |
| 包名 | 自有域名（需配 DNS TXT 验证）或用 `io.github.<GitHub用户名>` 前缀 —— **本项目已合规** |
| 仓库内容 | 只放 `SUMMARY` 和 `README.md`，**不要上传源码** |
| Release 标题 | = versionName（本版 `1.0`） |
| Release 正文 | = 更新日志（changelog） |
| Release Tag | = `<versionCode>-<versionName>`（本版 `1-1.0`） |
| 附件 | 必须上传签名的 APK |
| 仓库主页 | 填支持链接（建议填你的 issue 页面） |
| 上线时间 | 提交后 3 个工作日内构建完成才会显示 |

---

## 2. 第 1 步：本地出包（已做过，重出时用）

```bash
cd /e/xposed/360/NoAds360
bash tools/build-release.sh includewins0ck2 1 1.0
```

脚本会：设置包名 → `clean` → `assembleRelease` → 用发布密钥签名 → 校验签名 → 输出到 `dist/` 并打印 SHA-256。

**发新版本时**（重要）：`versionCode` 必须递增，例如 1.1 版用 `bash tools/build-release.sh includewins0ck2 2 1.1`，tag 则为 `2-1.1`。

---

## 3. 第 2 步：建源码仓库 ✅ 已完成

LSPosed 仓库只放介绍，**源码放你自己的 GitHub 仓库**，两个好处：站点能显示 Source 链接；用户能提 issue 反馈。

> **状态：已完成（2026-11-30）**
> 仓库地址：<https://github.com/includewins0ck2/NoAds360>（public，27 个文件，默认分支 `main`，首个提交 `41affff`）
> 已确认远程无 `keystore/`、`keystore.properties`、`dist/`、`build/`、任何 `.jks` 或 `.apk`。

后续更新源码时，在同一目录执行：

```bash
cd /e/xposed/360/NoAds360
git status                 # 确认 keystore/、keystore.properties、dist/ 未出现
git add -A
git commit -m "说明这次改了什么"
git push
```

首次从零建仓库的做法（备查）：

```bash
git init
git add .
git status                 # 必须确认密钥文件不在列表里
git commit -m "NoAds360 v1.0: 360智慧生活去广告模块"
git branch -M main
git remote add origin https://github.com/includewins0ck2/NoAds360.git
git push -u origin main
```

推送前**必须**确认 `.gitignore` 生效：`keystore/`、`keystore.properties`、`dist/`、`build/` 都不应出现在 `git status` 里。
（密钥泄露 = 任何人都能伪造你的模块更新包。）

---

## 4. 第 3 步：提交申请 issue ✅ 已完成

> **状态：已完成（2026-11-30）**
> Issue：<https://github.com/Xposed-Modules-Repo/submission/issues/2862>（机器人已处理并自动关闭）
> 机器人约 20 秒建好仓库 `Xposed-Modules-Repo/io.github.includewins0ck2.noads360`，maintain 邀请已接受。

打开 <https://github.com/Xposed-Modules-Repo/submission/issues/new>，按 `publish/ISSUE.md` 填写：

- **标题**：`[submission] io.github.includewins0ck2.noads360`
- **正文**：直接复制 `publish/ISSUE.md` 的内容块

提交后等机器人回复（通常几分钟到一天），它会：
1. 创建仓库 `Xposed-Modules-Repo/io.github.includewins0ck2.noads360`
2. 给你发 collaborator 邀请

**记得去 GitHub 通知或邮箱里点「接受邀请」**，否则你无法往仓库里发 Release。

---

## 5. 第 4 步：初始化仓库 ✅ 已完成

> **状态：已完成（2026-11-30）**
> 仓库 <https://github.com/Xposed-Modules-Repo/io.github.includewins0ck2.noads360>
> 已有：描述 `360智慧生活去广告`、Homepage 指向源码 issues、`SUMMARY`、`README.md`。

进入新仓库，做三件事：

1. **Description**（右上角 About 齿轮）填模块名：`360智慧生活去广告`
2. **Homepage** 填支持链接：`https://github.com/includewins0ck2/NoAds360/issues`
3. 添加两个文件（内容已备好，直接复制粘贴）：
   - `SUMMARY` ← `publish/SUMMARY`（一行简介，显示在站点首页）
   - `README.md` ← `publish/repo-README.md`（完整介绍，显示在模块详情页）

> 官方说明：仓库描述**无法用 API 修改**，只能网页上手动改。这一步别漏，否则站点条目信息不全可能不展示。

---

## 6. 第 5 步：发 Release ✅ 已完成

> **状态：已完成（2026-11-30）**
> <https://github.com/Xposed-Modules-Repo/io.github.includewins0ck2.noads360/releases/tag/1-1.0>
> tag `1-1.0`、title `1.0`、附件 `io.github.includewins0ck2.noads360-1.0.apk`（655,658 字节）。
> 源码仓库也有同名同版本的 Release，方便直接下载。

在该仓库 → Releases → **Draft a new release**：

| 字段 | 填什么 |
|---|---|
| Choose a tag | 输入 `1-1.0` → 点「Create new tag on publish」 |
| Release title | `1.0` |
| Describe | 复制 `publish/CHANGELOG-1.0.md` |
| Attach binaries | 上传 `dist/io.github.includewins0ck2.noads360-1.0.apk` |
| Pre-release | 不勾 |

点 **Publish release**。

**关键规则**（官方明确说明）：
- tag 必须与 APK **在同一次 Release 里**提交，机器人靠这个自动同步版本号
- 如果你想换 APK，**不要只替换附件**——机器人监听不到附件变更，必须删掉整个 Release 重发一次

---

## 7. 第 6 步：等待上线与自检

- 站点每 3 个工作日构建一次，之后访问检查：
  `https://modules.lsposed.org/module/io.github.includewins0ck2.noads360/`
- 自检项：
  - [ ] 标题、简介、图标显示正常（图标取的是 APK 内的应用图标）
  - [ ] 版本号显示为 `1-1.0`
  - [ ] 下载链接可正常下载 APK
  - [ ] Source 链接指向你的源码仓库

---

## 8. 后续版本更新流程

1. 改代码 → 递增 `versionCode` 与 `versionName`
2. `bash tools/build-release.sh includewins0ck2 <新VC> <新VN>`
3. 在 LSPosed 仓库发新 Release：tag = `<新VC>-<新VN>`，标题 = 新 versionName，正文 = 更新日志，附件 = 新 APK
4. 无需重新提交 issue

---

## 9. 常见被卡住的点

| 现象 | 原因 / 处理 |
|---|---|
| 站点一直不显示 | 仓库缺 `SUMMARY` 或 `README.md`；或 Release 没带 APK；或还没到 3 个工作日 |
| 版本号不更新 | 只换了 Release 附件，没重发 Release；或 tag 格式不是 `<VC>-<VN>` |
| 提交被拒 | 包名不符规则（本项目已用 `io.github.*`，正常不会被拒） |
| 无法推送 Release | 没接受 collaborator 邀请 |
| 用户装不上更新 | 签名变了。**发布密钥必须始终是同一个** `keystore/noads360-release.jks` |

---

## 10. 本机从旧包迁移（可选）

旧版本用的是 `com.db.noads360`（debug 签名），新发布包是 `io.github.includewins0ck2.noads360`（发布签名），两者是**两个不同的应用**，会同时出现在 LSPosed 模块列表里。

想统一到发布版的话：

1. 手机上安装 `dist/io.github.includewins0ck2.noads360-1.0.apk`
2. LSPosed → 模块 → 启用新模块 → 作用域只勾 `360智慧生活`
3. 卸载旧的「360智慧生活去广告」（`com.db.noads360`）
4. 重启目标 App（或重启手机）后验证广告是否仍然消失

> 卸载旧模块会清掉它在 LSPosed 里的配置，所以务必**先启用新模块再卸载旧的**，中间不会出现防护空档。

---

## 11. 合规与安全提醒

- 本模块只针对 `com.qihoo.smart`（360智慧生活）一个应用，不做任何通用破解、不修改会员权益、不涉及付费内容。
- 不要在任何地方公开 `keystore.properties` 与 `keystore/` 目录。
- README 中请保留「免责声明」段落（已写好），避免因用户设备异常被追责。
- 若后续要改包名，等于重新发一个新模块，**不要**在已发布的模块上改包名。
