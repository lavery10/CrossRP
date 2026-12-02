package com.criminal.moscow.gui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.models.DataDialogMenu;

import java.util.List;

public class DialogMenuAdapter extends RecyclerView.Adapter<DialogMenuAdapter.DialogMenuHolder> {

    private final List<DataDialogMenu> lDataDialogMenu;
    private final OnUserClickListener onUserClickListener;

    public interface OnUserClickListener {
        void click(DataDialogMenu dataDialogMenu, View view);
    }

    public DialogMenuAdapter(List<DataDialogMenu> list, OnUserClickListener onUserClickListener) {
        this.lDataDialogMenu = list;
        this.onUserClickListener = onUserClickListener;
    }

    @Override
    public DialogMenuHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.ingame_menu2_item, parent, false);
        return new DialogMenuHolder(view);
    }

    @Override
    public void onBindViewHolder(DialogMenuHolder holder, int position) {
        DataDialogMenu item = lDataDialogMenu.get(position);

        // Устанавливаем иконку и фон
        holder.imageViewBlockButton.setImageResource(item.getImgDrawableButton());
        holder.bcgFill.setBackgroundResource(item.getbg());
    }

    @Override
    public int getItemCount() {
        return lDataDialogMenu.size();
    }

    public class DialogMenuHolder extends RecyclerView.ViewHolder {
        ConstraintLayout bcgFill;
        ImageView imageViewBlockButton;

        public DialogMenuHolder(View view) {
            super(view);
            this.imageViewBlockButton = view.findViewById(R.id.icon);
            this.bcgFill = view.findViewById(R.id.item_bg);

            view.setOnClickListener(v ->
                    onUserClickListener.click(
                            lDataDialogMenu.get(getLayoutPosition()), v
                    ));
        }
    }
}
