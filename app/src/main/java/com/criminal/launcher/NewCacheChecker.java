package com.criminal.launcher;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import android.os.Environment;

import java.io.File;

public class NewCacheChecker
{
    public static boolean CheckInstallGame()
    {
        String CheckFile = Environment.getExternalStorageDirectory() + "/BlackRussia/texdb/gta3.img";
        File file = new File(CheckFile);
        return file.exists();
    }

    public static boolean CheckInstallUpdate()
    {
        String CheckFile = Environment.getExternalStorageDirectory() + "/BlackRussia/texdb/version.txt";
        File file = new File(CheckFile);
        return file.exists();
    }

    public static boolean CheckValidCache()
    {
        if (CheckInstallGame()) return true;
        if (CheckInstallUpdate()) return true;
        return false;
    }
}
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/