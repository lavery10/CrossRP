#include <fcntl.h>
#include <unistd.h>

#include <jni.h>
#include <android/log.h>
#include <ucontext.h>
#include <pthread.h>

#include "main.h"
#include "game/game.h"
#include "game/RW/RenderWare.h"
#include "net/netgame.h"
#include "chatwindow.h"
#include "playertags.h"
#include "keyboard.h"
#include "CSettings.h"
#include "java_systems/CHUD.h"
#include "CLoader.h"
#include "str_obfuscator_no_template.hpp"

#include "crashlytics.h"

#include <netdb.h>
#include <netinet/in.h>
#include <arpa/inet.h>

uintptr_t g_libGTASA = 0;
uintptr_t g_libSAMP = 0;
char *g_pszStorage = nullptr;

#include "CServerManager.h"
#include "CLocalisation.h"
#include "java_systems/CHUD.h"
#include "java_systems/CInventory.h"
#include "gui/gui.h"

const cryptor::string_encryptor encLib = cryptor::create("libsamp.so", 11);

void CrashLog(const char *fmt, ...);
extern volatile int g_procStep;

bool g_bIsTestMode = false;
int h_int;

CGame *pGame = nullptr;
CNetGame *pNetGame = nullptr;
CPlayerTags *pPlayerTags = nullptr;
CGUI *pGUI = nullptr;

static bool g_launcherMode = false;
static bool g_connectRequested = false;
static bool g_launcherSceneApplied = false;
static bool g_launcherCameraForced = false;

static float g_launcherX = -2385.4465f;
static float g_launcherY =  1853.7846f;
static float g_launcherZ =   50.1336f;

static float g_launcherRot = 90.0f;

static const unsigned int kLauncherSkinId = 9;
static int g_iLauncherDesiredSkin = (int)kLauncherSkinId;
static int g_iLauncherLastAppliedSkin = -1;

static const float kCamOffsetX = -4.0f;
static const float kCamOffsetY = 3.2f;
static const float kCamOffsetZ = 0.65f;

static bool  g_launcherCamOverride = false;
static float g_launcherCamX = 0.0f;
static float g_launcherCamY = 0.0f;
static float g_launcherCamZ = 0.0f;
static float g_launcherLookX = 0.0f;
static float g_launcherLookY = 0.0f;
static float g_launcherLookZ = 0.0f;

static inline int ClampSkin(int s)
{
    if(s < 0 || s > 311) return (int)kLauncherSkinId;
    return s;
}

static void SetupLauncherCamera()
{

    ScriptCommand(&restore_camera);

    float camX, camY, camZ;
    float lookX, lookY, lookZ;

    if(g_launcherCamOverride)
    {
        camX = g_launcherCamX;
        camY = g_launcherCamY;
        camZ = g_launcherCamZ;

        lookX = g_launcherLookX;
        lookY = g_launcherLookY;
        lookZ = g_launcherLookZ;
    }
    else
    {
        camX = g_launcherX + kCamOffsetX;
        camY = g_launcherY + kCamOffsetY;
        camZ = g_launcherZ + kCamOffsetZ;

        lookX = g_launcherX;
        lookY = g_launcherY;
        lookZ = g_launcherZ + 1.0f;
    }

    ScriptCommand(&set_camera_position, camX, camY, camZ, 0.0f, 0.0f, 0.0f);
    ScriptCommand(&point_camera, lookX, lookY, lookZ, 2);
}

