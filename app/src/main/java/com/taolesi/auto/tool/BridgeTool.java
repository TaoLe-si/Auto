package com.taolesi.auto.tool;

import android.content.Context;

public class BridgeTool {
    private static native void attach(Context ctx);
    private static native void run(String str);
    public static void init(String str, Context ctx) {
        attach(ctx);
        run(str);
    }
}
