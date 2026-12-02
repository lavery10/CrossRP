#include <jni.h>
#include "MobileSettings.h"
#include "util/patch.h"
#include "game/GPS.h"
#include "CSettings.h"

MobileSettings* CMobileSettings::settings;

void CMobileSettings::InjectHooks() {
    //CHook::Write(g_libGTASA + 0x00679A3C, &ms_MobileSettings);
    const uintptr_t baseAddress = reinterpret_cast<uintptr_t>(g_libGTASA) + (VER_x32 ? 0x6E03FC : 0x8BEB38);
    settings = reinterpret_cast<MobileSettings*>(baseAddress);
}

extern "C"
{
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_mobilemenu_adapter_SettingsAdapter_setSetting(JNIEnv *env, jobject thiz, jint id, jint value) {
    Log("setSetting: id %d | value %d", id, value);
    switch (id) {
        case 37:
            GPS::enable3D = value;
            break;
        case 38:
            CSettings::m_Settings.iSky = value;
            break;
        case 39:
            break;
        case 40:
            break;
        case 41:
            break;
        case 42:
            break;
        case 43:
            break;
        case 44:
            break;
        case 45:
            break;
        default:
            CMobileSettings::settings[id].value = value;
    }
}
JNIEXPORT int JNICALL
Java_com_criminal_moscow_gui_mobilemenu_adapter_SettingsAdapter_getSetting(JNIEnv *env, jobject thiz, jint id) {
    return CMobileSettings::settings[id].value;
}
JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_mobilemenu_SettingsMenuManager_saveSettings(JNIEnv *env, jobject thiz) {
    CHook::CallFunction<void>("_Z17Menu_SaveSettingsv");
    CSettings::save();
}
}