static void ApplyLauncherScene()
{
    if(!g_launcherMode || !pGame) return;

    CPlayerPed *pPlayer = pGame->FindPlayerPed();
    if(!pPlayer) return;

    // Ставим персонажа/скин один раз и поддерживаем при необходимости.
    if(!g_launcherSceneApplied)
    {
        pPlayer->TeleportTo(g_launcherX, g_launcherY, g_launcherZ);
        pPlayer->SetRotation(g_launcherRot);

        int skinId = ClampSkin(g_iLauncherDesiredSkin);
        pPlayer->SetModelIndex(skinId);
        g_iLauncherLastAppliedSkin = skinId;

        g_launcherSceneApplied = true;
    }
    else
    {
        int desiredSkin = ClampSkin(g_iLauncherDesiredSkin);
        if(desiredSkin != g_iLauncherLastAppliedSkin)
        {
            pPlayer->SetModelIndex(desiredSkin);
            g_iLauncherLastAppliedSkin = desiredSkin;
        }

        // На некоторых сборках/скриптах ротация может слетать — удерживаем.
        pPlayer->SetRotation(g_launcherRot);
    }

    // Камеру держим каждый тик, иначе GTA может перехватывать её.
    SetupLauncherCamera();
}

void InstallSpecialHooks();
void InitRenderWareFunctions();
void ApplyInGamePatches();
void ApplyPatches_level0();
void MainLoop();

#ifdef GAME_EDITION_CR
extern uint16_t g_usLastProcessedModelIndexAutomobile;
extern int g_iLastProcessedModelIndexAutoEnt;
#endif

extern int g_iLastProcessedSkinCollision;
extern int g_iLastProcessedEntityCollision;

extern char g_bufRenderQueueCommand[200];
extern uintptr_t g_dwRenderQueueOffset;

void PrintBuildCrashInfo()
{
    CrashLog("Build times: %s %s", __TIME__, __DATE__);
    CrashLog("Last processed auto and entity: %d %d", g_usLastProcessedModelIndexAutomobile, g_iLastProcessedModelIndexAutoEnt);
    CrashLog("Last processed skin and entity: %d %d", g_iLastProcessedSkinCollision, g_iLastProcessedEntityCollision);
}

#include <sstream>
#include "vendor/bass/bass.h"
#include "gui/CFontRenderer.h"
#include "util/CJavaWrapper.h"
#include "CDebugInfo.h"

void InitSAMP(JNIEnv *pEnv, jobject thiz) {
    Log("WEIKTON GAMES LTD.");
    Log("Initializing SAMP..");

    CLoader::loadSetting();

    g_pJavaWrapper = new CJavaWrapper(pEnv, thiz);

    g_pJavaWrapper->StartSamp(5);
    CLoader::initCrashLytics();

    CWeaponsOutFit::ParseDatFile();
}

void InitInMenu() {
    pGame = new CGame();

    pGame->InitInMenu();

    pGUI = new CGUI();
    CKeyBoard::init();
    pPlayerTags = new CPlayerTags();
    CFontRenderer::Initialise();
}

#include <unistd.h> // system api
#include <sys/mman.h>
#include <cassert> // assert()
#include <dlfcn.h> // dlopen

bool unique_library_handler(const char *library) {
    Dl_info info;
    if (dladdr(__builtin_return_address(0), &info) != 0) {
        void *current_library_addr = dlopen(info.dli_fname, RTLD_NOW);
        if (!current_library_addr)
            return false;

        if (dlopen(library, RTLD_NOW) != current_library_addr)
            return false;
    }
    return true;
}

#include "net/CUDPSocket.h"
#include "CDebugInfo.h"
#include "game/Models/ModelInfo.h"
#include "util/CStackTrace.h"
#include "voice/Plugin.h"

