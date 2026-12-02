#pragma once
#include <cstdio>
#include <cstring>
#include <string>
#include <dirent.h>
#include <sys/stat.h>
#include <strings.h>

static inline FILE* OpenCI(const char* in)
{
    if (!in || in[0] != '/') return nullptr;
    std::string cur;
    std::string rest(in + 1);
    size_t pos = 0;
    while (pos < rest.size()) {
        size_t e = rest.find('/', pos);
        if (e == std::string::npos) e = rest.size();
        std::string comp = rest.substr(pos, e - pos);
        pos = e + 1;
        if (comp.empty()) continue;
        std::string tryPath = cur + "/" + comp;
        struct stat sb;
        if (stat(tryPath.c_str(), &sb) == 0) { cur = tryPath; continue; }
        DIR* d = opendir(cur.empty() ? "/" : cur.c_str());
        if (!d) return nullptr;
        bool found = false;
        while (dirent* de = readdir(d)) {
            if (strcasecmp(de->d_name, comp.c_str()) == 0) {
                cur += "/" + std::string(de->d_name);
                found = true;
                break;
            }
        }
        closedir(d);
        if (!found) return nullptr;
    }
    return fopen(cur.c_str(), "rb");
}
