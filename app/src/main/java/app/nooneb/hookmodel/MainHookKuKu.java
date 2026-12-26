package app.nooneb.hookmodel;

import android.content.Context;
import android.telephony.TelephonyManager;

import java.util.Random;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHookKuKu implements IXposedHookLoadPackage {

    private static final Random R = new Random();

    // 固定随机（启动后不变，防App检测到“每次不同”）
    private static final String ANDROID_ID = randHex(16);
    private static final String IMEI = randDigits(15);
    private static final String IMSI = randDigits(15);
    private static final String SERIAL = randAlnum(8);
    private static final String MAC = randMac();

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) throws Throwable {
        // 如果想只Hook指定App：
        // if (!lp.packageName.equals("com.xxx")) return;

        hookAndroidId(lp);
        hookTelephony();
        hookBuild();
        hookSerial(lp);
        hookMac(lp);
    }

    /* ================= Android ID ================= */
    private void hookAndroidId(XC_LoadPackage.LoadPackageParam lp) {
        XposedHelpers.findAndHookMethod(
                "android.provider.Settings$Secure",
                lp.classLoader,
                "getString",
                Context.class, String.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam p) {
                        if ("android_id".equals(p.args[1])) {
                            p.setResult(ANDROID_ID);
                        }
                    }
                });
    }

    /* ================= IMEI / IMSI ================= */
    private void hookTelephony() {
        XposedHelpers.findAndHookMethod(TelephonyManager.class, "getDeviceId",
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        p.setResult(IMEI);
                    }
                });

        XposedHelpers.findAndHookMethod(TelephonyManager.class, "getImei",
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        p.setResult(IMEI);
                    }
                });

        XposedHelpers.findAndHookMethod(TelephonyManager.class, "getMeid",
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        p.setResult(IMEI);
                    }
                });

        XposedHelpers.findAndHookMethod(TelephonyManager.class, "getSubscriberId",
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        p.setResult(IMSI);
                    }
                });
    }

    /* ================= Build 信息 ================= */
    private void hookBuild() {
        XposedHelpers.setStaticObjectField(android.os.Build.class, "MODEL", "Redmi Note 11");
        XposedHelpers.setStaticObjectField(android.os.Build.class, "DEVICE", "xaga");
        XposedHelpers.setStaticObjectField(android.os.Build.class, "PRODUCT", "xaga");
        XposedHelpers.setStaticObjectField(android.os.Build.class, "BOARD", "xaga");
        XposedHelpers.setStaticObjectField(android.os.Build.class, "MANUFACTURER", "Xiaomi");
        XposedHelpers.setStaticObjectField(android.os.Build.class, "BRAND", "Redmi");
        XposedHelpers.setStaticObjectField(android.os.Build.class, "HARDWARE", "xaga");
    }

    /* ================= 序列号 ================= */
    private void hookSerial(XC_LoadPackage.LoadPackageParam lp) {
        XposedHelpers.findAndHookMethod("android.os.Build", lp.classLoader,
                "getSerial",
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        p.setResult(SERIAL);
                    }
                });
    }

    /* ================= Wi‑Fi MAC ================= */
    private void hookMac(XC_LoadPackage.LoadPackageParam lp) {
        XposedHelpers.findAndHookMethod("java.net.NetworkInterface",
                lp.classLoader,
                "getHardwareAddress",
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        p.setResult(macBytes(MAC));
                    }
                });
    }

    /* ================= 工具 ================= */
    private static String randHex(int n) {
        StringBuilder s = new StringBuilder();
        String h = "0123456789abcdef";
        for (int i = 0; i < n; i++) s.append(h.charAt(R.nextInt(16)));
        return s.toString();
    }

    private static String randDigits(int n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) s.append(R.nextInt(10));
        return s.toString();
    }

    private static String randAlnum(int n) {
        String c = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) s.append(c.charAt(R.nextInt(c.length())));
        return s.toString();
    }

    private static String randMac() {
        return String.format("%02x:%02x:%02x:%02x:%02x:%02x",
                R.nextInt(256), R.nextInt(256), R.nextInt(256),
                R.nextInt(256), R.nextInt(256), R.nextInt(256));
    }

    private static byte[] macBytes(String mac) {
        String[] a = mac.split(":");
        byte[] b = new byte[a.length];
        for (int i = 0; i < a.length; i++) {
            b[i] = (byte) Integer.parseInt(a[i], 16);
        }
        return b;
    }
}
