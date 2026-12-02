package com.criminal.moscow.gui.models;

public class SettingsCategory {
    private int id;
    private String nameButton;

    public SettingsCategory(int i, String str) {
        this.id = i;
        this.nameButton = str;
    }

    public String getNameButton() {
        return this.nameButton;
    }

    public void setNameButton(String str) {
        this.nameButton = str;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int i) {
        this.id = i;
    }
}
