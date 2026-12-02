//
// Created by User on 04.12.2025.
//
#ifndef GTECH_BY_CROSS_DEATHSCREEN_H
#define GTECH_BY_CROSS_DEATHSCREEN_H

#include <jni.h>
#include "raknet/BitStream.h"

typedef unsigned short PLAYERID;

class DeathScreen
{
public:
    // Кэшируем ссылку на Samp.class и методы show/hide
    static void OnNativeInit(JNIEnv* env, jclass clazz);

    // Вызывается из обработчика кастомного RPC (RPC_DEATH_SCREEN_SHOW)
    static void ProcessRPC(RakNet::BitStream* bs);

    // Прямой вызов показа/скрытия (старый API)
    static void Show();   // дефолт: 30 сек, без VIP, без киллера
    static void Close();

    // Кнопки на экране смерти
    static void SendCallMedic();
    static void SendLoseConsciousness();

    // Хелпер из логики HP/нока
    static void OnStateUpdate(float hp, bool knocked);

    // Запоминаем последнего атакующего (из хука урона)
    static void SetLastAttacker(PLAYERID id, const char* name, int weaponId);

private:
    // Внутренний show с параметрами
    static void ShowInternal(uint32_t seconds,
                             bool hasVip,
                             PLAYERID killerId,
                             int weaponId,
                             const char* killerName);

    static JNIEnv* GetEnv();

    static jclass   s_SampClass;

    static PLAYERID s_LastAttackerId;
    static char     s_LastAttackerName[32 + 1];
    static int      s_LastWeaponId;
};

#endif //GTECH_BY_CROSS_DEATHSCREEN_H
