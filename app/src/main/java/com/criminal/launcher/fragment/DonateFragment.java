package com.criminal.launcher.fragment;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import android.os.Bundle;

import android.app.Dialog;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import android.view.View.OnClickListener;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.Animation;
import android.view.LayoutInflater;

import com.criminal.moscow.R;

public class DonateFragment extends Fragment {
	
	Animation animation;
	
	public Dialog dialog;
	
	public EditText nik;
    public EditText sum;
    private CheckBox iAmNotRobotCheckBox;
	
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		View inflate = inflater.inflate(R.layout.fragment_donate, container, false);
		
		TextView textView = (TextView) inflate.findViewById(R.id.rechargeButton);
		
		Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.button_click);
		
		nik = inflate.findViewById(R.id.nick_input);
        sum = inflate.findViewById(R.id.donate_sum_input);

        CheckBox checkBox = (CheckBox) inflate.findViewById(R.id.i_am_not_robot_checkbox);
        this.iAmNotRobotCheckBox = checkBox;
        checkBox.setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                iAmNotRobotCheckBox.setChecked(true);
            }
        });
		
		textView.setOnClickListener(new OnClickListener() {
            public void onClick(View v) {
                v.startAnimation(animation);
				onClickDeposit();
            }
        });
        return inflate;
    }
	
	public void onClickDeposit() {
        if (nik.getText().toString().isEmpty()) {
            Toast.makeText(getActivity(), "Введите ник!", 1).show();
        } else if (!nik.getText().toString().contains("_")) {
            Toast.makeText(getActivity(),"Ник должен иметь \"_\"!", 1).show();
        } else if (nik.getText().toString().length() < 4) {
            Toast.makeText(getActivity(), "Минимальная длина ника 4 символа!", 1).show();
        } else if (this.sum.getText().toString().isEmpty()) {
            Toast.makeText(getActivity(), "Введите сумму!", 1).show();
        } else {
            DialogNew();
        }
    }

    private void DialogNew()
    {
        Dialog dialog2 = new Dialog(getActivity());
        dialog2.setContentView(R.layout.item_dialog_settings);
        dialog2.setCancelable(false);
        dialog2.getWindow().setBackgroundDrawableResource(R.drawable.dialog_background);
        ((TextView) dialog2.findViewById(R.id.message)).setText("Донат временно не работает!");
        ((TextView) dialog2.findViewById(R.id.ok2)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog2.hide();
            }
        });
        ((TextView) dialog2.findViewById(R.id.cancel2)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog2.hide();
            }
        });
        dialog2.show();
    }
}
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/