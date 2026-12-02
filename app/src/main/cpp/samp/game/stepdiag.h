#pragma once
static int (*scOrig)(int);
static int scHook(int lvl)
{
    Log("STEP StreamCopModels begin lvl=%d", lvl);
    int r = scOrig(lvl);
    Log("STEP StreamCopModels end");
    return r;
}
static int (*init2Orig)(const char*);
static int init2Hook(const char* s)
{
    Log("STEP Init2 begin");
    int r = init2Orig(s);
    Log("STEP Init2 end");
    return r;
}
static void (*loadAllOrig)(bool);
static void loadAllHook(bool b)
{
    Log("STEP LoadAllRequestedModels begin");
    loadAllOrig(b);
    Log("STEP LoadAllRequestedModels end");
}
