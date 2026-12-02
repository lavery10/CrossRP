#include "main.h"
#include "MobileMenu.h"
#include "patch.h"
#include "CJavaWrapper.h"
#include "java_systems/CHUD.h"

bool m_bCloseMap = false;
bool m_bInitForMap = false;

jobject MobileMenu::thiz = nullptr;

void (*MobileMenu_InitForPause)(uintptr_t* thiz);
void MobileMenu_InitForPause_hook(uintptr_t* thiz)
{
    if (m_bInitForMap) {
        MobileMenu_InitForPause(thiz);
        *(uint8_t*)((uintptr_t)thiz + 0x6D) = 1;
        return;
    }

    JNIEnv* env = g_pJavaWrapper->GetEnv();
    if (!env || !MobileMenu::thiz) return;

    jclass cls = env->GetObjectClass(MobileMenu::thiz);
    jmethodID show = env->GetMethodID(cls, "show", "()V");

    if (!show) {
        Log("PauseManager.show() NOT FOUND");
        return;
    }

    env->CallVoidMethod(MobileMenu::thiz, show);
}

void (*MobileMenu_Update)(uintptr_t* thiz);
void MobileMenu_Update_hook(uintptr_t* thiz)
{
    if (m_bInitForMap) {
        CHook::CallFunction<void>("_ZN10MobileMenu12InitForPauseEv", (g_libGTASA + 0x6E0074));
        m_bInitForMap = false;
    }

    if (m_bCloseMap) {
        CHook::CallFunction<void>("_ZN14MainMenuScreen8OnResumeEv");
        m_bCloseMap = false;
        CHUD::toggleAll(false);
    }

    MobileMenu_Update(thiz);
}

void MobileMenu::InjectMobileMenuHooks()
{
    CHook::HookFunc("_ZN10MobileMenu12InitForPauseEv",
                    &MobileMenu_InitForPause_hook,
                    &MobileMenu_InitForPause);

    CHook::HookFunc("_ZN10MobileMenu6UpdateEv",
                    &MobileMenu_Update_hook,
                    &MobileMenu_Update);
}

extern "C" {

JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_mobilemenu_PauseManager_initPause(
        JNIEnv* env, jobject thiz)
{
    MobileMenu::thiz = env->NewGlobalRef(thiz);
}

JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_mobilemenu_PauseManager_initMap(
        JNIEnv*, jobject)
{
    m_bInitForMap = true;
}

JNIEXPORT void JNICALL
Java_com_criminal_moscow_gui_mobilemenu_PauseManager_closeMap(
        JNIEnv*, jobject)
{
    m_bCloseMap = true;
}

}
