package com.criminal.moscow.gui.tablet;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class TabletMusicTestActivity extends AppCompatActivity {

    private TabletMusicUI tabletMusicUI;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Создаём планшет и сразу показываем
        tabletMusicUI = new TabletMusicUI(this);
        tabletMusicUI.show();
    }
}
