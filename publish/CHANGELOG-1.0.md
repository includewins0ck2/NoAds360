首个版本发布。

**功能**

- 关断 360 聚合广告 SDK 的开屏、信息流、插屏、激励视频四类广告全部入口
- 关断业务广告层官方开关（isShowAd / canShowAd / isSkipSplash 等）
- Flutter 内嵌原生广告位（NativeAdViewFactory）返回空视图，广告位不再占位
- 86 个第三方广告落地页 Activity 加入黑名单，拉起即退出
- 启动时清理 Flutter 广告计划缓存（ad_data_new_* / iotAdConfig 等）
- 过滤营销类推送通知，设备告警与门铃通知保留
- 拦截商城 H5 页面加载，避免全屏活动弹窗

**说明**

- 作用域只需勾选 `360智慧生活`（com.qihoo.smart）
- 已测试：360智慧生活 v3.1.5 / Android 16 / LSPosed
- 因 App 为 Flutter 单页架构，底部「商城」tab 的显隐由云端配置下发，无法隐藏；本版本将其内容置为空白
