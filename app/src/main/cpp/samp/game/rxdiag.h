#pragma once
#include <cstdint>
static int (*rxInitOrig)(void* node);
static int rxInitHook(void* node)
{
    int r = rxInitOrig(node);
    uintptr_t nd = node ? *(uintptr_t*)node : 0;
    uintptr_t pd = node ? *(uintptr_t*)((uintptr_t)node + 0x28) : 0;
    Log("RxInit node=%p nodeDef=%p privateData=%p ret=%d", node, (void*)nd, (void*)pd, r);
    return r;
}
