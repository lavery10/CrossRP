//
// Created by plaka on 21.02.2023.
//

#include "rpworld.h"
#include "../../main.h"
#include "rwlpcore.h"
#include "rtanim.h"

RpLight* RpLightSetColor(RpLight* light, const RwRGBAReal* color) {
    return ((RpLight*(__cdecl *)(RpLight*, const RwRGBAReal*))(g_libGTASA + (VER_x32 ? 0x00216746 + 1 : 0x2BD930)))(light, color);
}

RpLight* RpLightCreate(RwInt32 type) {
    return ((RpLight*(__cdecl *)(RwInt32))(g_libGTASA + (VER_x32 ? 0x00216DB0 + 1 : 0x2BE078)))(type);
}

RpWorld* RpWorldRemoveLight(RpWorld* world, RpLight* light) {
    return ((RpWorld*(__cdecl *)(RpWorld*, RpLight*))(g_libGTASA + (VER_x32 ? 0x0021E7F4 + 1 : 0x2C85F4)))(world, light);
}

RpWorld* RpWorldAddLight(RpWorld* world, RpLight* light) {
    return ((RpWorld*(__cdecl *)(RpWorld*, RpLight*))(g_libGTASA + (VER_x32 ? 0x0021E7B0 + 1 : 0x2C8588)))(world, light);
}

RwBool RpLightDestroy(RpLight* light) {
    return ((RwBool(__cdecl *)(RpLight*))(g_libGTASA + (VER_x32 ? 0x00216EF4 + 1 : 0x2BE210)))(light);
}

RwBool RpAtomicDestroy(RpAtomic* atomic) {
    return ((RwBool(__cdecl *)(RpAtomic*))(g_libGTASA + (VER_x32 ? 0x0021416C + 1 : 0x2BA534)))(atomic);
}

RwBool RpClumpDestroy(RpClump* clump) {
    return ((RwBool(__cdecl *)(RpClump*))(g_libGTASA + (VER_x32 ? 0x0021458C + 1 : 0x2BAAB0)))(clump);
}

RpGeometry* RpGeometryForAllMaterials(RpGeometry* geometry, RpMaterialCallBack fpCallBack, void* data) {
    return ((RpGeometry*(__cdecl *)(RpGeometry*, RpMaterialCallBack, void*))(g_libGTASA + (VER_x32 ? 0x00215F30 + 1 : 0x2BCE78)))(geometry, fpCallBack, data);
}