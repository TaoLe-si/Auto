package com.taolesi.auto.service;

import static android.view.accessibility.AccessibilityEvent.TYPE_WINDOWS_CHANGED;


import static com.taolesi.auto.ocr.Check.executor;
import static com.taolesi.auto.ocr.Check.locked;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.graphics.Point;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Display;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

import androidx.annotation.NonNull;

import com.taolesi.auto.ocr.Check;
import com.taolesi.auto.tool.LogTool;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;

public class SkipAccessibilityService extends AccessibilityService {
    // 固定日志TAG，方便搜索
    private static final String TAG = "无障碍服务";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final long DELAY = 10 * 1000;
    public void click(int x, int y) {
        GestureDescription.Builder gestureBuilder = new GestureDescription.Builder();
        Path path = new Path();
        path.moveTo(x, y);
        gestureBuilder.addStroke(new GestureDescription.StrokeDescription(path, 0, 50));
        dispatchGesture(gestureBuilder.build(), new GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription gestureDescription) {
                super.onCompleted(gestureDescription);
                //LogTool.put("点击成功");
            }
            @Override
            public void onCancelled(GestureDescription gestureDescription) {
                super.onCancelled(gestureDescription);
                //LogTool.put("点击取消");
            }
        }, null);
    }

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
    }
    public static void saveBitmap(Bitmap bitmap, String packageName) {
        String dirPath = Environment.getExternalStorageDirectory() + "/工作室/测试/" + packageName + ".jpg";
        File file = new File(dirPath);
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos); // 可改为PNG
            fos.flush();
        } catch (IOException e) {
            LogTool.put(e.toString());
        } finally {
            if (fos != null) {
                try { fos.close(); } catch (IOException e) { LogTool.put(e.toString()); }
            }
        }
    }

    public void screenshot(String packageName) {
        try {
            int displayId = Display.DEFAULT_DISPLAY;
            takeScreenshot(displayId, Executors.newSingleThreadExecutor(), new AccessibilityService.TakeScreenshotCallback() {
                @Override
                public void onFailure(int i) {
                }

                @Override
                public void onSuccess(@NonNull AccessibilityService.ScreenshotResult screenshotResult) {
                    Bitmap bitmap = Bitmap.wrapHardwareBuffer(screenshotResult.getHardwareBuffer(), screenshotResult.getColorSpace());
                    if (bitmap != null) {
                        saveBitmap(bitmap, packageName);
                    }
                }
            });
        } catch (Exception e) {
            LogTool.put("AccessibilityService====SCREENSHOT Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            String name = (String) event.getPackageName();

            Check.init(getApplication(), name);
            Check.list.computeIfPresent(name , (packageName, point)-> {
                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                click(point.x, point.y);
                return point;
            });
        }
    }

    @Override
    public void onInterrupt() {

    }
}