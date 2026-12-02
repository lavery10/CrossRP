package com.criminal.launcher.utils;

import com.google.gson.Gson;

public class GsonStore {
    public static final GsonStore INSTANCE = new GsonStore();
    private static final Gson gson = new Gson();

    private GsonStore() {
    }

    public Gson getGson() {
        return gson;
    }
}
