# 360智慧生活去广告

针对 **360 智慧生活**（`com.qihoo.smart`）的 LSPosed 模块，把 App 内的广告与推销清理干净，不影响设备控制、云录像、实时画面等核心功能。

- 源码仓库：<https://github.com/includewins0ck2/NoAds360>
- 问题反馈：<https://github.com/includewins0ck2/NoAds360/issues>
- 下载：见本仓库右侧 Releases（首个版本 `1-1.0`）

## 功能

| 类型 | 处理方式 |
|---|---|
| 开屏广告 | 关断 `QHSplashAd` 全链路（加载/判定/展示/跳过） |
| 信息流·插屏·激励视频 | 关断 360 聚合 SDK 四类广告管理器全部入口 |
| Flutter 内嵌原生广告位 | 让 `NativeAdViewFactory` 返回空视图，广告位直接消失 |
| 第三方广告落地页 | 86 个广告 Activity 加入黑名单，拉起即退出 |
| 广告计划缓存 | 启动时清理 `ad_data_new_*` 等缓存键，避免旧广告回放 |
| 推销推送 | 按关键词过滤营销通知，设备告警/门铃通知保留 |
| 商城 H5 | 拦截有赞等商城页面加载（页面为空白） |

## 适用范围

- 系统：Android 8.0 及以上（minSdk 26）
- 框架：LSPosed / EdXposed（Xposed API 82）
- 目标应用：**360智慧生活** `com.qihoo.smart`（作用域只需勾选它）
- 已测试版本：`com.qihoo.smart` v3.1.5（Android 16）

## 安装

1. 安装本模块 APK
2. 打开 LSPosed 管理器 → 模块 → 启用「360智慧生活去广告」
3. 进入「作用域」，**只勾选「360智慧生活」**
4. 强制停止目标 App 后重新打开（或重启手机）

> 只需要重启目标 App 让模块生效，无需重启整机。

## 效果

| 位置 | 处理前 | 处理后 |
|---|---|---|
| 启动 | 偶发开屏广告 | 仅品牌页 |
| 「我的」页 | 云存储横幅 + 2折特惠/安心好价/新品来袭/以旧换新 | 全部消失 |
| 视频详情页 | 云录套餐付费横幅 | 消失 |
| 实时画面 | 云存储升级弹层 | 消失 |
| 商城 tab | 全屏活动弹窗 | 页面空白，无弹窗 |

## 已知限制

本 App 是 Flutter 单页应用，部分内容由 Dart 层直接请求服务端并自绘，Java 层无法介入：

- **底部「商城」tab 本身无法隐藏**：该 tab 的显隐由云端配置每次启动下发（`device_mall_tab.is_show`），改本地缓存会被立即覆盖。模块只能让它点进去是空白页。
- **Flutter 自绘的运营位**（如「我的」页推广条目）依赖数据下发，若某天服务端更换接口域名，可能重新出现。

如果你愿意折腾 root 侧的域名封锁，可参考源码仓库 `extra/kernelsu-domain-block/` 中的 KernelSU 模块脚本（按 TLS SNI 拦截 `ad.iot.360.cn`）。

## 原理简述

1. 逆向 APK 定位到 360 自研聚合广告 SDK（`com.qihoo.sdk.qhadsdk`）与业务广告层（`com.qihoo.main.iotad`）
2. Hook 官方开关方法（`isShowAd` / `canShowAd` / `isSkipSplash` 等）返回「不展示」，而非粗暴切断执行流，避免卡 UI 或崩溃
3. Hook `SharedPreferences` 的 `getAll`，在 Flutter 读取前清理广告缓存与配置
4. 对广告落地页 Activity 做黑名单兜底

## 反馈

- 问题与建议：请到 <https://github.com/includewins0ck2/NoAds360/issues> 提 issue
- 反馈时请附上：App 版本号（设置 → 关于）、LSPosed 版本、复现步骤、截图

## 免责声明

本模块仅用于个人学习与改善使用体验，不修改任何付费权益，不破解会员功能。使用本模块产生的任何后果由使用者自行承担；如 App 更新导致失效，欢迎反馈但修复不保证及时。
