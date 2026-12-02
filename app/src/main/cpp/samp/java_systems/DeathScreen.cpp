// DeathScreen.cpp
#include "main.h"
#include "game/game.h"
#include "net/netgame.h"
#include "CJavaWrapper.h"
#include "DeathScreen.h"

extern CNetGame*     pNetGame;
extern CJavaWrapper* g_pJavaWrapper;

#define RPC_DEATH_SCREEN_SHOW        87
#define RPC_DEATH_CALL_MEDIC         88
#define RPC_DEATH_LOSE_CONSCIOUSNESS 89

jclass   DeathScreen::s_SampClass        = nullptr;
PLAYERID DeathScreen::s_LastAttackerId   = 0xFFFF;           // INVALID_PLAYER_ID
char     DeathScreen::s_LastAttackerName[32 + 1] = { 0 };
int      DeathScreen::s_LastWeaponId     = 0;

JNIEnv* DeathScreen::GetEnv()
{
    if (!g_pJavaWrapper) return nullptr;
    return g_pJavaWrapper->GetEnv();
}

void DeathScreen::OnNativeInit(JNIEnv* env, jclass clazz)
{
    if (!env) return;

    if (s_SampClass)
    {
        env->DeleteGlobalRef(s_SampClass);
        s_SampClass = nullptr;
    }

    s_SampClass = static_cast<jclass>(env->NewGlobalRef(clazz));
    Log("DeathScreen::OnNativeInit: Samp class cached");
}

void DeathScreen::SetLastAttacker(PLAYERID id, const char* name, int weaponId)
{
    s_LastAttackerId   = id;
    s_LastWeaponId     = weaponId;

    if (name)
    {
        strncpy(s_LastAttackerName, name, 32);
        s_LastAttackerName[32] = '\0';
    }
    else
    {
        s_LastAttackerName[0] = '\0';
    }

    Log("DeathScreen::SetLastAttacker: id=%d, weapon=%d, name='%s'",
        id, weaponId, s_LastAttackerName);
}

// --- ВНУТРЕННИЙ show с параметрами ---
void DeathScreen::ShowInternal(uint32_t seconds,
                               bool hasVip,
                               PLAYERID killerId,
                               int weaponId,
                               const char* killerName)
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("DeathScreen::ShowInternal: env or s_SampClass is null");
        return;
    }

    // static void Samp.showDeathScreen(int seconds, boolean vip,
    //                                  String killer, int killerId, int weaponId)
    jmethodID mid = env->GetStaticMethodID(
            s_SampClass,
            "showDeathScreen",
            "(IZLjava/lang/String;II)V"
    );

    if (!mid)
    {
        Log("DeathScreen::ShowInternal: showDeathScreen(int,boolean,String,int,int) not found");
        return;
    }

    jstring jKiller = nullptr;
    if (killerName && killerName[0] != '\0')
        jKiller = env->NewStringUTF(killerName);

    char buf[192];
    snprintf(buf, sizeof(buf),
             "DeathScreen::ShowInternal: seconds=%u vip=%d killer='%s' id=%d weapon=%d",
             seconds, hasVip ? 1 : 0, killerName ? killerName : "",
             (int)killerId, weaponId);
    Log(buf);

    env->CallStaticVoidMethod(
            s_SampClass,
            mid,
            (jint)seconds,
            (jboolean)hasVip,
            jKiller,
            (jint)killerId,
            (jint)weaponId
    );

    if (jKiller)
        env->DeleteLocalRef(jKiller);
}

// Старый API: без параметров (на всякий случай)
void DeathScreen::Show()
{
    Log("DeathScreen::Show: default call (30s, no VIP, no killer)");
    ShowInternal(30, false, 0xFFFF, 0, "");
}

void DeathScreen::Close()
{
    JNIEnv* env = GetEnv();
    if (!env || !s_SampClass)
    {
        Log("DeathScreen::Close: env or s_SampClass is null");
        return;
    }

    jmethodID mid = env->GetStaticMethodID(s_SampClass, "hideDeathScreen", "()V");
    if (!mid)
    {
        Log("DeathScreen::Close: hideDeathScreen() not found");
        return;
    }

    Log("DeathScreen::Close: call Samp.hideDeathScreen()");
    env->CallStaticVoidMethod(s_SampClass, mid);
}

void DeathScreen::ProcessRPC(RakNet::BitStream* bs)
{
    Log("DeathScreen::ProcessRPC: enter (RPC_DEATH_SCREEN_SHOW)");

    uint32_t seconds = 30;
    bool hasVip = false;
    char killer[32 + 1];
    killer[0] = '\0';

    if (bs)
    {
        // формат как в Pawn:
        // uint32 seconds
        // bool   hasVip
        // uint8  len
        // len байт ника
        if (!bs->Read(seconds))
            seconds = 30;

        if (!bs->Read(hasVip))
            hasVip = false;

        uint8_t len = 0;
        if (!bs->Read(len))
            len = 0;

        if (len > 32) len = 32;

        for (uint8_t i = 0; i < len; ++i)
        {
            char c = 0;
            if (!bs->Read(c))
                c = 0;
            killer[i] = c;
        }
        killer[len] = '\0';
    }

    // если сервер прислал пусто — берём из кэша (последний, кто бил нас)
    if (killer[0] == '\0' && s_LastAttackerName[0] != '\0')
    {
        strncpy(killer, s_LastAttackerName, 32);
        killer[32] = '\0';
        Log("DeathScreen::ProcessRPC: server killer empty, use cached '%s'", killer);
    }

    PLAYERID killerId = s_LastAttackerId;
    int weaponId      = s_LastWeaponId;

    ShowInternal(seconds, hasVip, killerId, weaponId, killer);
}

void DeathScreen::SendCallMedic()
{
    if (!pNetGame)
    {
        Log("DeathScreen::SendCallMedic: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_DEATH_CALL_MEDIC);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("DeathScreen::SendCallMedic: sent RPC_DEATH_CALL_MEDIC");
}

void DeathScreen::SendLoseConsciousness()
{
    if (!pNetGame)
    {
        Log("DeathScreen::SendLoseConsciousness: pNetGame is null");
        return;
    }

    RakNet::BitStream bsSend;
    bsSend.Write((uint8_t)ID_CUSTOM_RPC);
    bsSend.Write((uint32_t)RPC_DEATH_LOSE_CONSCIOUSNESS);

    pNetGame->GetRakClient()->Send(&bsSend, HIGH_PRIORITY, RELIABLE_ORDERED, 0);
    Log("DeathScreen::SendLoseConsciousness: sent RPC_DEATH_LOSE_CONSCIOUSNESS");
}

void DeathScreen::OnStateUpdate(float hp, bool knocked)
{
    bool shouldShow = (hp <= 0.1f) || knocked;

    char buf[96];
    snprintf(buf, sizeof(buf),
             "DeathScreen::OnStateUpdate: hp=%.2f knocked=%d shouldShow=%d",
             hp, knocked ? 1 : 0, shouldShow ? 1 : 0);
    Log(buf);

    if (shouldShow)
        Show();
    else
        Close();
}

// JNI связка с Java остаётся как у тебя
extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_nativeInitDeathScreen(JNIEnv* env, jclass clazz)
{
    DeathScreen::OnNativeInit(env, clazz);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_death_1screen_DeathScreenManager_nativeCallMedic(
        JNIEnv* env, jobject thiz)
{
    DeathScreen::SendCallMedic();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_death_1screen_DeathScreenManager_nativeLoseConsciousness(
        JNIEnv* env, jobject thiz)
{
    DeathScreen::SendLoseConsciousness();
}
