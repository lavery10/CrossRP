// Echo Cross
// Telegram: @tasjJson
#pragma once

#include <jni.h>
#include "vendor/raknet/BitStream.h"

class MedicineGame
{
public:
    static JNIEnv* GetEnv();
    static void OnNativeInit(JNIEnv* env, jclass clazz);

    static void Show();
    static void ShowMinimapScanGame();
    static void Close();

    static void ProcessRPC(RakNet::BitStream* bs);

    static void SendResult(bool success);
    static void SendMinimapScanResult(bool success);

    static void CallShowMedBookJson(const char* json);
    static void RenderMedBookSkin(int skinId);
    static void CallHideDeathScreen();
    static void CallOpenCallContact(const char* name, const char* number, int playerId);
    static void CallShowLicenseListJson(const char* json);
    static void CallShowIncomingCall(const char* name, int playerId, bool incoming);
    static void CallVoiceCallConnected(int playerId);
    static void CallVoiceCallFinished(int playerId);
    static void CallPhonebookResolveResult(const char* number,
                                           const char* name,
                                           bool exists,
                                           int ownerId);

    static jclass GetSampClass();

private:
    static jclass s_SampClass;

    void SendMedBookUtf8(int playerid, const char *jsonUtf8);
};
