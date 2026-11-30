# NoAds360

针对 **360智慧生活**（`com.qihoo.smart`）的 LSPosed 模块源码仓库，用于清除 App 内的广告与推销内容，不影响设备控制、云录像、实时画面等核心功能。

- 模块包名：`io.github.includewins0ck2.noads360`
- 当前版本：`1.0`（versionCode 1）
- 目标应用：360智慧生活 `com.qihoo.smart` v3.1.5（Android 16 实测）

> 模块发布页（LSPosed 仓库）：<https://github.com/Xposed-Modules-Repo/io.github.includewins0ck2.noads360>
>
> 问题反馈：<https://github.com/includewins0ck2/NoAds360/issues>

## 功能

| 类型 | 处理方式 |
|---|---|
| 开屏广告 | 关断 `QHSplashAd` 全链路（加载 / 判定 / 展示 / 跳过） |
| 信息流 · 插屏 · 激励视频 | 关断 360 聚合广告 SDK 四类管理器全部入口 |
| Flutter 内嵌原生广告位 | `NativeAdViewFactory` 返回空视图，广告位直接消失 |
| 第三方广告落地页 | 86 个广告 Activity 加入黑名单，拉起即退出 |
| 广告计划缓存 | 启动时清理 `ad_data_new_*` 等缓存键，避免旧广告回放 |
| 推销推送 | 按关键词过滤营销通知，设备告警 / 门铃通知保留 |
| 商城 H5 | 拦截有赞等商城页面加载（页面为空白） |

## 适用范围

- 系统：Android 8.0 及以上（minSdk 26）
- 框架：LSPosed / EdXposed（Xposed API 82）
- 作用域：只需勾选「360智慧生活」

## 安装

1. 安装模块 APK（见 Releases 或 LSPosed 模块页）
2. 打开 LSPosed 管理器 → 模块 → 启用「360智慧生活去广告」
3. 进入「作用域」，**只勾选「360智慧生活」**
4. 强制停止目标 App 后重新打开（无需重启整机）

## 目录结构

```
app/                       模块主体
  src/main/java/.../HookMain.java   全部 Hook 逻辑
  src/main/res/                     自适应图标（矢量）
  src/main/assets/xposed_init       模块入口类声明
extra/kernelsu-domain-block/        配套 KernelSU 域名封锁模块（见下）
publish/                            提交 LSPosed 仓库用的文案与流程手册
tools/build-release.sh              一键出发布包（编译 + 签名 + 校验）
keystore/                           签名材料（已在 .gitignore，不随仓库分发）
```

## 从源码构建

需要 JDK 17 与 Android SDK（compileSdk 36）。

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk

./gradlew assembleDebug        # 调试包，包名 com.db.noads360
```

发布包需要签名材料，仓库内不提供：

```bash
bash tools/build-release.sh <github用户名> <versionCode> <versionName>
# 例：bash tools/build-release.sh includewins0ck2 1 1.0
```

签名参数从 `keystore.properties` 读取（该文件与 `keystore/` 均已列入 `.gitignore`）：

```properties
storeFile=keystore/noads360-release.jks
storePassword=******
keyAlias=noads360
keyPassword=******
```

> 签名密钥一旦丢失，将无法再发布可覆盖安装的更新，请务必自行备份。
> 调试包与发布包**包名不同**（`com.db.noads360` / `io.github.includewins0ck2.noads360`），两者可共存。

## 配套：KernelSU 域名封锁模块

360智慧生活的部分运营位（「我的」页横幅、视频详情页套餐横幅、商城弹窗）由 Flutter 侧 `dart:io` 直连 `ad.iot.360.cn` 获取，**不经过 Java 层**，Xposed 无法拦截。

`extra/kernelsu-domain-block/` 提供按 TLS SNI 匹配的 iptables 封锁模块，只对目标 App 的 UID 生效、不影响其他应用，并带守护循环在规则被刷掉后自动补回。

```bash
# 打包成可刷入的 KernelSU 模块
cd extra/kernelsu-domain-block && zip -r ../noads360-block.zip module.prop service.sh
```

需要 root（KernelSU / Magisk）。不想用 root 时，模块本身仍可正常去掉原生广告层。

## 免责声明

本项目仅供个人学习与研究使用，请勿用于商业用途。使用本模块产生的任何后果由使用者自行承担；请在安装前自行评估风险，并遵守目标应用的软件许可协议与当地法律法规。
