//
// Created by traw-GG on 14.07.2025.
//

#pragma once
#include "game/common.h"

/*
Setting[0]: Name=MOB_VS, Type=0// Спецэффекты / 0 - Низко / 1 - Средне / 2 - Высоко / 3 - Максимум (int)
Setting[1]: Name=MOB_RES, Type=1/// Разрешение / 0 - 100 (int)
Setting[2]: Name=MOB_DD, Type=1/// Дальность прорисовки 0 - 100 (int)
Setting[3]: Name=FEC_STE, Type=0 // Сенсорный руль / 0 - 2
Setting[4]: Name=MOB_TRA, Type=0
Setting[5]: Name=MOB_SH, Type=0/// Тени / 0 - Выкл / 1 - Классика / 2 - Дополнительные (int)
Setting[6]: Name=MOB_TAR, Type=0
Setting[7]: Name=CAR_REF, Type=0///Отражение машин / 0 - Выкл / 1 - Низкие / 2 - Детализированные / 3 - Максимальные
Setting[8]: Name=MOB_ACC, Type=0// Аксилерометр / 0 - 2
Setting[9]: Name=FEC_TOU, Type=0 // расскладка сенсоров / 0 - Классика / 1- адаптивные
Setting[10]: Name=MOB_CAM, Type=0 // camera высота / 0 - 1
Setting[11]: Name=FEA_SFX, Type=1 // Спец эффекты звука
Setting[12]: Name=FEA_MUS, Type=1 // Радио
Setting[13]: Name=FEA_ART, Type=0  // сенсорный руль
Setting[14]: Name=FEA_RSS, Type=0 //бьемный звук
Setting[15]: Name=FEC_ILU, Type=0// инверсия камеры (вида) 0-1
Setting[16]: Name=FED_BRI, Type=1///Яркость / 0 - 100 (int)
Setting[17]: Name=FEH_LAN, Type=0
Setting[18]: Name=MOB_BIK, Type=0 // Аналоговый контроль / 0 - 1
Setting[19]: Name=MOB_HUD, Type=0 //
Setting[20]: Name=MOB_SIM, Type=1
Setting[21]: Name=MOB_CIN, Type=0
Setting[22]: Name=MOB_DEB, Type=0
Setting[23]: Name=MOB_ANA, Type=1// прицеливание
Setting[24]: Name=MOB_SUB, Type=0// субтитры
Setting[25]: Name=MOB_JYX, Type=1
Setting[26]: Name=MOB_JYY, Type=1
Setting[27]: Name=MOB_TW1, Type=1
Setting[28]: Name=MOB_TW2, Type=1
Setting[29]: Name=MOB_VIB, Type=0
Setting[30]: Name=FEM_FRM, Type=0
Setting[31]: Name=MOB_MSX, Type=1
Setting[32]: Name=MOB_MSY, Type=1
Setting[33]: Name=FEA_HRF, Type=0
Setting[34]: Name=FEA_CSC, Type=0
Setting[35]: Name=MOB_ATC, Type=0
Setting[36]: Name=FEA_RPK, Type=0

 */
enum eMobileSettings : int32 {
    MS_Visuals = 0x0,
    MS_Resolution = 0x1,
    MS_DrawDistance = 0x2,
    MS_SteerType = 0x3,
    MS_Traffic = 0x4,
    MS_Shadows = 0x5,
    MS_Targeting = 0x6,
    MS_CarReflections = 0x7,
    MS_Accelerometer = 0x8,
    MS_TouchLayout = 0x9,
    MS_CamHeight = 0xA,
    MS_SFXVolume = 0xB,
    MS_MusicVolume = 0xC,
    MS_Autotune = 0xD,
    MS_DefaultStation = 0xE,
    MS_InvertLook = 0xF,
    MS_Brightness = 0x10,
    MS_Language = 0x11,
    MS_BikeControl = 0x12,
    MS_HUD = 0x13,
    MS_SimulationSpeed = 0x14,
    MS_CinematicCam = 0x15,
    MS_DebugCam = 0x16,
    MS_SteerAnalogScale = 0x17,
    MS_Subtitles = 0x18,
    MS_JoypadLookX = 0x19,
    MS_JoypadLookY = 0x1A,
    MS_TweakAnalogLow = 0x1B,
    MS_TweakAnalogLowMax = 0x1C,
    MS_VibrationFeedback = 0x1D,
    MS_FrameLimiter = 0x1E,
    MS_MouseSensitivityX = 0x1F,
    MS_MouseSensitivityY = 0x20,
    MS_HRTF = 0x21,
    MS_XBOXControlScheme = 0x22,
    MS_AutoClimb = 0x23,
    MS_ReplayKit = 0x24,
    MS_MAX = 0x25
};

enum SettingType {
    TYPE_INTEGER = 0,
    TYPE_FLOAT = 1,
    TYPE_BOOL = 2,
    TYPE_UNKNOWN = 3
};

#pragma pack(push, 4)
struct MobileSettings
{
    char* name;           //0x0
    char* values;         // 0x4
    int value;            // 0x8
    int defaultValue;     // 0xC
    int min;              // 0x10
    int max;              // 0x14
    unsigned char visible;// 0x18
    SettingType type; //0x1C
};

class CMobileSettings {
public:
    static void InjectHooks();

    static MobileSettings* settings;

    static inline MobileSettings ms_MobileSettings[eMobileSettings::MS_MAX];
};