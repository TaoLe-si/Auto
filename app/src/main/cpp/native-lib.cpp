#include <jni.h>
#include <string>
#include <iostream>
#include <fstream>

#include "quickjs/quickjs.h"
#include "quickjs/quickjs-libc.h"
#include "quickjs/cutils.h"
#include "Bridge.hpp"
#include "CoreEngine.hpp"

static JSContext *JS_NewCustomContext(JSRuntime *rt)
{
    JSContext *ctx;
    ctx = JS_NewContext(rt);
    if (!ctx)
        return nullptr;
    js_init_module_std(ctx, "std");
    js_init_module_os(ctx, "os");
    return ctx;
}
static int eval_buf(JSContext *ctx, const char *buf, int buf_len, const char *filename, int eval_flags)
{
    JSValue val;
    int ret;
    if ((eval_flags & JS_EVAL_TYPE_MASK) == JS_EVAL_TYPE_MODULE) {
        val = JS_Eval(ctx, buf, buf_len, filename,
                      eval_flags | JS_EVAL_FLAG_COMPILE_ONLY);
        if (!JS_IsException(val)) {
            js_module_set_import_meta(ctx, val, TRUE, TRUE);
            val = JS_EvalFunction(ctx, val);
        }
        val = js_std_await(ctx, val);
    } else {
        val = JS_Eval(ctx, buf, buf_len, filename, eval_flags);
    }
    if (JS_IsException(val)) {
        js_std_dump_error(ctx);
        ret = -1;
    } else {
        ret = 0;
    }
    JS_FreeValue(ctx, val);
    return ret;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_taolesi_auto_tool_BridgeTool_attach(JNIEnv *env, jclass clazz, jobject ctx) {
    Bridge::get_jvm(env);
    context = env->NewGlobalRef(ctx);;
    /*std::ofstream outfile;
    outfile.open("/storage/emulated/0/工作室/测试/log.txt", std::ios::out);
    outfile << "test" << "\n";*/
    //printf("test");
}

extern "C"
JNIEXPORT void JNICALL
Java_com_taolesi_auto_tool_BridgeTool_run(JNIEnv *env, jclass clazz, jstring script) {
    JSRuntime *rt;
    JSContext *ctx;
    rt = JS_NewRuntime();
    js_std_set_worker_new_context_func(JS_NewCustomContext);
    js_std_init_handlers(rt);
    ctx = JS_NewCustomContext(rt);
    JS_SetModuleLoaderFunc(rt, nullptr, js_module_loader, nullptr);
    const char *str = "import * as std from 'std';\n"
                      "import * as os from 'os';\n"
                      "globalThis.std = std;\n"
                      "globalThis.os = os;\n";
    eval_buf(ctx, str, strlen(str), "<input>", JS_EVAL_TYPE_MODULE);
    CoreEngine(rt, ctx);
    JSValue result = JS_Eval(ctx, Bridge::jstringToChar(env, script), strlen(Bridge::jstringToChar(env, script)), "<eval>", JS_EVAL_TYPE_GLOBAL);
    js_std_loop(ctx);
    if (JS_IsException(result)) {
        JSValue error = JS_GetException(ctx);
        const char* errMsg = JS_ToCString(ctx, error);
        Bridge::android::makeText(errMsg);
        JS_FreeCString(ctx, errMsg);
        JS_FreeValue(ctx, error);
    }
    js_std_free_handlers(rt);
    JS_FreeContext(ctx);
    JS_FreeRuntime(rt);
}