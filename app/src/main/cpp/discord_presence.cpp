#include <jni.h>

#include <algorithm>
#include <cstdint>
#include <exception>
#include <memory>
#include <optional>
#include <string>
#include <utility>
#include <vector>

#include "discordpp.h"

namespace {

struct OperationResult {
    jlong id;
    bool successful;
    std::string message;
};

std::unique_ptr<discordpp::Client> client;
jmethodID operationCallback = nullptr;
std::vector<OperationResult> pendingResults;
bool presencePublished = false;

std::string toString(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* characters = env->GetStringUTFChars(value, nullptr);
    if (characters == nullptr) return {};
    std::string result(characters);
    env->ReleaseStringUTFChars(value, characters);
    return result;
}

jstring newString(JNIEnv* env, const std::string& value) {
    return env->NewStringUTF(value.c_str());
}

void queueResult(jlong id, bool successful, std::string message) {
    pendingResults.push_back({id, successful, std::move(message)});
}

void deliverPendingResults(JNIEnv* env, jobject bridge) {
    if (operationCallback == nullptr) return;
    for (const auto& result : pendingResults) {
        jstring message = newString(env, result.message);
        env->CallVoidMethod(
            bridge,
            operationCallback,
            result.id,
            result.successful ? JNI_TRUE : JNI_FALSE,
            message
        );
        env->DeleteLocalRef(message);
        if (env->ExceptionCheck()) {
            env->ExceptionClear();
        }
    }
    pendingResults.clear();
}

std::optional<std::string> optionalValue(const std::string& value) {
    if (value.empty()) return std::nullopt;
    return value;
}

}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_nexify_presence_data_discord_DiscordSocialSdkBridge_nativeInitialize(
    JNIEnv* env,
    jobject thiz,
    jstring applicationId
) {
    try {
        const int major = discordpp::Client::GetVersionMajor();
        const int minor = discordpp::Client::GetVersionMinor();
        if (major != 1 || minor < 10) {
            return newString(env, "This Discord Social SDK version does not support Android Rich Presence.");
        }

        if (client != nullptr) return nullptr;

        const auto id = std::stoull(toString(env, applicationId));
        jclass bridgeClass = env->GetObjectClass(thiz);
        operationCallback = env->GetMethodID(
            bridgeClass,
            "onNativeOperationResult",
            "(JZLjava/lang/String;)V"
        );
        env->DeleteLocalRef(bridgeClass);
        if (operationCallback == nullptr) {
            return newString(env, "The Nexify native callback could not be initialized.");
        }

        client = std::make_unique<discordpp::Client>();
        client->SetApplicationId(id);
        return nullptr;
    } catch (const std::exception& error) {
        return newString(env, error.what());
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_nexify_presence_data_discord_DiscordSocialSdkBridge_nativeRunCallbacks(
    JNIEnv* env,
    jobject thiz
) {
    if (client == nullptr) return;
    discordpp::RunCallbacks();
    deliverPendingResults(env, thiz);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nexify_presence_data_discord_DiscordSocialSdkBridge_nativePublishActivity(
    JNIEnv* env,
    jobject,
    jlong operationId,
    jstring name,
    jstring details,
    jstring state,
    jstring largeImage,
    jstring smallImage,
    jstring imageText,
    jlong startTimestamp,
    jlong endTimestamp,
    jobjectArray buttonLabels,
    jobjectArray buttonUrls
) {
    try {
        if (client == nullptr) {
            queueResult(operationId, false, "The Discord Social SDK has not been initialized.");
            return;
        }

        discordpp::Activity activity;
        activity.SetName(toString(env, name));
        activity.SetType(discordpp::ActivityTypes::Playing);
        activity.SetDetails(optionalValue(toString(env, details)));
        activity.SetState(optionalValue(toString(env, state)));

        auto large = toString(env, largeImage);
        auto small = toString(env, smallImage);
        auto hoverText = toString(env, imageText);
        if (!large.empty() || !small.empty() || !hoverText.empty()) {
            discordpp::ActivityAssets assets;
            assets.SetLargeImage(optionalValue(large));
            assets.SetSmallImage(optionalValue(small));
            assets.SetLargeText(optionalValue(hoverText));
            activity.SetAssets(std::optional<discordpp::ActivityAssets>(std::move(assets)));
        }

        if (startTimestamp > 0 || endTimestamp > 0) {
            discordpp::ActivityTimestamps timestamps;
            if (startTimestamp > 0) timestamps.SetStart(static_cast<uint64_t>(startTimestamp));
            if (endTimestamp > 0) timestamps.SetEnd(static_cast<uint64_t>(endTimestamp));
            activity.SetTimestamps(
                std::optional<discordpp::ActivityTimestamps>(std::move(timestamps))
            );
        }

        const jsize buttonCount = std::min(
            env->GetArrayLength(buttonLabels),
            env->GetArrayLength(buttonUrls)
        );
        for (jsize index = 0; index < buttonCount && index < 2; ++index) {
            auto labelObject = static_cast<jstring>(env->GetObjectArrayElement(buttonLabels, index));
            auto urlObject = static_cast<jstring>(env->GetObjectArrayElement(buttonUrls, index));
            const auto label = toString(env, labelObject);
            const auto url = toString(env, urlObject);
            env->DeleteLocalRef(labelObject);
            env->DeleteLocalRef(urlObject);
            if (!label.empty() && !url.empty()) {
                discordpp::ActivityButton button;
                button.SetLabel(label);
                button.SetUrl(url);
                activity.AddButton(std::move(button));
            }
        }

        client->UpdateRichPresence(
            std::move(activity),
            [operationId](discordpp::ClientResult result) {
                const bool successful = result.Successful();
                if (successful) presencePublished = true;
                std::string message = result.Error();
                if (message.empty() && !successful) message = result.ToString();
                queueResult(operationId, successful, std::move(message));
            }
        );
    } catch (const std::exception& error) {
        queueResult(operationId, false, error.what());
    }
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_nexify_presence_data_discord_DiscordSocialSdkBridge_nativeClearActivity(
    JNIEnv* env,
    jobject
) {
    try {
        if (client == nullptr) {
            return newString(env, "The Discord Social SDK is not initialized.");
        }
        client->ClearRichPresence();
        presencePublished = false;
        return nullptr;
    } catch (const std::exception& error) {
        return newString(env, error.what());
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_nexify_presence_data_discord_DiscordSocialSdkBridge_nativeShutdown(
    JNIEnv* env,
    jobject
) {
    if (client != nullptr && presencePublished) {
        client->ClearRichPresence();
        discordpp::RunCallbacks();
    }
    presencePublished = false;
    client.reset();
    pendingResults.clear();
    operationCallback = nullptr;
}
