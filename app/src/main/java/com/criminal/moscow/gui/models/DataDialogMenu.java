package com.criminal.moscow.gui.models;

public class DataDialogMenu {
    private int id;
    private int imgDrawableButton, bg;
    private String nameButton, number;

    public DataDialogMenu(int i, int i2, int i3, String str, String str2) {
        this.id = i;
        this.imgDrawableButton = i2;
        this.nameButton = str;
        this.number = str2;
        this.bg = i3;
    }

    public int getImgDrawableButton() {
        return this.imgDrawableButton;
    }

    public void setImgDrawableButton(int i) {
        this.imgDrawableButton = i;
    }

    public String getNameButton() {
        return this.nameButton;
    }

    public String getnumber() {
        return this.number;
    }
    public int getbg() {
        return this.bg;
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
