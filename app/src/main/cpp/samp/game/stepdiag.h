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
static int (*convOrig)(char*, int, int);
static int convHook(char* buf, int id, int ch)
{
    Log("CONV begin id=%d ch=%d buf=%p", id, ch, buf);
    int r = convOrig(buf, id, ch);
    Log("CONV end id=%d", id);
    return r;
}
static void (*reqOrig)(int, int);
static void reqHook(int id, int fl)
{
    Log("REQ id=%d fl=%d", id, fl);
    reqOrig(id, fl);
}
static void (*lrmOrig)();
static void lrmHook()
{
    Log("STEP LoadRequestedModels begin");
    lrmOrig();
    Log("STEP LoadRequestedModels end");
}
static int (*rmsOrig)(int);
static int rmsHook(int ch)
{
    Log("STEP RequestModelStream ch=%d", ch);
    int r = rmsOrig(ch);
    Log("STEP RequestModelStream end ch=%d", ch);
    return r;
}
