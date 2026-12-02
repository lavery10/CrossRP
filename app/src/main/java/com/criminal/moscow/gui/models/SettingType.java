package com.criminal.moscow.gui.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SettingType {

    @SerializedName("type")
    @Expose
    private int type;

    @SerializedName("text")
    @Expose
    private String text;

    @SerializedName("id")
    @Expose
    private int id;

    public SettingType(int type, String text, int id) {
        this.type = type;
        this.text = text;
        this.id = id;
    }

    public int getType(){
        return type;
    }

    public String getText() {
        return text;
    }

    public int getId(){
        return id;
    }
}
