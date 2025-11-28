package com.example.feedapp.ui.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.example.feedapp.R;

public class SwipeToDeleteCallback extends ItemTouchHelper.SimpleCallback {
    private FeedAdapter adapter;
    private Drawable deleteIcon;
    private ColorDrawable background;

    public SwipeToDeleteCallback(FeedAdapter adapter, Context context) {
        super(0, ItemTouchHelper.RIGHT);
        this.adapter = adapter;
        deleteIcon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_delete);
        background = new ColorDrawable(Color.RED);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
        return false;
    }

    @Override
    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        int position = viewHolder.getAdapterPosition();
        adapter.deleteItem(position);
    }

    @Override
    public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);

        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX > 0) {
            android.view.View itemView = viewHolder.itemView;
            int itemHeight = itemView.getBottom() - itemView.getTop();

            // Draw red background
            background.setBounds(itemView.getLeft(), itemView.getTop(), (int) (itemView.getLeft() + dX), itemView.getBottom());
            background.draw(c);

            // Draw delete icon
            int iconMargin = (itemHeight - deleteIcon.getIntrinsicHeight()) / 2;
            int iconTop = itemView.getTop() + iconMargin;
            int iconLeft = itemView.getLeft() + iconMargin;
            int iconRight = iconLeft + deleteIcon.getIntrinsicWidth();
            int iconBottom = iconTop + deleteIcon.getIntrinsicHeight();

            deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
            deleteIcon.draw(c);
        }
    }
}