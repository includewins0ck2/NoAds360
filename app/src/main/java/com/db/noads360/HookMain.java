package com.db.noads360;

import android.app.Activity;
import android.app.Notification;
import android.content.Context;
import android.os.Bundle;
import android.view.View;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * 360智慧生活（com.qihoo.smart）去广告模块。
 *
 * 广告链路（逆向结论）：
 *   1) 原生聚合层 com.qihoo.sdk.qhadsdk.*   —— 开屏/插屏/激励/信息流，下游对接
 *      穿山甲、优量汇、快手、百度、sigmob、beizi、anythink 等 25+ 家 SDK。
 *   2) 业务层 com.qihoo.main.iotad.*        —— 广告配置、广告位调度、PlatformView 容器。
 *   3) Flutter 层（libapp.so）              —— 自营运营位（弹窗/banner/推广列表），
 *      数据来自 ad.iot.360.cn，纯 Dart 直连，Java 层无法拦截，
 *      只能通过清理 SharedPreferences 广告缓存来压制本地残留。
 */
public class HookMain implements IXposedHookLoadPackage {

    private static final String TAG = "NoAds360";
    private static final String TARGET = "com.qihoo.smart";

    private static final String QH = "com.qihoo.sdk.qhadsdk.";
    private static final String IOT = "com.qihoo.main.iotad.";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET.equals(lpparam.packageName)) return;
        final ClassLoader cl = lpparam.classLoader;
        XposedBridge.log(TAG + " >>> 命中 " + TARGET + "，开始装载 Hook");

        hookAggregateSdk(cl);      // 360 聚合广告 SDK（核心）
        hookIotAdLayer(cl);        // 业务广告层
        hookNativeAdPlatformView(cl); // Flutter 内嵌原生广告容器
        hookAdActivities(cl);      // 第三方广告落地页兜底
        hookSharedPreferences(cl); // 清理 Flutter 广告缓存与配置
        hookNotificationFilter(cl); // 推销推送过滤
        hookMallBlock(cl);         // 屏蔽商城 H5（用户明确不需要）
        hookJavaHttpBlock(cl);     // Java 网络层广告/商城域名阻断

        XposedBridge.log(TAG + " >>> Hook 装载完毕");
    }

    // ================================================================
    // 1. 360 聚合广告 SDK：开屏 / 插屏 / 激励 / 信息流
    // ================================================================
    private void hookAggregateSdk(final ClassLoader cl) {
        // ---------- 开屏 ----------
        closeAll(cl, QH + "splash.QHSplashAd", "loadAdConfig", "开屏-不下发配置");
        closeAll(cl, QH + "splash.QHSplashAd", "showAd", "开屏-展示");
        closeAll(cl, QH + "splash.QHSplashAd", "showAdList", "开屏-列表展示");
        closeAll(cl, QH + "splash.QHSplashAd", "show", "开屏-入口");
        falseAll(cl, QH + "splash.QHSplashAd", "isNeedShow", "开屏-是否需要展示");
        falseAll(cl, QH + "splash.QHSplashAd", "decideShowBusiness", "开屏-商务判定");
        nullAll(cl, QH + "splash.QHSplashAd", "findFirstNeedShow", "开屏-选取广告");
        nullAll(cl, QH + "splash.QHSplashAd", "getShowAdInfo", "开屏-取广告信息");
        closeAll(cl, QH + "splash.BaseSplashAdManager", "show", "开屏-manager 展示");
        nullAll(cl, QH + "splash.BaseSplashAdManager", "createAdLayout", "开屏-不创建广告布局");
        nullAll(cl, QH + "splash.BaseSplashAdManager", "addAdLayout", "开屏-不挂载广告布局");

        // ---------- 信息流 ----------
        closeAll(cl, QH + "feed.QHNativeAd", "load", "信息流-加载");
        closeAll(cl, QH + "feed.QHNativeAd", "loadAd", "信息流-加载广告");
        closeAll(cl, QH + "feed.QHNativeAd", "loadAdConfig", "信息流-不下发配置");
        closeAll(cl, QH + "feed.QHNativeAd", "loadIotAd", "信息流-加载自营广告");
        closeAll(cl, QH + "feed.QHNativeAd", "loadBusinessAdWithIotFallback", "信息流-商务广告");
        closeAll(cl, QH + "feed.QHNativeAd", "show", "信息流-展示");
        falseAll(cl, QH + "feed.QHNativeAd", "isNeedShow", "信息流-是否需要展示");
        falseAll(cl, QH + "feed.QHNativeAd", "decideShowBusiness", "信息流-商务判定");
        closeAll(cl, QH + "feed.BaseNativeAdManager", "load", "信息流-manager 加载");
        closeAll(cl, QH + "feed.BaseNativeAdManager", "show", "信息流-manager 展示");

        // ---------- 插屏 ----------
        closeAll(cl, QH + "interstitial.QHInterstitialAd", "loadAdConfig", "插屏-不下发配置");
        closeAll(cl, QH + "interstitial.QHInterstitialAd", "show", "插屏-展示");
        closeAll(cl, QH + "interstitial.QHInterstitialAd", "showAd", "插屏-展示广告");
        falseAll(cl, QH + "interstitial.QHInterstitialAd", "isNeedShow", "插屏-是否需要展示");
        closeAll(cl, QH + "interstitial.BaseInterstitialAdManager", "show", "插屏-manager 展示");

        // ---------- 激励视频 ----------
        closeAll(cl, QH + "reward.QHRewardAd", "loadAdConfig", "激励-不下发配置");
        closeAll(cl, QH + "reward.QHRewardAd", "show", "激励-展示");
        closeAll(cl, QH + "reward.QHRewardAd", "showAd", "激励-展示广告");
        falseAll(cl, QH + "reward.QHRewardAd", "isNeedShow", "激励-是否需要展示");
        closeAll(cl, QH + "reward.BaseRewardAdManager", "show", "激励-manager 展示");
    }

    // ================================================================
    // 2. 业务广告层 com.qihoo.main.iotad.*
    // ================================================================
    private void hookIotAdLayer(final ClassLoader cl) {
        falseAll(cl, IOT + "IotAdManager", "isShowAd", "业务-是否显示广告");
        falseAll(cl, IOT + "IotAdManager", "isAllowShowAd", "业务-是否允许广告");
        falseAll(cl, IOT + "IotAdManager", "canShowAd", "业务-广告可展示判定");
        falseAll(cl, IOT + "IotAdManager", "isShowAdFromNotification", "业务-通知引流广告");
        trueAll(cl,  IOT + "IotAdManager", "isSkipSplash", "业务-跳过开屏");
        closeAll(cl, IOT + "IotAdManager", "showSplashAd", "业务-展示开屏广告");
        closeAll(cl, IOT + "IotAdManager", "initSplashAd", "业务-初始化开屏广告");
        closeAll(cl, IOT + "IotAdManager", "initAdInject", "业务-广告注入");

        // 信息流广告调度
        closeAll(cl, IOT + "feed.NativeAdManager", "load", "业务-信息流加载");
        closeAll(cl, IOT + "feed.NativeAdManager", "show", "业务-信息流展示");
        closeAll(cl, IOT + "feed.NativeAdChannel", "load", "业务-信息流通道加载");

        // 激励视频调度
        closeAll(cl, IOT + "reward.RewardAdManager", "show", "业务-激励视频展示");
        closeAll(cl, IOT + "reward.RewardAdManager", "load", "业务-激励视频加载");
    }

    // ================================================================
    // 3. Flutter 内嵌原生信息流广告容器（PlatformView）
    //    NativeAdViewFactory.create(...) -> PlatformView
    //    返回一个空白 PlatformView，广告位渲染为空，且不影响 Flutter 布局链路。
    // ================================================================
    private void hookNativeAdPlatformView(final ClassLoader cl) {
        try {
            final Class<?> factory = XposedHelpers.findClass(IOT + "feed.NativeAdViewFactory", cl);
            XposedBridge.hookAllMethods(factory, "create", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        if (p.args == null || p.args.length == 0) return;
                        Object ctx = p.args[0];
                        if (!(ctx instanceof Context)) return;
                        Object blank = newBlankPlatformView(cl, (Context) ctx);
                        if (blank != null) {
                            p.setResult(blank);
                            XposedBridge.log(TAG + " [空广告位] NativeAdViewFactory.create");
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            XposedBridge.log(TAG + " [OK] 空广告位 NativeAdViewFactory");
        } catch (Throwable t) {
            XposedBridge.log(TAG + " [跳过] NativeAdViewFactory : " + t.getMessage());
        }
    }

    /** 用动态代理实现 io.flutter.plugin.platform.PlatformView，返回空 View。 */
    private Object newBlankPlatformView(final ClassLoader cl, final Context ctx) {
        try {
            final Class<?> pvClass = XposedHelpers.findClass("io.flutter.plugin.platform.PlatformView", cl);
            if (!pvClass.isInterface()) return null;
            final View empty = new View(ctx);
            return Proxy.newProxyInstance(cl, new Class<?>[]{pvClass}, new InvocationHandler() {
                @Override public Object invoke(Object proxy, Method m, Object[] args) {
                    String name = m.getName();
                    if ("getView".equals(name)) return empty;
                    Class<?> rt = m.getReturnType();
                    if (rt == void.class) return null;
                    if (rt == boolean.class) return Boolean.FALSE;
                    if (rt == int.class) return 0;
                    if (rt == long.class) return 0L;
                    return null;
                }
            });
        } catch (Throwable t) {
            return null;
        }
    }

    // ================================================================
    // 4. 第三方广告落地页 / 全屏广告页兜底拦截
    //    只拦截明确的广告页，不碰 App 自身功能页（尤其是 SHSplashActivity）。
    // ================================================================
    private static final String[] AD_ACTIVITIES = {
            // 360 自身
            "com.qihoo.main.activity.SHAdActivity",
            "com.anythink.core.common.inner.ui.activity.ATMixSplashActivity",
            "com.anythink.core.basead.ui.web.WebLandPageActivity",
            // 穿山甲
            "com.bytedance.sdk.openadsdk.core.activity.base.TTDelegateActivity",
            "com.bytedance.sdk.openadsdk.core.activity.base.TTNativePageActivity",
            "com.bytedance.sdk.openadsdk.core.activity.base.TTWebPageActivity",
            "com.bytedance.sdk.openadsdk.core.activity.base.TTVideoWebPageActivity",
            "com.bytedance.sdk.openadsdk.core.activity.base.TTVideoScrollWebPageActivity",
            "com.bytedance.sdk.openadsdk.core.activity.base.TTSevenScreenWebPageActivity",
            "com.bytedance.sdk.openadsdk.core.component.reward.activity.TTFullScreenVideoActivity",
            "com.bytedance.sdk.openadsdk.core.component.reward.activity.TTFullScreenVideoLandscapeActivity",
            "com.bytedance.sdk.openadsdk.core.component.reward.activity.TTRewardVideoActivity",
            "com.bytedance.sdk.openadsdk.core.component.reward.activity.TTRewardVideoLandscapeActivity",
            // 优量汇 GDT
            "com.qq.e.ads.ADActivity",
            "com.qq.e.ads.DialogActivity",
            "com.qq.e.ads.LandscapeADActivity",
            "com.qq.e.ads.PortraitADActivity",
            "com.qq.e.ads.RewardvideoLandscapeADActivity",
            "com.qq.e.ads.RewardvideoPortraitADActivity",
            // 快手
            "com.kwad.sdk.api.proxy.app.AdWebViewActivity",
            "com.kwad.sdk.api.proxy.app.KsFullScreenVideoActivity",
            "com.kwad.sdk.api.proxy.app.KsFullScreenLandScapeVideoActivity",
            "com.kwad.sdk.api.proxy.app.KsRewardVideoActivity",
            "com.kwad.sdk.api.proxy.app.KSRewardLandScapeVideoActivity",
            "com.qihoo.smart.kwad.KwadHandlerActivity",
            // 百度
            "com.baidu.mobads.sdk.api.AppActivity",
            "com.baidu.mobads.sdk.api.BdShellActivity",
            "com.baidu.mobads.sdk.api.MobRewardVideoActivity",
            // Sigmob / Beizi / 其他聚合
            "com.sigmob.sdk.base.common.AdActivity",
            "com.sigmob.sdk.base.common.LandscapeAdActivity",
            "com.sigmob.sdk.base.common.PortraitAdActivity",
            "com.sigmob.sdk.base.common.TransparentAdActivity",
            "com.sigmob.sdk.base.common.LandscapeTransparentAdActivity",
            "com.sigmob.sdk.base.common.PortraitTransparentAdActivity",
            "com.sigmob.sdk.nova.ui.reward.QuickRewardVideoActivity",
            "com.beizi.ad.v2.activity.BeiZiNewInterstitialActivity",
            "com.beizi.ad.v2.activity.BeiZiNewLandingPageActivity",
            "com.beizi.ad.v2.activity.BeiZiNewRewardVideoActivity",
            "com.beizi.ad.v2.activity.BeiZiLandingActivity",
            "com.beizi.ad.v2.activity.BeiZiLandingPageActivity",
            "com.beizi.fusion.asnp.adn.ad.widget.activity.ASNPAdActivity",
            "com.beizi.fusion.asnp.adn.ad.widget.activity.ASNPLandingPageActivity",
            "com.beizi.fusion.asnp.adn.ad.widget.activity.ASNPRewardVideoActivity",
            "com.alliance.ssp.ad.core.impl.AdActivity",
            "com.alliance.ssp.ad.core.impl.AdLandscapeActivity",
            "com.alliance.ssp.ad.core.impl.AdOreoActivity",
            "com.alliance.ssp.ad.core.impl.AdOreoLandscapeActivity",
            "com.alliance.ssp.ad.core.webview.WebViewActivity",
            "com.adprof.sdk.base.activity.AdActivity",
            "com.adprof.sdk.base.activity.AdxActivity",
            "com.adprof.sdk.base.activity.PortraitTransparentAdActivity",
            "com.adprof.sdk.base.activity.LandTransparentAdActivity",
            "com.adprof.sdk.base.activity.SensorTransparentAdActivity",
            "com.octopus.ad.AdActivity",
            "com.octopus.ad.internal.activity.BrowserAdActivity",
            "com.octopus.ad.internal.activity.EndingPageActivity",
            "com.yfanads.android.adx.components.fullscreen.AdxFullScreenVideoActivity",
            "com.yfanads.android.adx.components.rewardvideo.AdxRewardVideoActivity",
            "com.yfanads.android.core.act.YFInterstitialActivity",
            "com.yfanads.android.adx.webview.AdxWebViewActivity",
            "com.starsads.open.activity.LandingWebActivity",
            "com.starsads.open.activity.LandingDownLoadActivity",
            "com.starsads.open.widget.ad.reward.RewardActivity",
            "com.meishu.sdk.activity.SdkInterstitialActivity",
            "com.meishu.sdk.activity.MeishuRewardVideoPlayerActivity",
            "com.meishu.sdk.activity.MeishuRewardH5Activity",
            "com.ubix.ssp.open.comm.AdActivity",
            "com.ubixnow.core.common.ui.UMNAdActivity",
            "com.ubixnow.core.common.ui.UMNCustomRewardVideoActivity",
            "com.smartdigimkt.sdk.basead.ui.ATLandscapeActivity",
            "com.smartdigimkt.sdk.basead.ui.ATPortraitActivity",
            "com.smartdigimkt.sdk.basead.ui.ATLandscapeTranslucentActivity",
            "com.smartdigimkt.sdk.basead.ui.ATPortraitTranslucentActivity",
            "com.insightvision.openadsdk.template.rendering.reward.activity.RewardAdActivity",
            "com.insightvision.openadsdk.view.web.WebViewActivity",
            "com.ptg.ptgapi.activity.PtgRewardVideoPortraitActivity",
            "com.ptg.ptgapi.activity.PtgRewardVideoLandscapeActivity",
            "com.noah.adn.huichuan.view.rewardvideo.HCRewardVideoActivity",
            "com.noah.sdk.dg.NoahAdnActivity",
            "com.my.adpoymer.edimob.activity.MobVideoActivity",
            "com.my.adpoymer.edimob.activity.FBackAdActivity",
            "com.gameley.templatesdk.ad.impl.InterstitialActivity",
            "com.gameley.templatesdk.ad.impl.RewardActivity",
            "com.domob.sdk.ads.ui.RewardVideoActivity",
            "com.zm.adxsdk.core.activity.WfNoTitleActivity",
            "com.zm.adxsdk.core.activity.WfTranslucentNoTitleActivity",
    };

    private void hookAdActivities(final ClassLoader cl) {
        int ok = 0;
        for (String name : AD_ACTIVITIES) {
            if (killActivity(cl, name)) ok++;
        }
        XposedBridge.log(TAG + " [OK] 广告页拦截 " + ok + "/" + AD_ACTIVITIES.length);
    }

    private boolean killActivity(final ClassLoader cl, final String activityName) {
        try {
            XposedHelpers.findAndHookMethod(activityName, cl, "onCreate", Bundle.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    try {
                        ((Activity) p.thisObject).finish();
                        XposedBridge.log(TAG + " [关闭广告页] " + activityName);
                    } catch (Throwable ignored) {
                    }
                }
            });
            return true;
        } catch (Throwable t) {
            return false; // 该 SDK 未打包进来，静默跳过
        }
    }

    // ================================================================
    // 5. Flutter 广告缓存/配置清理
    //    Flutter 的 shared_preferences 走原生 SharedPreferences，
    //    在 getAll() 处过滤，Dart 侧加载时即看不到广告数据。
    // ================================================================
    private void hookSharedPreferences(final ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod("android.app.SharedPreferencesImpl", cl, "getAll",
                    new XC_MethodHook() {
                        @Override protected void afterHookedMethod(MethodHookParam p) {
                            try {
                                Object res = p.getResult();
                                if (!(res instanceof Map)) return;
                                if (!isFlutterPrefs(p.thisObject)) return;
                                Map<String, Object> clean = new HashMap<>((Map<String, Object>) res);
                                int removed = sanitize(clean);
                                p.setResult(clean);
                                if (removed > 0) {
                                    XposedBridge.log(TAG + " [清理广告缓存] 移除/改写 " + removed + " 项");
                                }
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + " [清理异常] " + t);
                            }
                        }
                    });
            XposedBridge.log(TAG + " [OK] Flutter 广告缓存清理");
        } catch (Throwable t) {
            XposedBridge.log(TAG + " [跳过] Flutter 广告缓存清理 : " + t.getMessage());
        }
    }

    private boolean isFlutterPrefs(Object impl) {        try {
            Object f = XposedHelpers.getObjectField(impl, "mFile");
            String name = String.valueOf(f);
            return name.contains("FlutterSharedPreferences");
        } catch (Throwable t) {
            return false;
        }
    }

    /** 清理广告相关键；返回改动数量。 */
    private int sanitize(Map<String, Object> map) {
        int n = 0;
        List<String> toRemove = new ArrayList<>();

        for (Map.Entry<String, Object> e : map.entrySet()) {
            String k = e.getKey();
            if (k == null) continue;

            // 广告计划缓存
            if (k.startsWith("flutter.ad_data_new_")
                    || k.startsWith("flutter.ad_data_update_time_")
                    || k.equals("flutter.mine_tab_ad_data_update")
                    || k.equals("flutter.adGetAppListState")
                    || k.equals("flutter.isShowGetAppListDialog")) {
                toRemove.add(k);
                continue;
            }

            // 关闭个性化推荐 / 商务广告
            if (k.endsWith("_recommend_ad") || k.equals("flutter.recommend_ad")
                    || k.equals("flutter.businessAdPromotion")) {
                map.put(k, Boolean.FALSE);
                n++;
                continue;
            }

            // 商务广告冷却时间设为很久以后
            if (k.equals("flutter.businessAdCloseTime")) {
                map.put(k, (System.currentTimeMillis() / 1000L) + 10L * 365 * 24 * 3600);
                n++;
            }
        }

        for (String k : toRemove) {
            map.remove(k);
            n++;
        }

        // 广告总配置：保留结构但把所有开关归零，避免 Dart 侧空指针
        if (map.containsKey("flutter.iotAdConfig")) {
            map.put("flutter.iotAdConfig",
                    "{\"is_show_ad_from_notifi\":0,\"ad_conf\":null,"
                            + "\"inner_ad_setting_conf\":null,\"cloud_storage_conf\":null}");
            n++;
        }
        return n;
    }

    // ================================================================
    // 6. 推销推送过滤（保留设备告警/门铃等业务通知）
    // ================================================================
    private void hookNotificationFilter(final ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod("android.app.NotificationManager", cl, "notify",
                    String.class, int.class, Notification.class, new XC_MethodHook() {
                        @Override protected void beforeHookedMethod(MethodHookParam p) {
                            try {
                                Notification n = (Notification) p.args[2];
                                if (n == null) return;
                                Bundle ex = n.extras;
                                if (ex == null) return;
                                String content = str(ex.getCharSequence("android.title")) + " "
                                        + str(ex.getCharSequence("android.text")) + " "
                                        + str(ex.getCharSequence("android.bigText"));
                                if (isPromo(content)) {
                                    p.setResult(null);
                                    XposedBridge.log(TAG + " [过滤推销通知] "
                                            + content.substring(0, Math.min(content.length(), 50)));
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    });
            XposedBridge.log(TAG + " [OK] 推销通知过滤");
        } catch (Throwable t) {
            XposedBridge.log(TAG + " [跳过] 推销通知过滤 : " + t.getMessage());
        }
    }

    private static String str(CharSequence c) { return c == null ? "" : c.toString(); }

    private static final String[] PROMO_WORDS = {
            "促销", "优惠", "折扣", "特价", "秒杀", "限时", "领取", "红包", "免费领",
            "福利", "省钱", "钜惠", "狂欢", "大促", "买一送一", "满减", "返现", "抽奖",
            "邀请好友", "快来抢", "仅剩", "爆款", "推荐购买", "开通会员", "续费",
            "升级套餐", "积分兑换", "领券", "立即下单", "抢鲜", "新品首发"
    };

    private static boolean isPromo(String s) {
        if (s == null || s.isEmpty()) return false;
        for (String w : PROMO_WORDS) if (s.contains(w)) return true;
        return false;
    }

    // ================================================================
    // 7. 屏蔽商城（用户明确不需要商城 tab，直接让 H5 加载为空）
    // ================================================================
    private void hookMallBlock(final ClassLoader cl) {
        try {
            Class<?> webView = XposedHelpers.findClass("android.webkit.WebView", cl);
            XC_MethodHook blocker = new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        if (p.args == null) return;
                        for (Object a : p.args) {
                            if (a instanceof String && isMallUrl((String) a)) {
                                p.setResult(null);
                                XposedBridge.log(TAG + " [屏蔽商城] " + a);
                                return;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            };
            XposedBridge.hookAllMethods(webView, "loadUrl", blocker);
            XposedBridge.hookAllMethods(webView, "loadDataWithBaseURL", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        String base = p.args != null && p.args.length > 0 && p.args[0] instanceof String
                                ? (String) p.args[0] : "";
                        if (isMallUrl(base)) p.setResult(null);
                    } catch (Throwable ignored) {
                    }
                }
            });
            XposedBridge.log(TAG + " [OK] 商城 H5 屏蔽");
        } catch (Throwable t) {
            XposedBridge.log(TAG + " [跳过] 商城屏蔽 : " + t.getMessage());
        }
    }

    private static boolean isMallUrl(String url) {
        if (url == null) return false;
        String u = url.toLowerCase();
        if (u.contains("youzan.com")) return true;                 // 有赞商城
        if (u.contains("m.mall.360.cn")) return true;              // 360 商城 H5
        if (u.contains("mall.360.cn")) return true;
        if (u.contains("jia.360.cn") && u.contains("home_mall")) return true; // 商城主页
        if (u.contains("jia.360.cn") && u.contains("/mall")) return true;
        return false;
    }

    // ================================================================
    // 8. Java 网络层广告域名阻断（对走 OkHttp / HttpURLConnection 的请求有效）
    //    Flutter dart:io 的请求不经过这里，属已知边界。
    // ================================================================
    private static final String[] BLOCK_HOSTS = {
            "ad.iot.360.cn",
            "ad-test.iot.360.cn",
    };

    private void hookJavaHttpBlock(final ClassLoader cl) {
        // OkHttp 拦截器链
        try {
            Class<?> chain = XposedHelpers.findClass("okhttp3.internal.http.RealInterceptorChain", cl);
            XposedBridge.hookAllMethods(chain, "proceed", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        String url = okhttpUrl(p.args);
                        if (url == null) return;
                        if (isBlockedHost(url) || isMallUrl(url)) {
                            XposedBridge.log(TAG + " [阻断请求] " + url);
                            p.setThrowable(new java.io.IOException("blocked by NoAds360"));
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            XposedBridge.log(TAG + " [OK] OkHttp 广告/商城阻断");
        } catch (Throwable t) {
            XposedBridge.log(TAG + " [跳过] OkHttp 阻断 : " + t.getMessage());
        }

        // HttpURLConnection 兜底
        try {
            Class<?> urlCls = XposedHelpers.findClass("java.net.URL", cl);
            XposedBridge.hookAllMethods(urlCls, "openConnection", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        String url = String.valueOf(p.thisObject);
                        if (isBlockedHost(url) || isMallUrl(url)) {
                            XposedBridge.log(TAG + " [阻断请求] " + url);
                            p.setThrowable(new java.io.IOException("blocked by NoAds360"));
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + " [跳过] HttpURLConnection 阻断 : " + t.getMessage());
        }
    }

    private static String okhttpUrl(Object[] args) {
        if (args == null) return null;
        for (Object a : args) {
            if (a == null) continue;
            try {
                Object url = XposedHelpers.callMethod(a, "url");
                if (url != null) return url.toString();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static boolean isBlockedHost(String url) {
        if (url == null) return false;
        for (String h : BLOCK_HOSTS) if (url.contains(h)) return true;
        return false;
    }

    // ================================================================
    // 通用工具
    // ================================================================
    private void falseAll(ClassLoader cl, String cls, String m, String label) {
        setAll(cl, cls, m, Boolean.FALSE, label);
    }

    private void trueAll(ClassLoader cl, String cls, String m, String label) {
        setAll(cl, cls, m, Boolean.TRUE, label);
    }

    private void nullAll(ClassLoader cl, String cls, String m, String label) {
        setAll(cl, cls, m, null, label);
    }

    private void closeAll(ClassLoader cl, String cls, String m, String label) {
        setAll(cl, cls, m, null, label);
    }

    private void setAll(final ClassLoader cl, final String cls, final String m,
                        final Object result, String label) {
        try {
            Class<?> c = XposedHelpers.findClass(cls, cl);
            XposedBridge.hookAllMethods(c, m, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    p.setResult(result);
                }
            });
            XposedBridge.log(TAG + " [OK] " + label + " -> " + cls.substring(cls.lastIndexOf('.') + 1) + "." + m);
        } catch (Throwable t) {
            XposedBridge.log(TAG + " [跳过] " + label + " : " + t.getMessage());
        }
    }
}
