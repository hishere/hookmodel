package com.example.xposed;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHookKuKu implements IXposedHookLoadPackage {

    private static final String TARGET_PACKAGE = "com.gxcw.xincheng.kkrj";
    private static final String TARGET_ACTIVITY =
            "com.gxcw.xincheng.kkrj.jrkk.activity.SplashActivity";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {

        // 只 hook 目标包名，避免全局污染
        if (!TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }

        Class<?> splashCls = XposedHelpers.findClass(TARGET_ACTIVITY, lpparam.classLoader);

        XposedBridge.hookAllMethods(splashCls, "startActivityForResult", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {

                for (Object arg : param.args) {
                    if (arg instanceof Intent) {
                        Intent intent = (Intent) arg;
                        String url = intent.getData();

                        if (url != null && url.toString().contains("https://")) {

                            // 切换到主线程弹 Toast
                            new Handler(Looper.getMainLooper()).post(() ->
                                Toast.makeText(
                                    ((Activity) param.thisObject).getApplicationContext(),
                                    "Hook URL:\n" + url.toString(),
                                    Toast.LENGTH_LONG
                                ).show()
                            );

                            // 调试用：打印完整 Intent
                            XposedBridge.log("KuKuHook Intent: " + intent.toString());
                        }
                    }
                }
            }
        });
    }
}
