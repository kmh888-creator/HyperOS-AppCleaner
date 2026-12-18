package com.hyperos.cleaner;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 公开社区汇总的预装应用/组件分级清单。
 *
 * 说明：
 * - 卸载方式为「用户级卸载」(pm uninstall --user 0)，并未删除 system 分区文件，
 *   可用「恢复」(cmd package install-existing) 还原。
 * - 包名随 HyperOS / MIUI 版本、机型（国行/国际版）不同而有差异，缺失的包会被自动跳过。
 * - 核心系统组件（桌面、系统界面、小米账户、云服务、查找设备等）不进入可操作清单，
 *   避免误删导致卡米。
 * - 互联协同、NFC / 钱包 / 支付类组件一律不动（见 PROTECTED）。
 */
public final class Catalog {

    public enum Group {
        RECOMMENDED,   // 广告 / 推广 / 数据上报类，通常可安全移除
        OPTIONAL        // 个人取舍类，移除前请确认自己用不到
    }

    public static final class Entry {
        public final String pkg;
        public final String label;
        public final String note;
        public final Group group;

        public Entry(String pkg, String label, String note, Group group) {
            this.pkg = pkg;
            this.label = label;
            this.note = note;
            this.group = group;
        }
    }

    private static final Map<String, Entry> BY_PKG = new LinkedHashMap<>();

    private static void put(Group group, String pkg, String label, String note) {
        BY_PKG.put(pkg, new Entry(pkg, label, note, group));
    }

    static {
        // —— 推荐：广告 / 推广 / 数据上报 / 快应用跳转 ——
        put(Group.RECOMMENDED, "com.miui.systemAdSolution", "小米系统广告", "系统广告推送组件");
        put(Group.RECOMMENDED, "com.miui.msa", "MSA 广告服务", "小米广告标识与推送（国行）");
        put(Group.RECOMMENDED, "com.miui.msa.global", "MSA 广告服务(国际版)", "小米广告标识与推送（国际版）");
        put(Group.RECOMMENDED, "com.miui.analytics", "使用统计上报", "后台上传使用数据，耗电");
        put(Group.RECOMMENDED, "com.xiaomi.mipicks", "应用商店推荐(GetApps)", "周期推荐与广告位");
        put(Group.RECOMMENDED, "com.miui.contentcenter", "内容中心 / 看点", "信息流、看点资讯推送");
        put(Group.RECOMMENDED, "com.miui.android.fashiongallery", "小米画报", "锁屏画报与轮播广告");
        put(Group.RECOMMENDED, "com.android.quicksearchbox", "桌面搜索框", "桌面全局搜索入口");
        put(Group.RECOMMENDED, "com.miui.hybrid", "快应用服务框架", "快应用跳转与运行框架");
        put(Group.RECOMMENDED, "com.miui.hybrid.accessory", "智慧生活", "快应用配套服务");
        put(Group.RECOMMENDED, "com.mobiletools.systemhelper", "系统监管助手", "后台监管类组件（若存在）");
        put(Group.RECOMMENDED, "com.miui.yellowpage", "生活黄页", "号码标记 / 黄页推广");
        put(Group.RECOMMENDED, "com.xiaomi.security.onetrack", "安全数据上报", "用户行为数据收集");
        put(Group.RECOMMENDED, "com.miui.daemon", "系统质量服务", "质量监测与上报");
        put(Group.RECOMMENDED, "com.miui.misightservice", "系统质量监测", "HyperOS 2 质量监测组件");

        // —— 可选：个人取舍，移除前请确认用不到 ——
        put(Group.OPTIONAL, "com.android.browser", "小米浏览器", "自带浏览器，可替换为第三方");
        put(Group.OPTIONAL, "com.miui.video", "小米视频", "自带视频应用");
        put(Group.OPTIONAL, "com.miui.player", "小米音乐", "自带音乐应用");
        put(Group.OPTIONAL, "com.miui.newmidrive", "小米云盘", "自带云存储");
        put(Group.OPTIONAL, "com.miui.gallery", "系统相册", "注意：部分机型停用后相册异常，请先备份");
        put(Group.OPTIONAL, "com.miui.bugreport", "用户反馈", "反馈与日志上报");
        put(Group.OPTIONAL, "com.miui.miservice", "服务与反馈", "售后 / 服务入口");
        put(Group.OPTIONAL, "com.xiaomi.ab", "售后支持", "小米售后支持组件");
        put(Group.OPTIONAL, "com.miui.touchassistant", "悬浮球", "快捷悬浮按钮");
        put(Group.OPTIONAL, "com.miui.greenguard", "家人守护", "家长监控");
        put(Group.OPTIONAL, "com.miui.accessibility", "小米闻声", "无障碍辅助");
        put(Group.OPTIONAL, "com.android.email", "电子邮件", "自带邮件客户端");
        put(Group.OPTIONAL, "com.xiaomi.gamecenter", "游戏中心", "自带游戏商店");
        put(Group.OPTIONAL, "com.xiaomi.gamecenter.sdk.service", "游戏服务", "游戏加速 SDK");
        put(Group.OPTIONAL, "com.xiaomi.migameservice", "游戏高能时刻", "游戏录制 / 弹幕");
        put(Group.OPTIONAL, "com.xiaomi.macro", "自动连招", "游戏自动连招");
        put(Group.OPTIONAL, "com.xiaomi.barrage", "弹幕通知", "游戏弹幕通知");
        put(Group.OPTIONAL, "com.miui.contentextension", "传送门", "长按识屏组件");
        put(Group.OPTIONAL, "com.sohu.inputmethod.sogou.xiaomi", "搜狗输入法(定制版)", "自带定制输入法");
        put(Group.OPTIONAL, "com.xiaomi.joyose", "Joyose 云控", "温控 / 性能云控，移除后发热可能增加");
    }

    /**
     * 明确「不动」的组件：互联协同、NFC / 钱包 / 支付、人车家等。
     * 这些是日常高频功能，误删会直接丢功能（门禁卡、公交卡、跨设备互传、多屏协同），
     * 因此不进入任何可卸载清单，仅在此记录以便审阅。
     */
    public static final String[] PROTECTED = {
            // 互联协同
            "com.xiaomi.mirror",                 // 跨屏协同 / MIUI+
            "com.xiaomi.mi_connect_service",     // 小米互联通信
            "com.milink.service",                // 妙享中心 / 互联互通
            "com.miui.mishare.connectivity",     // 小米互传
            "com.miui.carlink",                  // CarWith
            "com.xiaomi.mis",                    // 小米汽车互联
            "com.xiaomi.digitalkey",             // 数字钥匙
            // NFC / 钱包 / 支付
            "com.mipay.wallet",                  // 小米钱包（门禁卡 / 公交卡）
            "com.miui.tsmclient",                // 小米智能卡（eSE / NFC 卡模拟）
            "com.miui.nextpay",                  // 小米支付
            "org.mipay.android.manager",         // 米币服务
            "com.xiaomi.payment",                // 米币支付
    };

    public static Entry get(String pkg) {
        return BY_PKG.get(pkg);
    }

    public static Map<String, Entry> all() {
        return BY_PKG;
    }

    private Catalog() {
    }
}
