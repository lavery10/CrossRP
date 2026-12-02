package com.criminal.moscow.gui.tablet;

public final class TabletBridge {
    public static native void toggle();
    public static native void startBoombox(String url, String title);
    public static native void stopBoombox();

    public static native void setBoomboxMode(boolean enabled);

    public static native void setSubwooferMode(boolean enabled);
}