void MainLoop() {
    if (pGame->bIsGameExiting)return;

    static bool bNetworkInited = false;
    if (!CGame::bIsGameInited) {

        pGame->InitInGame();
        pGame->SetMaxStats();

        Plugin::OnPluginLoad();
        Plugin::OnSampLoad();
        LogVoice("[dbg:samp:load] : module loading...");

        for(const auto& loadCallback : Samp::loadCallbacks)
        {
            if(loadCallback != nullptr)
                loadCallback();
        }

        Samp::loadStatus = true;
        LogVoice("[dbg:samp:load] : module loaded");

        CPlayerPed *pPlayer = pGame->FindPlayerPed();
        pPlayer->TogglePlayerControllable(false);
        *(uint8_t *)(g_libGTASA + (VER_x32 ? 0x819D88 : 0x9FF3A8)) = 0;

        CGame::bIsGameInited = true;

        if(g_launcherMode)
        {
            ApplyLauncherScene();
        }

        return;
    }

    if (!pNetGame)
    {
        if(g_launcherMode)
        {
            *(uint8_t *)(g_libGTASA + (VER_x32 ? 0x819D88 : 0x9FF3A8)) = 0;
        }
        else
        {
            CHUD::Render();
        }

        if(g_launcherMode)
        {
            ApplyLauncherScene();
            pGame->SetWorldWeather(12);
            return;
        }

        if(g_connectRequested && strlen(CSettings::m_Settings.szNickName) > 3)
        {
            pNetGame = new CNetGame(
                    "5.182.4.101",
                    6345,
                    CSettings::m_Settings.szNickName,
                    CSettings::m_Settings.szPassword);
            bNetworkInited = true;
            g_connectRequested = false;
            Log("InitInGame() end");
        }

        return;
    }

    pNetGame->Process();
}

extern int g_iLastRenderedObject;
char g_iLastBlock[512];

void PrintSymbols(void *pc, void *lr) {
    Dl_info info_pc, info_lr;
    if (dladdr(pc, &info_pc) != 0) {
        CrashLog("PC: %s", info_pc.dli_sname);
    }
    if (dladdr(lr, &info_lr) != 0) {
        CrashLog("LR: %s", info_lr.dli_sname);
    }
}


void CrashLog(const char *fmt, ...);
static void DumpMaps(ucontext_t* c) {
#if defined(__aarch64__)
    uintptr_t pc = c->uc_mcontext.pc;
    CrashLog("x0=%llx x1=%llx x2=%llx x3=%llx",
      (unsigned long long)c->uc_mcontext.regs[0],
      (unsigned long long)c->uc_mcontext.regs[1],
      (unsigned long long)c->uc_mcontext.regs[2],
      (unsigned long long)c->uc_mcontext.regs[3]);
    FILE* f = fopen("/proc/self/maps", "r");
    if (!f) return;
    char line[512];
    while (fgets(line, sizeof(line), f)) {
        unsigned long long a = 0, b = 0;
        if (sscanf(line, "%llx-%llx", &a, &b) == 2
            && pc >= a && pc < b)
            CrashLog("MAP %s", line);
    }
    fclose(f);
    uintptr_t sb = g_libGTASA + 0xb041b8;
    CrashLog("vstore cnt=%d vt0=%llx vt1=%llx",
      *(int*)sb,
      *(unsigned long long*)(sb + 8),
      *(unsigned long long*)(sb + 8 + 1712));
    CrashLog("ent=%llx modelIdx=%d",
      (unsigned long long)c->uc_mcontext.regs[19],
      (int)*(short*)(c->uc_mcontext.regs[19] + 0x32));
    CrashLog("procStep=%d", g_procStep);
#endif
}
struct sigaction act_old;
struct sigaction act1_old;
struct sigaction act2_old;
struct sigaction act3_old;
struct sigaction act4_old;

void handler(int signum, siginfo_t *info, void* contextPtr)
{
    ucontext* context = (ucontext_t*)contextPtr;

    if(info->si_signo == SIGSEGV)
    {
        CrashLog("SIGSEGV | Fault address: %p", info->si_addr);

        #if defined(__aarch64__)
        CrashLog("PC rel libGTASA: 0x%llx  LR rel: 0x%llx", (unsigned long long)(context->uc_mcontext.pc - g_libGTASA), (unsigned long long)(context->uc_mcontext.regs[30] - g_libGTASA));
#endif
        DumpMaps(context);
        PRINT_CRASH_STATES(context);

        CStackTrace::printBacktrace();
    }

    if (act_old.sa_sigaction)
    {
        act_old.sa_sigaction(signum, info, contextPtr);
    }

    return;
}

