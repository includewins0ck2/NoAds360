# 提交 Issue（直接复制）

打开 <https://github.com/Xposed-Modules-Repo/submission/issues/new>

## 标题

```
[submission] io.github.includewins0ck2.noads360
```

## 正文

```markdown
**模块名称**：360智慧生活去广告

**包名**：io.github.includewins0ck2.noads360

**简介**：
针对 360 智慧生活（com.qihoo.smart）的 LSPosed 模块，去除 App 内各类广告与推销，保留设备控制、云录像、实时画面等核心功能。

**主要功能**：
- 关断开屏广告、信息流、插屏、激励视频（360 自研聚合广告 SDK）
- Flutter 内嵌原生广告位返回空视图
- 86 个第三方广告落地页 Activity 黑名单
- 启动时清理广告计划缓存（ad_data_new_* 等）
- 过滤营销推送，保留设备告警与门铃通知
- 拦截商城 H5 页面加载

**作用域**：只需 com.qihoo.smart

**运行环境**：Android 8.0+ / LSPosed（Xposed API 82），已测试 360智慧生活 v3.1.5（Android 16）

**源码仓库**：https://github.com/includewins0ck2/NoAds360

**支持链接**：https://github.com/includewins0ck2/NoAds360/issues

**其他说明**：
本模块仅移除广告，不修改任何会员/付费权益，不涉及通用破解。首次发布，APK 已用固定密钥签名。
```

## 提交前自检

- [ ] 标题严格是 `[submission] ` + 包名，无多余空格
- [ ] 包名与 APK 内的 `applicationId` 完全一致
- [ ] GitHub 仓库 public（否则 Source 链接打不开）
- [ ] 已把 `keystore/` 备份好
