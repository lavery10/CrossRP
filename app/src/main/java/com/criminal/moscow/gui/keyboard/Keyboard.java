// Created by Cross 17/09/2025

package com.criminal.moscow.gui.keyboard;

import android.app.Activity;
import android.graphics.Point;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.util.CustomEditText;
import com.criminal.moscow.gui.util.Utils;
import com.pedromassango.doubleclick.DoubleClick;
import com.pedromassango.doubleclick.DoubleClickListener;

import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;

public class Keyboard  {
    private final Activity activity;
    private final ViewGroup parent;

    public interface OnSendListener { void onSend(String text) ; }
    private final OnSendListener onSendListener;

    List<ArrayList<FrameLayout>> keys = new ArrayList<>();
    List<ArrayList<FrameLayout>> keys1 = new ArrayList<>();
    List<ArrayList<FrameLayout>> hint = new ArrayList<>();
    LinearLayout[] rows = new LinearLayout[4];

    public View inflate;

    private TextView hint_params;
    private ImageView clear;
    String[] HistoryTexts = new String[30];
    String[] LastTexts = new String[2];
    int idSelectedHistoryTexts = -1;
    private int cursorPos = 0;

    private String[] strArr  = { "й","ц","у","к","е","н","г","ш","щ","з","х","ф","ы","в","а","п","р","о","л","д","ж","э","null","none","я","ч","с","м","и","т","ь","б","ю" };
    private String[] strArr1 = { "Й","Ц","У","К","Е","Н","Г","Ш","Щ","З","Х","Ф","Ы","В","А","П","Р","О","Л","Д","Ж","Э","null","none","Я","Ч","С","М","И","Т","Ь","Б","Ю" };
    private String[] strArr2 = { "q","w","e","r","t","y","u","i","o","p","nope","a","s","d","f","g","h","j","k","l","nope","nope","nope","null","none","z","x","c","v","b","n","m","none" };
    private String[] strArr3 = { "Q","W","E","R","T","Y","U","I","O","P","nope","A","S","D","F","G","H","J","K","L","nope","nope","nope","null","none","Z","X","C","V","B","N","M","none"  };
    private String[] strArr4 = { "1","2","3","4","5","6","7","8","9","0","nope","@","#","$","%","\"","*","(",")","-","_","nope","null","none",".",":",";","+","=","<",">","[","]" };

    private LinearLayout layout_history, layout_input;
    private FrameLayout history_up, history_down;
    private boolean isEn = false, isSimbol = false, isOneShift = true, isDobleShift = false;
    public CustomEditText keyboardTextInput;
    public boolean isDialog = false;

    // native void Send(byte msg[]);