void handler1(int signum, siginfo_t *info, void* contextPtr)
{
    ucontext* context = (ucontext_t*)contextPtr;

    if(info->si_signo == SIGABRT)
    {
        CrashLog("SIGABRT | Fault address: %p", info->si_addr);

        #if defined(__aarch64__)
        CrashLog("PC rel libGTASA: 0x%llx  LR rel: 0x%llx", (unsigned long long)(context->uc_mcontext.pc - g_libGTASA), (unsigned long long)(context->uc_mcontext.regs[30] - g_libGTASA));
#endif
        DumpMaps(context);
        PRINT_CRASH_STATES(context);

        CStackTrace::printBacktrace();
    }

    if (act1_old.sa_sigaction)
    {
        act1_old.sa_sigaction(signum, info, contextPtr);
    }

    return;
}

void handler2(int signum, siginfo_t *info, void* contextPtr)
{
    ucontext* context = (ucontext_t*)contextPtr;

    if(info->si_signo == SIGFPE)
    {
        CrashLog("SIGFPE | Fault address: %p", info->si_addr);

        #if defined(__aarch64__)
        CrashLog("PC rel libGTASA: 0x%llx  LR rel: 0x%llx", (unsigned long long)(context->uc_mcontext.pc - g_libGTASA), (unsigned long long)(context->uc_mcontext.regs[30] - g_libGTASA));
#endif
        DumpMaps(context);
        PRINT_CRASH_STATES(context);

        CStackTrace::printBacktrace();
    }

    if (act2_old.sa_sigaction)
    {
        act2_old.sa_sigaction(signum, info, contextPtr);
    }

    return;
}

void handler3(int signum, siginfo_t *info, void* contextPtr)
{
    ucontext* context = (ucontext_t*)contextPtr;

    if(info->si_signo == SIGBUS)
    {
        CrashLog("SIGBUS | Fault address: %p", info->si_addr);

        #if defined(__aarch64__)
        CrashLog("PC rel libGTASA: 0x%llx  LR rel: 0x%llx", (unsigned long long)(context->uc_mcontext.pc - g_libGTASA), (unsigned long long)(context->uc_mcontext.regs[30] - g_libGTASA));
#endif
        DumpMaps(context);
        PRINT_CRASH_STATES(context);

        CStackTrace::printBacktrace();
    }

    if (act3_old.sa_sigaction)
    {
        act3_old.sa_sigaction(signum, info, contextPtr);
    }

    return;
}

void handler4(int signum, siginfo_t *info, void* contextPtr)
{
    ucontext* context = (ucontext_t*)contextPtr;

    if(info->si_signo == SIGILL)
    {
        CrashLog("SIGILL | Fault address: %p", info->si_addr);

        #if defined(__aarch64__)
        CrashLog("PC rel libGTASA: 0x%llx  LR rel: 0x%llx", (unsigned long long)(context->uc_mcontext.pc - g_libGTASA), (unsigned long long)(context->uc_mcontext.regs[30] - g_libGTASA));
#endif
        DumpMaps(context);
        PRINT_CRASH_STATES(context);

        CStackTrace::printBacktrace();
    }

    if (act4_old.sa_sigaction)
    {
        act4_old.sa_sigaction(signum, info, contextPtr);
    }

    return;
}

extern "C"
{
JavaVM *javaVM = nullptr;
JavaVM *alcGetJavaVM(void) {
    return javaVM;
}
}

#include "CFPSFix.h"
#include "util/patch.h"
#include "CLoader.h"
#include "MaterialText.h"
#include "game/multitouch.h"
#include "voice/Header.h"

CFPSFix g_fps;

void (*ANDRunThread)(void *a1);

void ANDRunThread_hook(void *a1) {
    g_fps.PushThread(gettid());

    ANDRunThread(a1);
}

