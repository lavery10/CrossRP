#pragma once
static int (*loadPedOrig)(const char*);
static int loadPedHook(const char* line)
{
    Log("PedLine: %.110s", line ? line : "(null)");
    return loadPedOrig(line);
}
