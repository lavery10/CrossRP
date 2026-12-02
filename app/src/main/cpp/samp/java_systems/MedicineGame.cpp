// Echo Cross
// Telegram: @tasjJson

#include "MedicineGame.h"
#include "main.h"
#include "game/game.h"
#include "net/netgame.h"
#include "CJavaWrapper.h"

#include <cstring>

#define MAX_PLAYERS 1000

extern CNetGame* pNetGame;
extern CJavaWrapper* g_pJavaWrapper;

#define RPC_MEDICINE_GAME               85
#define RPC_MEDICINE_RESULT_FAIL        83
#define RPC_MEDICINE_RESULT_SUCCESS     86
#define RPC_REANIM_ACCEPT               122

#define RPC_VOICE_CALL_REQUEST          120
#define RPC_OPEN_CALL_CONTACT_SCREEN    123
#define RPC_VOICE_CALL_END              125
#define RPC_VOICE_CALL_ACCEPT           126
#define RPC_VOICE_CALL_CONNECTED        127
#define RPC_VOICE_CALL_FINISHED         128

#define RPC_PHONEBOOK_RESOLVE_RESULT    129
#define RPC_PHONEBOOK_RESOLVE_REQUEST   130
#define RPC_MEDBOOK                     131
#define RPC_MEDBOOK_SKIN                132
#define RPC_LICENSE_LIST                147
#define RPC_LICENSE_LIST_CLOSE          148

#define RPC_MINIMAP_SCAN_GAME           155
#define RPC_MINIMAP_SCAN_RESULT_FAIL    156
#define RPC_MINIMAP_SCAN_RESULT_SUCCESS 157

static void WriteBSString(RakNet::BitStream& bs, const char* str)
{
    if (!str)
    {
        uint8_t zero = 0;
        bs.Write(zero);
        return;
    }

    size_t len = std::strlen(str);
    if (len > 255) len = 255;

    uint8_t ulen = static_cast<uint8_t>(len);
    bs.Write(ulen);

    for (size_t i = 0; i < len; ++i)
        bs.Write(str[i]);
}

static void ReadBSString(RakNet::BitStream& bs, char* out, size_t outSize)
{
    if (!out || outSize == 0)
        return;

    uint8_t len = 0;
    bs.Read(len);

    if (len >= outSize)
        len = static_cast<uint8_t>(outSize - 1);

    for (uint8_t i = 0; i < len; ++i)
        bs.Read(out[i]);

    out[len] = '\0';
}

jclass MedicineGame::s_SampClass = nullptr;

JNIEnv* MedicineGame::GetEnv()
{
    if (!g_pJavaWrapper) return nullptr;
    return g_pJavaWrapper->GetEnv();
}

jclass MedicineGame::GetSampClass()
{
    return s_SampClass;
}

void MedicineGame::OnNativeInit(JNIEnv* env, jclass clazz)
{
    if (!env) return;

    if (s_SampClass)
    {
        env->DeleteGlobalRef(s_SampClass);
        s_SampClass = nullptr;
    }

    s_SampClass = static_cast<jclass>(env->NewGlobalRef(clazz));
    Log("MedicineGame::OnNativeInit: Samp class cached");
}

void MedicineGame::Show()
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("MedicineGame::Show: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "showMedicineGame", "()V");
    if (!mid)
    {
        Log("MedicineGame::Show: showMedicineGame() not found");
        return;
    }

    Log("MedicineGame::Show: call Samp.showMedicineGame()");
    env->CallStaticVoidMethod(s_SampClass, mid);
}

void MedicineGame::ShowMinimapScanGame()
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("MedicineGame::ShowMinimapScanGame: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "showMinimapScanGame", "()V");
    if (!mid)
    {
        Log("MedicineGame::ShowMinimapScanGame: showMinimapScanGame() not found");
        return;
    }

    Log("MedicineGame::ShowMinimapScanGame: call Samp.showMinimapScanGame()");
    env->CallStaticVoidMethod(s_SampClass, mid);
}

void MedicineGame::Close()
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass) return;

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "hideMedicineGame", "()V");
    if (!mid)
    {
        Log("MedicineGame::Close: hideMedicineGame() not found");
        return;
    }

    env->CallStaticVoidMethod(s_SampClass, mid);
}

