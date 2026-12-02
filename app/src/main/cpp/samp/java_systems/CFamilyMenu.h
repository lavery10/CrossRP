//
// Created by August on 26.10.2025.
//

#pragma once
#ifndef GTECH_BY_CROSS_CFAMILYMENU_H
#define GTECH_BY_CROSS_CFAMILYMENU_H

#include <jni.h>
#include <string>

/**
 * CFamilyMenu — JNI-обёртка для Java-класса com.criminal.moscow.gui.family.FamilyMenu.
 *
 * Используется нативной частью клиента для:
 *  - показа / скрытия меню семьи
 *  - обновления данных UI без пересоздания объекта
 *  - передачи skinId и playerId в Java
 */
class CFamilyMenu {
public:
    // === Управление меню ===
    static void show(const char* name, int balance, int reputation);                                 // без skinId/playerId
    static void show(const char* name, int balance, int reputation, int skinId);                     // со skinId
    static void show(const char* name, int balance, int reputation, int skinId, int playerId);       // ✅ full версия
    static void hide();                                                                              // скрыть с анимацией
    static void destroy();                                                                           // удалить JNI ссылки

    // === JNI ссылки ===
    static jobject j_family_menu;   // глобальная ссылка на текущий объект FamilyMenu
    static jclass  j_class;         // глобальная ссылка на Java-класс FamilyMenu

    // === Статус ===
    static bool bIsShow;            // true — меню в данный момент показано

    // === Кэш значений (используется при повторном вызове без RPC) ===
    static std::string sFamilyName;
    static int iFamilyBalance;
    static int iFamilyReputation;
    static int iFamilySkin;         // skinId персонажа
    static int iPlayerId;           // id игрока, полученный от сервера
};

// ===== JNI функции =====

// Java → C++: Инициализация FamilyMenu (передаёт instance)
extern "C" JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_family_FamilyMenu_init(JNIEnv* env, jobject /*unused*/, jobject instance);

// Java → C++: Нажатие по кнопке "Назад / Закрыть"
extern "C" JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_family_FamilyMenu_nativeHide(JNIEnv* env, jobject thiz);

#endif // GTECH_BY_CROSS_CFAMILYMENU_H
