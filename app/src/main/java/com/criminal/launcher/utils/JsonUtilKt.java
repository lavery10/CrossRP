package com.criminal.launcher.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import kotlin.collections.CollectionsKt;

/* compiled from: JsonUtil.kt */
public  class JsonUtilKt {
    public static boolean isJsonValid(String test) {
        try {
            new JSONObject(test);
        } catch (JSONException ex) {
            try {
                new JSONArray(test);
            } catch (JSONException ex1) {
                return false;
            }
        }
        return true;
    }
    public static String toStringJson(Object obj) {
        String json = GsonStore.INSTANCE.getGson().toJson(obj);
        return json;
    }
    public static <T> List<T> toListModel(String str, Class<T> cls) {
        if (!isJsonValid(str)) {
            return CollectionsKt.emptyList();
        }
        JsonArray asJsonArray = ((JsonElement) GsonStore.INSTANCE.getGson().fromJson(str, JsonElement.class)).getAsJsonArray();
        Iterable<JsonElement> iterable = asJsonArray;
        Collection arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (JsonElement fromJson : iterable) {
            arrayList.add(GsonStore.INSTANCE.getGson().fromJson(fromJson, cls));
        }
        return (List) arrayList;
    }
    public static  <T> T toModel(String str, Class<T> cls) {

        if (isJsonValid(str)) {
            return GsonStore.INSTANCE.getGson().fromJson(str, cls);
        }
        throw new JsonParseException("Json is not valid");
    }
}
