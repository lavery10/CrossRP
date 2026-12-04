//
// Created by Bkuzn on 20.10.2025.
//
#pragma once

#include <string>
// by Bkuzn (Egor Kuzn t.me/bkuzn)
struct Bkuzn
{
    std::string szHost = "5.182.4.101";
    int iPort = 6345;
};

inline Bkuzn GetBkuzn()
{
    Bkuzn config;
    return config;
}