jint JNI_OnLoad(JavaVM *vm, void *reserved) {
    javaVM = vm;
    g_libGTASA = CUtil::FindLib("libGTASA.so");
    g_libSAMP = CUtil::FindLib("libsamp.so");

    if (g_libGTASA == 0) {
        Log("ERROR: libGTASA.so address not found!");
        return 0;
    }
    Log("libGTASA.so image base address: 0x%X", g_libGTASA);

    CLoader::initJavaClasses(vm);

    CHook::Lib = dlopen("libGTASA.so", 1);

    InstallSpecialHooks();
    InitRenderWareFunctions();
    MultiTouch::initialize();
    ApplyPatches_level0();

    CLoader::loadBassLib();

    struct sigaction act;
    act.sa_sigaction = handler;
    sigemptyset(&act.sa_mask);
    act.sa_flags = SA_SIGINFO;
    sigaction(SIGSEGV, &act, &act_old);

    struct sigaction act1;
    act1.sa_sigaction = handler1;
    sigemptyset(&act1.sa_mask);
    act1.sa_flags = SA_SIGINFO;
    sigaction(SIGABRT, &act1, &act1_old);

    struct sigaction act2;
    act2.sa_sigaction = handler2;
    sigemptyset(&act2.sa_mask);
    act2.sa_flags = SA_SIGINFO;
    sigaction(SIGFPE, &act2, &act2_old);

    struct sigaction act3;
    act3.sa_sigaction = handler3;
    sigemptyset(&act3.sa_mask);
    act3.sa_flags = SA_SIGINFO;
    sigaction(SIGBUS, &act3, &act3_old);

    struct sigaction act4;
    act4.sa_sigaction = handler4;
    sigemptyset(&act4.sa_mask);
    act4.sa_flags = SA_SIGINFO;
    sigaction(SIGILL, &act4, &act4_old);

    return JNI_VERSION_1_6;
}

void Log(const char *fmt, ...) {
    char buffer[512];

    memset(buffer, 0, sizeof(buffer));

    va_list arg;
    va_start(arg, fmt);
    vsnprintf(buffer, sizeof(buffer), fmt, arg);
    va_end(arg);

    firebase::crashlytics::Log(buffer);
    __android_log_write(ANDROID_LOG_INFO, "AXL", buffer);

    //if(pDebug) pDebug->AddMessage(buffer);
    static FILE *flLog = nullptr;

    if (flLog == nullptr && g_pszStorage != nullptr) {
        sprintf(buffer, "%slog.txt", g_pszStorage);
        flLog = fopen(buffer, "a");
    }

    if (flLog == nullptr) return;
    fprintf(flLog, "%s\n", buffer);
    fflush(flLog);

    return;
}