    public Keyboard(Activity activity, ViewGroup parent, OnSendListener onSendListener) {
        this.activity = activity;
        this.parent = parent;
        this.onSendListener = onSendListener;

        inflate = LayoutInflater.from(activity).inflate(R.layout.keyboard, parent, false);
        Utils.HideLayout(inflate, false);

        layout_history = inflate.findViewById(R.id.layout_history);
        layout_input = inflate.findViewById(R.id.layout_input);
        keyboardTextInput = inflate.findViewById(R.id.input);
        keyboardTextInput.setTextColor(0xFFFFFFFF);      // белый текст
        keyboardTextInput.setHintTextColor(0x66FFFFFF);  // полупрозрачный хинт
        keyboardTextInput.setHighlightColor(0x33FFFFFF); // цвет выделения (опц.)
        hint_params = inflate.findViewById(R.id.hint_params);
        hint_params.setText(R.string.xml_keyboard_input);
        clear = inflate.findViewById(R.id.clear);

        if (this.inflate.getParent() != null) {
            ((ViewGroup) this.inflate.getParent()).removeView(this.inflate);
        }

        initKeys();
        initSizekeys();
        ensureBottomLayout(); // ← фиксируем у дна

        history_up = inflate.findViewById(R.id.history_up);
        history_up.setOnClickListener(view -> {
            view.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.button_click));
            int i = this.idSelectedHistoryTexts + 1;
            if (i < this.HistoryTexts.length && this.HistoryTexts[i].length() != 0) {
                this.idSelectedHistoryTexts = i;
                this.keyboardTextInput.setText(this.HistoryTexts[i]);
                this.keyboardTextInput.setSelection(this.keyboardTextInput.getText().toString().length());
                this.keyboardTextInput.requestFocus();
            }
            if(!keyboardTextInput.getText().toString().isEmpty()) {
                hint_params.setVisibility(View.GONE);
            }
        });

        history_down = inflate.findViewById(R.id.history_down);
        history_down.setOnClickListener(view -> {
            view.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.button_click));
            int i = this.idSelectedHistoryTexts - 1;
            if (i >= -1) {
                if (i == -1) {
                    this.keyboardTextInput.setText("");
                    this.idSelectedHistoryTexts = i;
                } else if (this.HistoryTexts[i].length() != 0) {
                    this.idSelectedHistoryTexts = i;
                    this.keyboardTextInput.setText(this.HistoryTexts[i]);
                    this.keyboardTextInput.setSelection(this.keyboardTextInput.getText().toString().length());
                }
            }
            if(keyboardTextInput.getText().toString().isEmpty()) {
                hint_params.setVisibility(View.VISIBLE);
            }
        });

        for (int i3 = 0; i3 < LastTexts.length; i3++) LastTexts[i3] = "";
        for (int i4 = 0; i4 < HistoryTexts.length; i4++) HistoryTexts[i4] = "";

        ShiftRU();

        keys1.get(0).get(0).setOnClickListener(new DoubleClick(new DoubleClickListener() {
            @Override public void onSingleClick(View view) {
                if(!isOneShift) {
                    FrameLayout item = keys1.get(0).get(0);
                    ImageView image = (ImageView) item.getChildAt(1);
                    image.setImageResource(R.drawable.ic_shift_single);
                    isDobleShift = false;
                    isOneShift = true;
                    if (isEn) ShiftEn(); else ShiftRU();
                } else {
                    FrameLayout item = keys1.get(0).get(0);
                    ImageView image = (ImageView) item.getChildAt(1);
                    image.setImageResource(R.drawable.ic_shift_off);
                    isDobleShift = false;
                    isOneShift = false;
                    if (isEn) noShiftEn(); else noShiftRU();
                }
            }

            @Override public void onDoubleClick(View view) {
                FrameLayout item = keys1.get(0).get(0);
                ImageView image = (ImageView) item.getChildAt(1);
                isOneShift = false;
                isDobleShift = true;
                image.setImageResource(R.drawable.ic_shift_always);
                if (isEn) ShiftEn(); else ShiftRU();
            }
        }));

        keys1.get(0).get(1).setOnClickListener(view -> {
            if(!isSimbol) {
                Simbols();
                keys1.get(0).get(0).setVisibility(View.GONE);
            } else {
                if (isEn) {
                    if(keyboardTextInput.getText().toString().isEmpty() || isOneShift || isDobleShift) ShiftEn(); else noShiftEn();
                } else {
                    if(keyboardTextInput.getText().toString().isEmpty() || isOneShift || isDobleShift) ShiftRU(); else noShiftRU();
                }
                isSimbol = false;
                keys1.get(0).get(0).setVisibility(View.VISIBLE);
            }
        });

        keys1.get(0).get(2).setOnClickListener(v -> {
            FrameLayout item = keys1.get(0).get(2);
            TextView tw = (TextView) item.getChildAt(1);
            keys1.get(0).get(0).setVisibility(View.VISIBLE);
            if (!isEn){
                if(keyboardTextInput.getText().toString().isEmpty() || isOneShift || isDobleShift) ShiftEn(); else noShiftEn();
                tw.setText("рус");
            } else {
                if(keyboardTextInput.getText().toString().isEmpty() || isOneShift || isDobleShift) ShiftRU(); else noShiftRU();
                tw.setText("eng");
            }
            isSimbol = false;
        });

        keys1.get(0).get(3).setOnClickListener(view -> {
            int selectionStart2 = keyboardTextInput.getSelectionStart();
            if (selectionStart2 - keyboardTextInput.getSelectionEnd() != 0) {
                String s1 = keyboardTextInput.getText().toString().substring(0, selectionStart2);
                String s2 = keyboardTextInput.getText().toString().substring(keyboardTextInput.getSelectionEnd());
                keyboardTextInput.setText(s1 + " " + s2);
                keyboardTextInput.setSelection(selectionStart2 + 1);
                return;
            }
            if (!keyboardTextInput.isFocused()) selectionStart2 = keyboardTextInput.getText().toString().length();
            String s1 = keyboardTextInput.getText().toString().substring(0, selectionStart2);
            String s2 = keyboardTextInput.getText().toString().substring(selectionStart2);
            keyboardTextInput.setText(s1 + " " + s2);
            keyboardTextInput.setSelection(selectionStart2 + 1);
        });

        keys1.get(0).get(4).setOnClickListener(view -> {
            int selectionStart = keyboardTextInput.getSelectionStart();
            if (selectionStart - keyboardTextInput.getSelectionEnd() != 0) {
                String s1 = keyboardTextInput.getText().toString().substring(0, selectionStart);
                String s2 = keyboardTextInput.getText().toString().substring(keyboardTextInput.getSelectionEnd());
                keyboardTextInput.setText(s1 + s2);
                keyboardTextInput.setSelection(selectionStart);
            }
            if (!keyboardTextInput.isFocused()) selectionStart = keyboardTextInput.getText().toString().length();
            if (selectionStart != 0) {
                int i2 = selectionStart - 1;
                String s1 = keyboardTextInput.getText().toString().substring(0, i2);
                String s2 = keyboardTextInput.getText().toString().substring(selectionStart);
                keyboardTextInput.setText(s1 + s2);
                keyboardTextInput.setSelection(i2);
            }
            if(keyboardTextInput.getText().toString().isEmpty()) {
                if(isEn) ShiftEn(); else ShiftRU();
                FrameLayout items = keys1.get(0).get(0);
                ImageView image = (ImageView) items.getChildAt(1);
                image.setImageResource(R.drawable.ic_shift_single);
                hint_params.setVisibility(View.VISIBLE);
                keys1.get(0).get(0).setVisibility(View.VISIBLE);
                isDobleShift = false;
                isSimbol = false;
            }
        });

        keys1.get(0).get(5).setOnClickListener(view -> {
            if(keyboardTextInput.getText().toString().isEmpty() || isDialog) {
                onSendListener.onSend(keyboardTextInput.getText().toString());
                keyboardTextInput.clearFocus();
                return;
            }
            onSendListener.onSend(keyboardTextInput.getText().toString());
            history_up.setVisibility(View.VISIBLE);
            if (keyboardTextInput.getText().toString().length() > 0) {
                addHistoryText(keyboardTextInput.getText().toString());
            }
            idSelectedHistoryTexts = -1;
            keyboardTextInput.setText("");
            hint_params.setVisibility(View.VISIBLE);
            if(keyboardTextInput.getText().toString().isEmpty()) {
                if(isEn) ShiftEn(); else ShiftRU();
                FrameLayout items = keys1.get(0).get(0);
                ImageView image = (ImageView) items.getChildAt(1);
                image.setImageResource(R.drawable.ic_shift_single);
                isDobleShift = false;
                keys1.get(0).get(0).setVisibility(View.VISIBLE);
                isSimbol = false;
            }
            System.out.println("enter");
        });

        clear.setOnClickListener(view -> {
            keyboardTextInput.setText("");
            hint_params.setVisibility(View.VISIBLE);
            if(keyboardTextInput.getText().toString().isEmpty()) {
                if(isEn) ShiftEn(); else ShiftRU();
                FrameLayout items = keys1.get(0).get(0);
                ImageView image = (ImageView) items.getChildAt(1);
                image.setImageResource(R.drawable.ic_shift_single);
                isDobleShift = false;
                keys1.get(0).get(0).setVisibility(View.VISIBLE);
                isSimbol = false;
            }
        });

        for (int i = 0; i < keys.size(); i++) {
            for (int j = 0; j < keys.get(i).size(); j++) {
                keys.get(i).get(j).setOnClickListener(v -> {
                    FrameLayout item = keys.get(0).get(getKeyPos(v));
                    TextView tw = (TextView) item.getChildAt(1);
                    String obj = keyboardTextInput.getText().toString();
                    hint_params.setVisibility(View.GONE);
                    int selectionStart = keyboardTextInput.getSelectionStart();
                    if (selectionStart - keyboardTextInput.getSelectionEnd() != 0) {
                        String s1 = obj.substring(0, selectionStart);
                        String s2 = obj.substring(keyboardTextInput.getSelectionEnd());
                        keyboardTextInput.setText(s1 + tw.getText() + s2);
                        keyboardTextInput.setSelection(selectionStart + 1);
                        return;
                    }
                    if (!keyboardTextInput.isFocused()) selectionStart = keyboardTextInput.getText().toString().length();
                    String s1 = obj.substring(0, selectionStart);
                    String s2 = obj.substring(selectionStart);
                    keyboardTextInput.setText(s1 + tw.getText() + s2);
                    keyboardTextInput.setSelection(selectionStart + 1);
                    if (isOneShift && !isDobleShift && !isSimbol) {
                        if (isEn) noShiftEn(); else noShiftRU();
                        FrameLayout items = keys1.get(0).get(0);
                        ImageView image = (ImageView) items.getChildAt(1);
                        image.setImageResource(R.drawable.ic_shift_off);
                    }
                    keyboardTextInput.requestFocus();
                    cursorPos = keyboardTextInput.getText().length();
                });
            }
        }

        for (int i = 0; i < keys.size(); i++) {
            for (int j = 0; j < keys.get(i).size(); j++) {
                keys.get(i).get(j).setOnTouchListener((view, motionEvent) -> {
                    FrameLayout item = keys.get(0).get(getKeyPos(view));
                    TextView tw = (TextView) item.getChildAt(1);

                    FrameLayout hints = hint.get(0).get(0);
                    FrameLayout bghint = (FrameLayout) hints.getChildAt(1);
                    TextView texthint = (TextView) bghint.getChildAt(1);

                    // размеры подсказки
                    int hintHeight = inflate.getResources().getDimensionPixelSize(R.dimen._64sdp);
                    int marginTop = dp(6);

                    // позиция кнопки
                    int keyLeft = item.getLeft();
                    int keyTop  = item.getTop();
                    int keyWidth = item.getWidth();

                    if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                        hints.setVisibility(View.VISIBLE);

                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                                keyWidth,
                                hintHeight
                        );
                        lp.leftMargin = keyLeft;
                        lp.topMargin  = Math.max(0, keyTop - hintHeight - marginTop); // над кнопкой

                        hints.setLayoutParams(lp);
                        texthint.setText(tw.getText().toString());

                    } else if (motionEvent.getAction() == MotionEvent.ACTION_UP
                            || motionEvent.getAction() == MotionEvent.ACTION_CANCEL) {
                        hints.setVisibility(View.GONE);
                    }
                    return false;
                });
            }
        }
    }

    private int dp(int v) {
        float d = activity.getResources().getDisplayMetrics().density;
        return (int) (v * d + 0.5f);
    }

    public void ShiftRU() {
        for (int j = 0; j < strArr1.length; j++) {
            FrameLayout item = keys.get(0).get(j);
            TextView tw = (TextView) item.getChildAt(1);
            tw.setText(strArr1[j]);
            if ("nope".contentEquals(tw.getText()) || "null".contentEquals(tw.getText()) || "none".contentEquals(tw.getText())) {
                item.setVisibility(View.GONE);
            } else {
                item.setVisibility(View.VISIBLE);
            }
        }
        LinearLayout.LayoutParams row_1Params = (LinearLayout.LayoutParams) rows[1].getLayoutParams();
        row_1Params.leftMargin = 0; row_1Params.rightMargin = 0;
        rows[1].setLayoutParams(row_1Params);

        LinearLayout.LayoutParams row_2Params = (LinearLayout.LayoutParams) rows[2].getLayoutParams();
        row_2Params.leftMargin = 0; row_2Params.rightMargin = 0;
        rows[2].setLayoutParams(row_2Params);

        isEn = false;
        isOneShift= true;
    }

    public void noShiftRU() {
        for(int j = 0; j < strArr.length; j++) {
            FrameLayout item = keys.get(0).get(j);
            TextView tw = (TextView) item.getChildAt(1);
            tw.setText(strArr[j]);
            if ("nope".contentEquals(tw.getText()) || "null".contentEquals(tw.getText()) || "none".contentEquals(tw.getText())) {
                item.setVisibility(View.GONE);
            } else {
                item.setVisibility(View.VISIBLE);
            }
        }

        LinearLayout.LayoutParams row_1Params = (LinearLayout.LayoutParams) rows[1].getLayoutParams();
        row_1Params.leftMargin = 0; row_1Params.rightMargin = 0;
        rows[1].setLayoutParams(row_1Params);

        LinearLayout.LayoutParams row_2Params = (LinearLayout.LayoutParams) rows[2].getLayoutParams();
        row_2Params.leftMargin = 0; row_2Params.rightMargin = 0;
        rows[2].setLayoutParams(row_2Params);

        isEn = false;
        isOneShift = false;
    }

    public void noShiftEn() {
        for(int j = 0; j < strArr2.length; j++) {
            FrameLayout item = keys.get(0).get(j);
            TextView tw = (TextView) item.getChildAt(1);
            tw.setText(strArr2[j]);
            if ("nope".contentEquals(tw.getText()) || "null".contentEquals(tw.getText()) || "none".contentEquals(tw.getText())) {
                item.setVisibility(View.GONE);
            } else {
                item.setVisibility(View.VISIBLE);
            }
        }

        Point point = new Point();
        activity.getWindowManager().getDefaultDisplay().getSize(point);

        int dimensionPixelSize = point.x - (activity.getResources().getDimensionPixelSize(R.dimen._2sdp) * 2);
        int X = dimensionPixelSize / 10;
        point.x = X / 2;

        LinearLayout.LayoutParams row_1Params = (LinearLayout.LayoutParams) rows[1].getLayoutParams();
        row_1Params.leftMargin = point.x; row_1Params.rightMargin = point.x;
        rows[1].setLayoutParams(row_1Params);

        LinearLayout.LayoutParams row_2Params = (LinearLayout.LayoutParams) rows[2].getLayoutParams();
        row_2Params.leftMargin = point.x; row_2Params.rightMargin = point.x;
        rows[2].setLayoutParams(row_2Params);

        isEn = true;
        isOneShift = false;
    }

    public void ShiftEn() {
        for (int j = 0; j < strArr3.length; j++) {
            FrameLayout item = keys.get(0).get(j);
            TextView tw = (TextView) item.getChildAt(1);
            tw.setText(strArr3[j]);
            if ("nope".contentEquals(tw.getText()) || "null".contentEquals(tw.getText()) || "none".contentEquals(tw.getText())) {
                item.setVisibility(View.GONE);
            } else {
                item.setVisibility(View.VISIBLE);
            }

            Point point = new Point();
            activity.getWindowManager().getDefaultDisplay().getSize(point);
            int dimensionPixelSize = point.x - (activity.getResources().getDimensionPixelSize(R.dimen._2sdp) * 2);
            int X = dimensionPixelSize / 10;
            point.x = X / 2;

            LinearLayout.LayoutParams row_1Params = (LinearLayout.LayoutParams) rows[1].getLayoutParams();
            row_1Params.leftMargin = point.x; row_1Params.rightMargin = point.x;
            rows[1].setLayoutParams(row_1Params);

            LinearLayout.LayoutParams row_2Params = (LinearLayout.LayoutParams) rows[2].getLayoutParams();
            row_2Params.leftMargin = point.x; row_2Params.rightMargin = point.x;
            rows[2].setLayoutParams(row_2Params);

            isEn = true;
            isOneShift = true;
        }
    }

    public void Simbols() {
        for (int j = 0; j < strArr4.length; j++) {
            FrameLayout item = keys.get(0).get(j);
            TextView tw = (TextView) item.getChildAt(1);
            tw.setText(strArr4[j]);
            if ("nope".contentEquals(tw.getText()) || "null".contentEquals(tw.getText()) || "none".contentEquals(tw.getText())) {
                item.setVisibility(View.GONE);
            } else {
                item.setVisibility(View.VISIBLE);
            }

            LinearLayout.LayoutParams row_1Params = (LinearLayout.LayoutParams) rows[1].getLayoutParams();
            row_1Params.leftMargin = 0; row_1Params.rightMargin = 0;
            rows[1].setLayoutParams(row_1Params);

            LinearLayout.LayoutParams row_2Params = (LinearLayout.LayoutParams) rows[2].getLayoutParams();
            row_2Params.leftMargin = 0; row_2Params.rightMargin = 0;
            rows[2].setLayoutParams(row_2Params);

            isSimbol = true;
        }
    }

    /**
     * Показ/скрытие клавиатуры. Здесь же прячем/возвращаем спидометр.
     */
    public void toggle(boolean toggle){
        activity.runOnUiThread(() -> {
            if (inflate.getParent() == null) {
                parent.addView(inflate); // прикрепляем один раз
            }

            if (toggle) {
                // === КЛИК НА ЧАТ / ОТКРЫТИЕ КЛАВИАТУРЫ → прячем спидометр ===
                setSpeedometerVisible(false);

                isDialog = false;
                layout_history.setVisibility(View.VISIBLE);
                layout_input.setVisibility(View.VISIBLE);
                keyboardTextInput = inflate.findViewById(R.id.input);
                keyboardTextInput.setShowSoftInputOnFocus(false);

                // анимация показа снизу
                inflate.setTranslationY(inflate.getHeight() == 0 ? 700f : inflate.getHeight());
                Utils.ShowLayout(inflate, false);
                inflate.animate().translationY(0f).setDuration(200).start();

            } else {
                // анимация скрытия вниз
                float dy = inflate.getHeight() == 0 ? 700f : inflate.getHeight();
                inflate.animate().translationY(dy).setDuration(200).withEndAction(() -> {
                    Utils.HideLayout(inflate, false);
                    // === КЛАВИАТУРА ЗАКРЫТА → возвращаем спидометр ===
                    setSpeedometerVisible(true);
                }).start();
            }
        });
    }

    public int getKeyPos(View view) {
        for(int i = 0; i < keys.size(); i++) {
            for (int j = 0; j < keys.get(i).size(); j++) {
                if(keys.get(i).get(j) == view) return j;
            }
        }
        return -1;
    }

    public void addHistoryText(String str) {
        offsetSLotsInHistory();
        int freeSlotOfHistory = getFreeSlotOfHistory();
        if (freeSlotOfHistory == -1) {
            deleteLastSlotInHistory();
            freeSlotOfHistory = getFreeSlotOfHistory();
        }
        this.HistoryTexts[freeSlotOfHistory] = str;
    }

    public void offsetSLotsInHistory() {
        int length = this.HistoryTexts.length;
        String[] strArr = new String[length];
        for (int i2 = 0; i2 < length; i2++) strArr[i2] = "";
        for (int i = 0; i < this.HistoryTexts.length; i++) {
            if (i != this.HistoryTexts.length - 1) {
                strArr[i + 1] = this.HistoryTexts[i];
            }
        }
        this.HistoryTexts = strArr;
    }

    public void deleteLastSlotInHistory() {
        int slot = 1;
        while (true) {
            String[] strArr = this.HistoryTexts;
            if (slot < strArr.length) {
                strArr[slot - 1] = strArr[slot];
                slot++;
            } else {
                strArr[strArr.length - 1] = "";
                return;
            }
        }
    }

    public int getFreeSlotOfHistory() {
        int slot = 0;
        while (true) {
            String[] strArr = this.HistoryTexts;
            if (slot >= strArr.length) return -1;
            if (strArr[slot].length() == 0) return slot;
            slot++;
        }
    }

    void initKeys(){
        ArrayList<FrameLayout> hintkey = new ArrayList<>();
        hintkey.add(inflate.findViewById(R.id.key_hint));
        hint.add(hintkey);

        ArrayList<FrameLayout> key = new ArrayList<>();
        key.add(inflate.findViewById(R.id.key_0));
        key.add(inflate.findViewById(R.id.key_1));
        key.add(inflate.findViewById(R.id.key_2));
        key.add(inflate.findViewById(R.id.key_3));
        key.add(inflate.findViewById(R.id.key_4));
        key.add(inflate.findViewById(R.id.key_5));
        key.add(inflate.findViewById(R.id.key_6));
        key.add(inflate.findViewById(R.id.key_7));
        key.add(inflate.findViewById(R.id.key_8));
        key.add(inflate.findViewById(R.id.key_9));
        key.add(inflate.findViewById(R.id.key_10));
        key.add(inflate.findViewById(R.id.key_11));
        key.add(inflate.findViewById(R.id.key_12));
        key.add(inflate.findViewById(R.id.key_13));
        key.add(inflate.findViewById(R.id.key_14));
        key.add(inflate.findViewById(R.id.key_15));
        key.add(inflate.findViewById(R.id.key_16));
        key.add(inflate.findViewById(R.id.key_17));
        key.add(inflate.findViewById(R.id.key_18));
        key.add(inflate.findViewById(R.id.key_19));
        key.add(inflate.findViewById(R.id.key_20));
        key.add(inflate.findViewById(R.id.key_21));
        key.add(inflate.findViewById(R.id.key_23));
        key.add(inflate.findViewById(R.id.key_24));
        key.add(inflate.findViewById(R.id.key_25));
        key.add(inflate.findViewById(R.id.key_26));
        key.add(inflate.findViewById(R.id.key_27));
        key.add(inflate.findViewById(R.id.key_28));
        key.add(inflate.findViewById(R.id.key_29));
        key.add(inflate.findViewById(R.id.key_30));
        key.add(inflate.findViewById(R.id.key_31));
        key.add(inflate.findViewById(R.id.key_32));
        key.add(inflate.findViewById(R.id.key_33));

        key.add(inflate.findViewById(R.id.key_40));
        key.add(inflate.findViewById(R.id.key_41));
        key.add(inflate.findViewById(R.id.key_42));
        keys.add(key);

        ArrayList<FrameLayout> key1 = new ArrayList<>();
        key1.add(inflate.findViewById(R.id.key_22));
        key1.add(inflate.findViewById(R.id.key_35));
        key1.add(inflate.findViewById(R.id.key_38));
        key1.add(inflate.findViewById(R.id.key_39));
        key1.add(inflate.findViewById(R.id.key_34));
        key1.add(inflate.findViewById(R.id.key_43));
        keys1.add(key1);
    }

    void initSizekeys(){
        for (int i = 0; i < 4; i++) {
            rows[i] = inflate.findViewById(activity.getResources()
                    .getIdentifier(new Formatter().format("row_%d", i).toString(),
                            "id", activity.getPackageName()));
        }
    }

    public void toggleOther(CustomEditText customEditText){
        if (this.inflate.getParent() != null) {
            ((ViewGroup) this.inflate.getParent()).removeView(this.inflate);
        }
        isDialog = true;
        if (inflate.getParent() != null) ((ViewGroup) inflate.getParent()).removeView(inflate);
        layout_history.setVisibility(View.GONE);
        layout_input.setVisibility(View.GONE);
        keyboardTextInput = customEditText;
        keyboardTextInput.setShowSoftInputOnFocus(false);
        cursorPos = keyboardTextInput.getText().length();

        // === КЛИК НА ЧАТОВОЕ ПОЛЕ ДЛЯ ДИАЛОГА → показываем клаву и прячем спидометр ===
        setSpeedometerVisible(false);

        inflate.animate().setDuration(0).translationYBy(700.0f).start();
        Utils.ShowLayout(inflate, true);
        inflate.animate().translationY(0f).setDuration(200).start();
    }

    private void ensureBottomLayout() {
        ViewGroup p = parent;

        if (p instanceof android.widget.FrameLayout) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.gravity = android.view.Gravity.BOTTOM;
            inflate.setLayoutParams(lp);

        } else if (p instanceof android.widget.RelativeLayout) {
            android.widget.RelativeLayout.LayoutParams lp =
                    new android.widget.RelativeLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
            lp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM, android.widget.RelativeLayout.TRUE);
            lp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_START, android.widget.RelativeLayout.TRUE);
            lp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END, android.widget.RelativeLayout.TRUE);
            inflate.setLayoutParams(lp);

        } else if (p instanceof androidx.constraintlayout.widget.ConstraintLayout) {
            androidx.constraintlayout.widget.ConstraintLayout.LayoutParams lp =
                    new androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
            lp.bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
            lp.startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
            lp.endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
            inflate.setLayoutParams(lp);

        } else {
            // дефолт: займи всю ширину
            ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            inflate.setLayoutParams(lp);
        }
    }

    // ====== ДОБАВЛЕНО: управление видимостью спидометра прямо отсюда ======
    private void setSpeedometerVisible(boolean visible) {
        // предполагаем, что корневой layout спидометра имеет id R.id.speedometerMainLayout
        View speedo = activity.findViewById(R.id.speedometer_main_layout);
        if (speedo != null) {
            speedo.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }
}
