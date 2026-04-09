//
// Created by 25843 on 2025/5/26.
//

#ifndef AUTO_COREENGINE_HPP
#define AUTO_COREENGINE_HPP

#include "quickjs/quickjs.h"
#include "Bridge.hpp"

JSValue Toast_MakeText(JSContext* ctx, JSValueConst this_val, int argc, JSValueConst* argv) {
    if (argc < 1) {
        JS_ThrowTypeError(ctx, "需要 1 个参数");
        return JS_EXCEPTION;
    }

    const char* text = JS_ToCString(ctx, argv[0]);
    if (!text) {
        JS_ThrowTypeError(ctx, "参数必须是字符串");
        return JS_EXCEPTION;
    }

    Bridge::android::makeText(text);
    JS_FreeCString(ctx, text);
    return JS_UNDEFINED; // 无需返回值
}
JSValue Bridge_Get_env(JSContext* ctx, JSValueConst this_val, int argc, JSValueConst* argv) {
    if (argc > 0) {
        JS_ThrowTypeError(ctx, "不需要参数");
        return JS_EXCEPTION;
    }
    int attach = 0;
    JNIEnv* env = Bridge::get_env(&attach);
    long long addr = reinterpret_cast<long long int>(env);
    return JS_NewInt64(ctx, addr);
}
class CoreEngine {
public:
    JSRuntime *runtime;
    JSContext *context;
    CoreEngine(JSRuntime* rt, JSContext *ctx) {
        runtime = rt;
        context = ctx;
        registerFun();
    }
    void registerFun() {
        JSValue global = JS_GetGlobalObject(context);
        JSValue toastClass = JS_NewObject(context);
        JSValue bridgeClass = JS_NewObject(context);

        JS_SetPropertyStr(context,toastClass,"makeText",JS_NewCFunction(context, Toast_MakeText, "makeText", 1));
        JS_SetPropertyStr(context,bridgeClass,"getEnv",JS_NewCFunction(context, Bridge_Get_env, "getEnv", 0));

        JS_SetPropertyStr(context, global, "BridgeTool", bridgeClass);
        JS_SetPropertyStr(context, global, "Toast", toastClass);
        JS_FreeValue(context, global);
    }
};


#endif //AUTO_COREENGINE_HPP