void CrashLog(const char *fmt, ...) {
    char msg[512];
    memset(msg, 0, sizeof(msg));
    va_list arg;
    va_start(arg, fmt);
    vsnprintf(msg, sizeof(msg), fmt, arg);
    va_end(arg);

    __android_log_write(ANDROID_LOG_FATAL, "AXL", msg);

    static int fd = -1;
    if (fd < 0) {
        char path[512];
        const char* base = g_pszStorage ? g_pszStorage : "/storage/emulated/0/Android/data/com.criminal.moscow/files/";
        snprintf(path, sizeof(path), "%scrash_log.log", base);
        fd = open(path, O_WRONLY | O_CREAT | O_APPEND, 0644);
    }
    if (fd >= 0) {
        write(fd, msg, strlen(msg));
        write(fd, "\n", 1);
        fsync(fd);
    }
}
uint32_t GetTickCount() {
    struct timeval tv;
    gettimeofday(&tv, nullptr);
    return (tv.tv_sec * 1000 + tv.tv_usec / 1000);
}
void ApplyFPSPatch(uint8_t fps);

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_initSAMP(JNIEnv *env, jobject thiz, jfloat maxfps) {
    CSettings::maxFps = (int)maxfps;
    ApplyFPSPatch(CSettings::maxFps);
    g_pJavaWrapper = new CJavaWrapper(env, thiz);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_nativeEnableLauncherMode(JNIEnv *env, jclass clazz, jint enable)
{
    const bool newMode = (enable != 0);
    if(g_launcherMode == newMode) return;

    g_launcherMode = newMode;
    if(g_launcherMode)
    {
        g_connectRequested = false;
        g_launcherSceneApplied = false;
        g_launcherCameraForced = false;
        g_launcherCamOverride = false;
        g_iLauncherLastAppliedSkin = -1;
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_nativeSetLauncherScene(JNIEnv *env, jclass clazz,
                                                          jfloat x, jfloat y, jfloat z, jfloat rot,
                                                          jfloat camX, jfloat camY, jfloat camZ,
                                                          jfloat lookX, jfloat lookY, jfloat lookZ)
{
    g_launcherX = x;
    g_launcherY = y;
    g_launcherZ = z;
    g_launcherRot = rot;

    g_launcherCamX = camX;
    g_launcherCamY = camY;
    g_launcherCamZ = camZ;

    g_launcherLookX = lookX;
    g_launcherLookY = lookY;
    g_launcherLookZ = lookZ;

    g_launcherCamOverride = true;
    g_launcherSceneApplied = false;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_nativeRequestConnect(JNIEnv *env, jclass clazz)
{
    g_connectRequested = true;
    g_launcherMode = false;
    g_launcherCameraForced = false;
    g_launcherCamOverride = false;
}

static bool IsNickCharAllowed(char c)
{
    if (c >= '0' && c <= '9') return true;
    if (c >= 'A' && c <= 'Z') return true;
    if (c >= 'a' && c <= 'z') return true;
    if (c == '_') return true;
    return false;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_launcher_activity_MainActivity_nativeUpdateClientName(JNIEnv* env, jclass, jstring jnick)
{
    if (!env || !jnick) return;
    if (pNetGame) return;

    const char* src = env->GetStringUTFChars(jnick, nullptr);
    if (!src) return;

    char cleaned[25];
    memset(cleaned, 0, sizeof(cleaned));

    int out = 0;
    for (int i = 0; src[i] != '\0' && out < 24; i++)
    {
        char c = src[i];
        if (!IsNickCharAllowed(c)) continue;
        cleaned[out++] = c;
    }
    cleaned[out] = '\0';

    env->ReleaseStringUTFChars(jnick, src);

    if (out < 3) return;

    g_connectRequested = false;

    size_t cap = sizeof(CSettings::m_Settings.szNickName);
    if (cap == 0) return;

    memset(CSettings::m_Settings.szNickName, 0, cap);

    size_t len = strlen(cleaned);
    if (len >= cap) len = cap - 1;

    memcpy(CSettings::m_Settings.szNickName, cleaned, len);
    CSettings::m_Settings.szNickName[len] = '\0';
}


extern "C"
JNIEXPORT void JNICALL
Java_com_criminal_moscow_core_Samp_setCharacterSkin(JNIEnv*, jobject, jint skinId)
{
    int s = (int)skinId;
    if (s < 0 || s > 311) s = (int)kLauncherSkinId;
    g_iLauncherDesiredSkin = s;
}



void LogVoice(const char *fmt, ...)
{
    char buffer[0xFF];
    static FILE* flLog = nullptr;

    if(flLog == nullptr && g_pszStorage != nullptr)
    {
        sprintf(buffer, "%sSAMP/sampvoice/%s", g_pszStorage, SV::kLogFileName);
        flLog = fopen(buffer, "w");
    }

    memset(buffer, 0, sizeof(buffer));

    va_list arg;
    va_start(arg, fmt);
    vsnprintf(buffer, sizeof(buffer), fmt, arg);
    va_end(arg);
    __android_log_write(ANDROID_LOG_INFO, "SampVoice", buffer);
    if(flLog == nullptr) return;
    fprintf(flLog, "%s\n", buffer);
    fflush(flLog);
    return;
}