void MedicineGame::ProcessRPC(RakNet::BitStream* bs)
{
    if (!bs) return;

    uint32_t rpcId = 0;
    bs->Read(rpcId);

    Log("MedicineGame::ProcessRPC: rpcId=%u", rpcId);

    switch (rpcId)
    {
        case RPC_MEDICINE_GAME:
            Show();
            break;

        case RPC_MINIMAP_SCAN_GAME:
            ShowMinimapScanGame();
            break;

        case RPC_MEDBOOK:
        {
            char jsonBuf[2048];
            jsonBuf[0] = '\0';
            ReadBSString(*bs, jsonBuf, sizeof(jsonBuf));
            Log("RPC_MEDBOOK: json len=%zu", std::strlen(jsonBuf));
            MedicineGame::CallShowMedBookJson(jsonBuf);
            break;
        }

        case RPC_MEDBOOK_SKIN:
        {
            int skinId = -1;
            bs->Read((uint32_t&)skinId);
            Log("RPC_MEDBOOK_SKIN: skinId=%d", skinId);
            MedicineGame::RenderMedBookSkin(skinId);
            break;
        }

        default:
            Log("MedicineGame::ProcessRPC: Unknown RPC %u", rpcId);
            break;
    }
}

void MedicineGame::SendResult(bool success)
{
    if (!pNetGame)
    {
        Log("MedicineGame::SendResult: pNetGame is null");
        return;
    }

    uint32_t rpcId = success ? RPC_MEDICINE_RESULT_SUCCESS
                             : RPC_MEDICINE_RESULT_FAIL;

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)rpcId);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("MedicineGame::SendResult: rpcId=%u, success=%d", rpcId, success ? 1 : 0);
}

void MedicineGame::SendMinimapScanResult(bool success)
{
    if (!pNetGame)
    {
        Log("MedicineGame::SendMinimapScanResult: pNetGame is null");
        return;
    }

    uint32_t rpcId = success ? RPC_MINIMAP_SCAN_RESULT_SUCCESS
                             : RPC_MINIMAP_SCAN_RESULT_FAIL;

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)rpcId);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("MedicineGame::SendMinimapScanResult: rpcId=%u, success=%d", rpcId, success ? 1 : 0);
}

void MedicineGame::CallPhonebookResolveResult(const char* number,
                                              const char* name,
                                              bool exists,
                                              int ownerId)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallPhonebookResolveResult: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(
            s_SampClass,
            "onTabletContactResolvedStatic",
            "(Ljava/lang/String;Ljava/lang/String;ZI)V"
    );
    if (!mid)
    {
        Log("CallPhonebookResolveResult: onTabletContactResolvedStatic() not found");
        return;
    }

    const char* finalNumber = number ? number : "";
    const char* finalName   = name   ? name   : "";

    jstring jnum  = env->NewStringUTF(finalNumber);
    jstring jname = env->NewStringUTF(finalName);

    env->CallStaticVoidMethod(
            s_SampClass,
            mid,
            jnum,
            jname,
            static_cast<jboolean>(exists ? JNI_TRUE : JNI_FALSE),
            static_cast<jint>(ownerId)
    );

    env->DeleteLocalRef(jnum);
    env->DeleteLocalRef(jname);

    Log("CallPhonebookResolveResult: number='%s', name='%s', exists=%d, ownerId=%d",
        finalNumber, finalName, exists ? 1 : 0, ownerId);
}

void MedicineGame::CallShowMedBookJson(const char* json)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallShowMedBookJson: env or s_SampClass is null");
        return;
    }

    if (!json) json = "";

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "showMedBookJson", "(Ljava/lang/String;)V");
    if (!mid)
    {
        Log("CallShowMedBookJson: showMedBookJson(String) not found");
        return;
    }

    jstring jjson = env->NewStringUTF(json);
    env->CallStaticVoidMethod(s_SampClass, mid, jjson);
    env->DeleteLocalRef(jjson);

    Log("CallShowMedBookJson: forwarded json (len=%zu)", std::strlen(json));
}

void MedicineGame::RenderMedBookSkin(int skinId)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("RenderMedBookSkin: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "renderMedBookSkin", "(I)V");
    if (!mid)
    {
        Log("RenderMedBookSkin: renderMedBookSkin(I)V not found");
        return;
    }

    env->CallStaticVoidMethod(s_SampClass, mid, (jint)skinId);
    Log("RenderMedBookSkin: rendered skinId=%d", skinId);
}

void MedicineGame::SendMedBookUtf8(int playerid, const char* jsonUtf8)
{
    if (!pNetGame || !jsonUtf8 || jsonUtf8[0] == '\0') return;

    RakNet::BitStream bs;
    bs.Write((uint8_t)ID_CUSTOM_RPC);
    bs.Write((uint32_t)RPC_MEDBOOK);

    size_t len = strlen(jsonUtf8);
    if (len > 255) len = 255;
    bs.Write((uint8_t)len);
    bs.Write(jsonUtf8, len);

    Log("SendMedBookUtf8: sent to player %d, json len=%zu", playerid, len);
}

