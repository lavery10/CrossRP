// Echo Cross
// Telegram: @tasjJson
package com.criminal.moscow.gui.mobilemenu.model;

public class MainMenuItem {

    private final int iconRes;
    private final String title;
    private final Runnable action;

    public MainMenuItem(int iconRes, String title, Runnable action) {
        this.iconRes = iconRes;
        this.title = title;
        this.action = action;
    }

    public int getIconRes() {
        return iconRes;
    }

    public String getTitle() {
        return title;
    }

    public Runnable getAction() {
        return action;
    }

    public void run() {
        if (action != null) {
            action.run();
        }
    }
}
