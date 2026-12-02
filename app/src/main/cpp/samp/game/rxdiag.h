#pragma once
#include <cstdint>
static int (*rxInitOrig)(void* node);
static int rxInitHook(void* node)
{
    int r = rxInitOrig(node);
    if (node) {
        uintptr_t n = (uintptr_t)node;
        uintptr_t pd = *(uintptr_t*)(n + 0x28);
        if (pd > n && (pd - n) > 0xFFFFFFFFull) {
            uintptr_t fixed = n + (uint32_t)(pd - n);
            Log("RxInit FIX node=%p pd=%p -> %p", node, (void*)pd, (void*)fixed);
            *(uintptr_t*)(n + 0x28) = fixed;
        } else {
            Log("RxInit node=%p privateData=%p ret=%d", node, (void*)pd, r);
        }
    }
    return r;
}