void MedicineGame::CallShowLicenseListJson(const char* json)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallShowLicenseListJson: env or s_SampClass is null");
        return;
    }

    if (!json) json = "";

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "showLicenseListJson", "(Ljava/lang/String;)V");
    if (!mid)
    {
        Log("CallShowLicenseListJson: showLicenseListJson(String) not found");
        return;
    }

    jstring jjson = env->NewStringUTF(json);
    env->CallStaticVoidMethod(s_SampClass, mid, jjson);
    env->DeleteLocalRef(jjson);

    Log("CallShowLicenseListJson: forwarded license json (len=%zu)", std::strlen(json));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_nativeSendLicenseListClose(JNIEnv* env, jclass clazz)
{
    if (!pNetGame)
    {
        Log("nativeSendLicenseListClose: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_LICENSE_LIST_CLOSE);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("nativeSendLicenseListClose: sent RPC_LICENSE_LIST_CLOSE");
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_tablet_TabletContactsScreen_nativeRequestContactByNumber(
        JNIEnv* env, jobject thiz, jstring jnumber)
{
    if (!pNetGame)
    {
        Log("nativeRequestContactByNumber: pNetGame is null");
        return;
    }

    if (!jnumber)
    {
        Log("nativeRequestContactByNumber: jnumber is null");
        return;
    }

    const char* cNumber = env->GetStringUTFChars(jnumber, nullptr);
    if (!cNumber)
    {
        Log("nativeRequestContactByNumber: GetStringUTFChars failed");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_PHONEBOOK_RESOLVE_REQUEST);

    uint8_t len = (uint8_t)std::strlen(cNumber);
    if (len > 255) len = 255;
    bsSend.Write(len);
    bsSend.Write((const char*)cNumber, len);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("nativeRequestContactByNumber: sent RPC_PHONEBOOK_RESOLVE_REQUEST, number=%s", cNumber);

    env->ReleaseStringUTFChars(jnumber, cNumber);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_nativeInitMedicineGame(JNIEnv* env, jclass clazz)
{
    MedicineGame::OnNativeInit(env, clazz);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_medicine_1game_MedicineGame_nativeSendResult(
        JNIEnv* env, jobject thiz, jboolean success)
{
    Log("MedicineGame JNI: nativeSendResult called, success=%d", success == JNI_TRUE ? 1 : 0);
    MedicineGame::SendResult(success == JNI_TRUE);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_minimap_1scan_MinimapScanGame_nativeSendResult(
        JNIEnv* env, jobject thiz, jboolean success)
{
    Log("MinimapScanGame JNI: nativeSendResult called, success=%d", success == JNI_TRUE ? 1 : 0);
    MedicineGame::SendMinimapScanResult(success == JNI_TRUE);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_nativeSendReanimAccept(
        JNIEnv* env, jclass clazz, jint patientId)
{
    if (!pNetGame)
    {
        Log("nativeSendReanimAccept: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_REANIM_ACCEPT);
    bsSend.Write((uint16_t)patientId);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("nativeSendReanimAccept: sent RPC_REANIM_ACCEPT, patientId=%d", (int)patientId);
}

void MedicineGame::CallHideDeathScreen()
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallHideDeathScreen: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "hideDeathScreen", "()V");
    if (!mid)
    {
        Log("CallHideDeathScreen: hideDeathScreen() not found");
        return;
    }

    env->CallStaticVoidMethod(s_SampClass, mid);
    Log("CallHideDeathScreen: Samp.hideDeathScreen() called");
}

void MedicineGame::CallOpenCallContact(const char* name, const char* number, int playerId)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallOpenCallContact: env or s_SampClass is null");
        return;
    }

    const char* finalName = name;
    char localNameBuf[24] = {0};

    if (!finalName || !finalName[0])
    {
        std::snprintf(localNameBuf, sizeof(localNameBuf), "Игрок %d", playerId);
        finalName = localNameBuf;
    }

    const char* finalPhone = number;
    char localPhoneBuf[32] = {0};

    if (!finalPhone || !finalPhone[0])
    {
        std::snprintf(localPhoneBuf, sizeof(localPhoneBuf), "55-55-55");
        finalPhone = localPhoneBuf;
    }

    jmethodID mid = env->GetStaticMethodID(
            s_SampClass,
            "showCallContactStatic",
            "(Ljava/lang/String;Ljava/lang/String;I)V"
    );
    if (!mid)
    {
        Log("CallOpenCallContact: showCallContactStatic() not found");
        return;
    }

    jstring jname = env->NewStringUTF(finalName);
    jstring jnum  = env->NewStringUTF(finalPhone);

    env->CallStaticVoidMethod(s_SampClass, mid, jname, jnum, (jint)playerId);

    env->DeleteLocalRef(jname);
    env->DeleteLocalRef(jnum);

    Log("CallOpenCallContact: showCallContactStatic name='%s', phone='%s', playerId=%d",
        finalName, finalPhone, playerId);
}

void MedicineGame::CallShowIncomingCall(const char* name, int playerId, bool incoming)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallShowIncomingCall: env or s_SampClass is null");
        return;
    }

    const char* finalName = name;
    char localNameBuf[24] = {0};

    if (!finalName || !finalName[0])
    {
        std::snprintf(localNameBuf, sizeof(localNameBuf), "Игрок %d", playerId);
        finalName = localNameBuf;
    }

    jmethodID mid = env->GetStaticMethodID(
            s_SampClass,
            "showIncomingCallStatic",
            "(Ljava/lang/String;IZ)V"
    );
    if (!mid)
    {
        Log("CallShowIncomingCall: showIncomingCallStatic() not found");
        return;
    }

    jstring jname = env->NewStringUTF(finalName);
    jboolean jincoming = incoming ? JNI_TRUE : JNI_FALSE;

    env->CallStaticVoidMethod(s_SampClass, mid, jname, (jint)playerId, jincoming);

    env->DeleteLocalRef(jname);

    Log("CallShowIncomingCall: name='%s', playerId=%d, incoming=%d",
        finalName, playerId, incoming ? 1 : 0);
}

void MedicineGame::CallVoiceCallConnected(int playerId)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallVoiceCallConnected: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(
            s_SampClass,
            "onIncomingCallConnectedStatic",
            "(I)V"
    );
    if (!mid)
    {
        Log("CallVoiceCallConnected: onIncomingCallConnectedStatic() not found");
        return;
    }

    env->CallStaticVoidMethod(s_SampClass, mid, (jint)playerId);
    Log("CallVoiceCallConnected: playerId=%d", playerId);
}

void MedicineGame::CallVoiceCallFinished(int playerId)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("CallVoiceCallFinished: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(
            s_SampClass,
            "hideIncomingCallStatic",
            "()V"
    );
    if (!mid)
    {
        Log("CallVoiceCallFinished: hideIncomingCallStatic() not found");
        return;
    }

    env->CallStaticVoidMethod(s_SampClass, mid);
    Log("CallVoiceCallFinished: hideIncomingCallStatic called (playerId=%d)", playerId);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_tablet_phone_CallContactScreen_nativeCallPlayer(
        JNIEnv* env, jobject thiz, jint targetPlayerId)
{
    if (!pNetGame)
    {
        Log("nativeCallPlayer: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_VOICE_CALL_REQUEST);
    bsSend.Write((uint16_t)targetPlayerId);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("nativeCallPlayer: sent RPC_VOICE_CALL_REQUEST, targetId=%d", (int)targetPlayerId);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_tablet_phone_CallContactScreen_nativeEndCall(
        JNIEnv* env, jobject thiz, jint targetPlayerId)
{
    if (!pNetGame)
    {
        Log("nativeEndCall: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_VOICE_CALL_END);
    bsSend.Write((uint16_t)targetPlayerId);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("nativeEndCall: sent RPC_VOICE_CALL_END, targetId=%d", (int)targetPlayerId);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_tablet_phone_IncomingCallOverlay_nativeAcceptCall(
        JNIEnv* env, jobject thiz, jint callerId)
{
    if (!pNetGame)
    {
        Log("nativeAcceptCall: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_VOICE_CALL_ACCEPT);
    bsSend.Write((uint16_t)callerId);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("nativeAcceptCall: sent RPC_VOICE_CALL_ACCEPT, callerId=%d", (int)callerId);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_tablet_phone_IncomingCallOverlay_nativeDeclineCall(
        JNIEnv* env, jobject thiz, jint callerId)
{
    if (!pNetGame)
    {
        Log("nativeDeclineCall: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_VOICE_CALL_END);
    bsSend.Write((uint16_t)callerId);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("nativeDeclineCall: sent RPC_VOICE_CALL_END, targetId=%d", (int)callerId);
}
