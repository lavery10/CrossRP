package com.criminal.launcher.services.model;

public class BigNews {
    private int id;
    private String title;
    private String date;
    private String image;

    // Конструктор с параметрами
    public BigNews(int id, String title, String date, String image) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.image = image;
    }

    // Геттеры
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getImage() { return image; }
}
