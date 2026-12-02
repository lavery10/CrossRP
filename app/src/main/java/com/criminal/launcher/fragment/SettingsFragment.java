package com.criminal.launcher.fragment;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.criminal.moscow.R;
import com.criminal.launcher.NewCacheChecker;
import com.criminal.launcher.NotificationManager;
import com.criminal.launcher.activity.LoaderActivity;
import com.criminal.launcher.domain.enums.DownloadType;
import com.criminal.launcher.domain.enums.NativeStorageElements;

import java.io.File;

import com.criminal.launcher.storage.NativeStorage;
import com.criminal.launcher.ui.dialogs.ConfirmDialog;
import com.criminal.launcher.utils.FileUtils;
import com.criminal.launcher.utils.MainUtils;
import com.tuyenmonkey.mkloader.MKLoader;

public class SettingsFragment extends Fragment {

    Animation animation;
    public EditText nickname;
    String nickName;
    private MKLoader mkLoader;

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View inflate = inflater.inflate(R.layout.fragment_settings, container, false);

        Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.button_click);

        nickname = (EditText) inflate.findViewById(R.id.editText);
        mkLoader = (MKLoader) inflate.findViewById(R.id.mkloaersettings);

        InitLogic();

        ((TextView) inflate.findViewById(R.id.reinstallGame)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                v.startAnimation(animation);
                performReinstallGameButtonAction();
            }
        });

        ((TextView) inflate.findViewById(R.id.resetSettings)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                v.startAnimation(animation);
            }
        });
        ((ImageView) inflate.findViewById(R.id.telegramButton)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                v.startAnimation(animation);
                startActivity(new Intent("android.intent.action.VIEW", Uri.parse("")));
            }
        });
        ((ImageView) inflate.findViewById(R.id.instagramButton)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                v.startAnimation(animation);
            }
        });
        ((ImageView) inflate.findViewById(R.id.vkButton)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                v.startAnimation(animation);
            }
        });
        ((ImageView) inflate.findViewById(R.id.discordButton)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                v.startAnimation(animation);
            }
        });

        ((TextView) inflate.findViewById(R.id.checkFilesButton)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mkLoader.setVisibility(View.VISIBLE);
                new Handler().postDelayed(this::hideLoader, 4000);
            }
            private void hideLoader() {
                mkLoader.setVisibility(View.GONE);
                if (NewCacheChecker.CheckValidCache())
                {
                    NotificationManager.showInfoMessage("Актуальная версия!", getActivity());
                }
                else
                {
                    NotificationManager.showErrorMessage("Устарелая версия!", getActivity());
                }
            }
        });

        ((EditText) nickname).setOnEditorActionListener(new EditText.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || event.getAction() == KeyEvent.ACTION_DOWN
                                && event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                    NativeStorage.addClientProperty(NativeStorageElements.NICKNAME, nickname.getText().toString(), getActivity());
                    Toast.makeText(getActivity(), "Игровой никнейм сохранен!", Toast.LENGTH_SHORT).show();
                }
                return false;
            }
        });
        return inflate;
    }

    private void InitLogic() {
        String nick = NativeStorage.getClientProperty(NativeStorageElements.NICKNAME, this.getActivity());
        nickname.setText(nick);
    }
    private void performReinstallGameButtonAction() {
        ConfirmDialog confirmDialog = new ConfirmDialog(getActivity());
        confirmDialog.setOnDialogCloseListener(this::onConfirmReinstallFinished);
        confirmDialog.createDialog();
    }
    private void onConfirmReinstallFinished(Boolean isConfirm) {
        if (isConfirm) {
            File gameDirectory = (new File(getActivity().getExternalFilesDir(null).toString()));
            FileUtils.delete(gameDirectory);
            MainUtils.setType(DownloadType.LOAD_ALL_CACHE);

            startActivity(new Intent(getActivity(), LoaderActivity.class));
        }
    }
	public boolean checkValidNick(View inflate){
		EditText nick = (EditText) inflate.findViewById(R.id.editText);
		if(nick.getText().toString().isEmpty()) {
			Toast.makeText(getActivity(), "Введите ник", Toast.LENGTH_SHORT).show();
			return false;
		}
		if(!(nick.getText().toString().contains("_"))){
			Toast.makeText(getActivity(), "Ник должен содержать символ \"_\"", Toast.LENGTH_SHORT).show();
			return false;
		}
		if(nick.getText().toString().length() < 4){
			Toast.makeText(getActivity(), "Длина ника должна быть не менее 4 символов", Toast.LENGTH_SHORT).show();
			return false;
		}
		return true;
	}
}
/**********************
 *******************
ERROR
 *******************
 **********************/