#include <jni.h>
#include <string>
#include <vector>
#include <node.h>

extern "C"
JNIEXPORT jint JNICALL
Java_com_danz_hosting_NodeRuntime_startNode(JNIEnv* env, jclass, jobjectArray javaArgs) {
    if (javaArgs == nullptr) return -1;
    jsize count = env->GetArrayLength(javaArgs);
    std::vector<std::string> values;
    std::vector<char*> argv;
    values.reserve(count);
    argv.reserve(count + 1);
    for (jsize i = 0; i < count; ++i) {
        auto item = (jstring) env->GetObjectArrayElement(javaArgs, i);
        const char* chars = env->GetStringUTFChars(item, nullptr);
        values.emplace_back(chars ? chars : "");
        if (chars) env->ReleaseStringUTFChars(item, chars);
        env->DeleteLocalRef(item);
    }
    for (auto& value : values) argv.push_back(value.data());
    argv.push_back(nullptr);
    return node::Start(static_cast<int>(count), argv.data());
}
