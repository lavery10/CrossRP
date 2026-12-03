#ifndef VTOFF
#define VTOFF(x) ((x) * sizeof(void*) / 4)
#endif
//
// Created by plaka on 21.02.2023.
//

#include "ModelInfo.h"
#include "util/patch.h"


CBaseModelInfo *CModelInfo::ms_modelInfoPtrs[NUM_MODEL_INFOS];

CStore<CPedModelInfo, CModelInfo::NUM_PED_MODEL_INFOS> CModelInfo::ms_pedModelInfoStore;
CStore<CAtomicModelInfo, CModelInfo::NUM_ATOMIC_MODEL_INFOS> CModelInfo::ms_atomicModelInfoStore;
CStore<CVehicleModelInfo, CModelInfo::NUM_VEHICLE_MODEL_INFOS> CModelInfo::ms_vehicleModelInfoStore;

static void* (*AddVehicleModel64_orig)(int) = nullptr;
static void* AddVehicleModel64(int index)
{
    int* cnt = (int*)(g_libGTASA + 0xb041b8);
    if (*cnt < 212) return AddVehicleModel64_orig(index);
    void* p = calloc(1, 1712);
    ((void(*)(void*))(g_libGTASA + 0x45DF50))(p);
    void** vt = *(void***)p;
    ((void(*)(void*))vt[7])(p);
    ((void**)(g_libGTASA + 0xb666e0))[index] = p;
    return p;
}

static void* (*AddPedModel64_orig)(int) = nullptr;
static void* AddPedModel64(int index)
{
    int* cnt = (int*)(g_libGTASA + 0xb5cb80);
    if (*cnt < 278) return AddPedModel64_orig(index);
    void* p = calloc(1, 120);
    ((void(*)(void*))(g_libGTASA + 0x45b3bc))(p);
    *(void**)p = *(void**)(g_libGTASA + 0xb5cb88);
    void** vt = *(void***)p;
    ((void(*)(void*))vt[7])(p);
    ((void**)(g_libGTASA + 0xb666e0))[index] = p;
    return p;
}

static void* (*AddAtomicModel64_orig)(int) = nullptr;
static void* AddAtomicModel64(int index)
{
    int* cnt = (int*)(g_libGTASA + 0xa06668);
    if (*cnt < 14000) return AddAtomicModel64_orig(index);
    void* p = calloc(1, 72);
    ((void(*)(void*))(g_libGTASA + 0x45b3bc))(p);
    *(void**)p = *(void**)(g_libGTASA + 0xa06670);
    void** vt = *(void***)p;
    ((void(*)(void*))vt[7])(p);
    ((void**)(g_libGTASA + 0xb666e0))[index] = p;
    return p;
}

static void* (*AddClumpModel64_orig)(int) = nullptr;
static void* AddClumpModel64(int index)
{
    int* cnt = (int*)(g_libGTASA + 0xb024f0);
    if (*cnt < 92) return AddClumpModel64_orig(index);
    void* p = calloc(1, 80);
    ((void(*)(void*))(g_libGTASA + 0x45b3bc))(p);
    *(void**)p = *(void**)(g_libGTASA + 0xb024f8);
    void** vt = *(void***)p;
    ((void(*)(void*))vt[7])(p);
    ((void**)(g_libGTASA + 0xb666e0))[index] = p;
    return p;
}

void CModelInfo::InjectHooks()
{
    if (!VER_x32) {
        CHook::HookFunc("_ZN10CModelInfo15AddVehicleModelEi",
            AddVehicleModel64, &AddVehicleModel64_orig);
        CHook::HookFunc("_ZN10CModelInfo11AddPedModelEi",
            AddPedModel64, &AddPedModel64_orig);
        CHook::HookFunc("_ZN10CModelInfo14AddAtomicModelEi",
            AddAtomicModel64, &AddAtomicModel64_orig);
        CHook::HookFunc("_ZN10CModelInfo13AddClumpModelEi",
            AddClumpModel64, &AddClumpModel64_orig);
        return;
    }
    if (VER_x32) CHook::Write(g_libGTASA + 0x00676A34, &CModelInfo::ms_atomicModelInfoStore);
    if (VER_x32) CHook::Write(g_libGTASA + 0x006773CC, &CModelInfo::ms_pedModelInfoStore);
    if (VER_x32) CHook::Write(g_libGTASA + 0x00678C8C, &CModelInfo::ms_vehicleModelInfoStore);
    if (VER_x32) CHook::Write(g_libGTASA + 0x006796CC, &CModelInfo::ms_modelInfoPtrs);

    CHook::HookRedirect("_ZN10CModelInfo11AddPedModelEi", CModelInfo::AddPedModel);
    CHook::HookRedirect("_ZN10CModelInfo15AddVehicleModelEi", CModelInfo::AddVehicleModel);
    CHook::HookRedirect("_ZN10CModelInfo14AddAtomicModelEi", CModelInfo::AddAtomicModel);

}

CVehicleModelInfo* CModelInfo::AddVehicleModel(int index)
{
    auto& pInfo = CModelInfo::ms_vehicleModelInfoStore.AddItem();

    ((void(*)(CVehicleModelInfo*))(g_libGTASA + (VER_x32 ? 0x00386E98 + 1 : 0x45DF50)))(&pInfo); // CVehicleModelInfo::CVehicleModelInfo

    pInfo.vtable = g_libGTASA + 0x006676A8;

    ((void(*)(CVehicleModelInfo*))(*(uintptr_t*)(pInfo.vtable + VTOFF(0x1C))))(&pInfo);

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

CPedModelInfo* CModelInfo::AddPedModel(int index)
{
    auto& pInfo = CModelInfo::ms_pedModelInfoStore.AddItem();

    ((void(*)(CPedModelInfo*))(g_libGTASA + (VER_x32 ? 0x00384FD8 + 1 : 0x45B3BC)))(&pInfo); // CBaseModelInfo::CBaseModelInfo();

    pInfo.vtable = g_libGTASA + 0x00667658;

    ((void(*)(CPedModelInfo*))(*(uintptr_t*)(pInfo.vtable + VTOFF(0x1C))))(&pInfo);

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

CAtomicModelInfo* CModelInfo::AddAtomicModel(int index)
{
    auto& pInfo = ms_atomicModelInfoStore.AddItem();

    ((void(*)(CAtomicModelInfo*))(g_libGTASA + (VER_x32 ? 0x00384FD8 + 1 : 0x45B3BC)))(&pInfo);

    pInfo.vtable = g_libGTASA + 0x00667444;

    ((void(*)(CAtomicModelInfo*))(*(uintptr_t*)(pInfo.vtable + VTOFF(0x1C))))(&pInfo);

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

