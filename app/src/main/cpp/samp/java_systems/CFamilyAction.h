//
// Created by August on 26.10.2025.
//

#pragma once
#ifndef GTECH_BY_CROSS_CFAMILYACTION_H
#define GTECH_BY_CROSS_CFAMILYACTION_H

#include <jni.h>
#include <string>

/**
 * CFamilyAction — JNI-обёртка для Java-класса com.criminal.moscow.gui.family.FamilyAction.
 *
 * Отвечает за открытие меню действий семьи (kick, invite, donate и т.п.).
 * Передаёт в Java:
 *   - название семьи
 *   - репутацию
 *   - деньги
 *   - skinId (для снапшота)
 *   - playerId (id игрока с сервера)
 */
class CFamilyAction
{
public:
    // === Управление ===
    static void Show(const char* name, int reputation, int money, int skinId, int playerId);
    static void Hide();

    // === Статус ===
    static bool bIsShow;

private:
    // === JNI ссылки ===
    static jobject jInstance;  // GlobalRef на созданный FamilyAction
    static jclass  jClass;     // GlobalRef на Java-класс

    // === Кэш значений (для reopen / update) ===
    static std::string sFamilyName;
    static int iFamilyReputation;
    static int iFamilyMoney;
    static int iFamilySkin;       // ✅ добавлено
    static int iPlayerId;         // ✅ добавлено
};

#endif // GTECH_BY_CROSS_CFAMILYACTION_H
