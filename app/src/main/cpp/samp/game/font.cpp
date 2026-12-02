#include "../main.h"
#include "font.h"

void CFont::AsciiToGxtChar(const char* ascii, uint16_t* gxt)
{
	return ((void(*)(const char*, uint16_t*))(g_libGTASA + (VER_x32 ? 0x005A83C0 + 1 : 0x6CBEF0)))(ascii, gxt);
}
