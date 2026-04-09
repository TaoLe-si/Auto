//
// Created by 25843 on 2025/5/25.
//

#ifndef AUTO_BRIDGE_HPP
#define AUTO_BRIDGE_HPP

jobject context;
JavaVM *global_jvm;
class Bridge {
public:
    static JNIEnv *get_env(int *attach) {
        if (global_jvm == NULL) return NULL;
        *attach = 0;
        JNIEnv *jni_env = NULL;
        int status = global_jvm->GetEnv((void **)&jni_env, JNI_VERSION_1_6);
        if (status == JNI_EDETACHED || jni_env == NULL) {
            status = global_jvm->AttachCurrentThread(&jni_env, NULL);
            if (status < 0) {
                jni_env = NULL;
            } else {
                *attach = 1;
            }
        }
        return jni_env;
    }

    static int del_env() {
        return global_jvm->DetachCurrentThread();
    }

    static void get_jvm(JNIEnv *env) {
        env->GetJavaVM(&global_jvm);
    }
    static char *jstringToChar(JNIEnv *env, jstring jstr) {
        char *rtn = NULL;
        jclass clsstring = env->FindClass("java/lang/String");
        jstring strencode = env->NewStringUTF("utf-8");
        jmethodID mid = env->GetMethodID(clsstring, "getBytes", "(Ljava/lang/String;)[B");
        jbyteArray barr = (jbyteArray) env->CallObjectMethod(jstr, mid, strencode);
        jsize alen = env->GetArrayLength(barr);
        jbyte *ba = env->GetByteArrayElements(barr, JNI_FALSE);
        if (alen > 0) {
            rtn = (char *) malloc(alen + 1);
            memcpy(rtn, ba, alen);
            rtn[alen] = 0;
        }
        env->ReleaseByteArrayElements(barr, ba, 0);
        return rtn;
    }

    class android {
    public:
        static void makeText(const char* str) {
            int attach = 0;
            JNIEnv *env = get_env(&attach);
            jclass toastClass = env->FindClass("android/widget/Toast");
            jmethodID makeTextMethod = env->GetStaticMethodID(toastClass,"makeText","(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;");
            jstring jText = env->NewStringUTF(str);
            jobject toast = env->CallStaticObjectMethod(toastClass, makeTextMethod, context, jText, (jint)1);
            env->DeleteLocalRef(jText);
            jmethodID showMethod = env->GetMethodID(toastClass, "show", "()V");
            env->CallVoidMethod(toast, showMethod);
            env->DeleteLocalRef(toast);
            env->DeleteLocalRef(toastClass);
            if (attach == 1) {
                del_env();
            }
        }
    };
};


#endif //AUTO_BRIDGE_HPP
