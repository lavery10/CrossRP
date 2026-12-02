package com.criminal.launcher;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.criminal.moscow.R;

public class NotificationManager
{
    public static void showInfoMessage(String str, Activity activity)
    {
        View inflate = activity.getLayoutInflater().inflate(R.layout.toast_inform, (ViewGroup) activity.findViewById(R.id.toast_layout_root));
        ((TextView) inflate.findViewById(R.id.br_not_text)).setText(str);
        Toast toast = new Toast(activity.getApplicationContext());
        toast.setGravity(80, 0, 0);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(inflate);
        toast.show();
    }
    public static void showErrorMessage(String str, Activity activity)
    {
        View inflate = activity.getLayoutInflater().inflate(R.layout.toast_error, (ViewGroup) activity.findViewById(R.id.toast_layout_root));
        ((TextView) inflate.findViewById(R.id.br_not_text)).setText(str);
        Toast toast = new Toast(activity.getApplicationContext());
        toast.setGravity(80, 0, 0);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(inflate);
        toast.show();
    }
}
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/