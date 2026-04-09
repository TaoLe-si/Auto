package com.taolesi.auto.ocr;

import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.graphics.Point;
import android.os.Environment;

import com.equationl.ncnnandroidppocr.OCR;
import com.equationl.ncnnandroidppocr.bean.Device;
import com.equationl.ncnnandroidppocr.bean.ImageSize;
import com.equationl.ncnnandroidppocr.bean.ModelType;
import com.equationl.ncnnandroidppocr.bean.OcrResult;
import com.equationl.ncnnandroidppocr.bean.OcrTextLineResult;
import com.taolesi.auto.service.SkipAccessibilityService;
import com.taolesi.auto.tool.LogTool;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

public class Check {
    public static Map<String, Point> list = new HashMap<>();// <package, position>
    public static ExecutorService executor = Executors.newFixedThreadPool(3);
    private static OcrResult ocrImageText(Context ctx, String packageName) {
        OCR ocr = new OCR();
        boolean initResult = ocr.initModelFromAssert(ctx.getAssets(), ModelType.Mobile, ImageSize.Size1080, Device.CPU);
        if (initResult) {
            return ocr.detectImagePath(Environment.getExternalStorageDirectory() + "/工作室/测试/" + packageName + ".jpg");
        } else {
            LogTool.put("模型加载失败");
            return null;
        }
    }

    private static boolean ocrGetTextPos(Context ctx, String packageName) {
        OcrResult result = ocrImageText(ctx, packageName);
        int height = -200;
        int weight = -200;
        assert result != null;
        for (OcrTextLineResult textLineResult : result.getTextLines()) {
            if (Pattern.matches("跳过.*", textLineResult.getText())) {
                Point left_top = textLineResult.getPoints().get(0);
                Point right_top = textLineResult.getPoints().get(1);
                Point right_bottom = textLineResult.getPoints().get(2);
                Point left_bottom = textLineResult.getPoints().get(3);
                int height_1 = right_bottom.y + right_top.y;
                int height_2 = left_bottom.y + left_top.y;
                int weight_1 = right_bottom.x + left_bottom.x;
                int weight_2 = right_top.x + left_top.x;
                height = (height_1 + height_2) / 4;
                weight = (weight_1 + weight_2) / 4;
            }
        }

        if (!list.containsKey(packageName) && weight != -200 && height != -200) {
            list.put(packageName, new Point(weight, height));
            return true;
        }
        return false;
    }
    public static void locked(String path, int x, int y) throws IOException {
        new File(path + "_" + x + " " + y).createNewFile();
    }
    public static boolean init(Context ctx, String packageName) {
        File file = new File(Environment.getExternalStorageDirectory() + "/工作室/测试/" + packageName + ".jpg");
        if (file.exists()) {
            return ocrGetTextPos(ctx, packageName);
        }
        return false;
    }
}
