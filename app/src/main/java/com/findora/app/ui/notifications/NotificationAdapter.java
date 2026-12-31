package com.findora.app.ui.notifications;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.findora.app.R;
import com.findora.app.model.Notification;
import com.findora.app.util.DateUtils;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying user notifications with unread styling and type icons.
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    public interface OnNotificationClickListener {
        void onClick(@NonNull Notification notification);
    }

    private final List<Notification> items = new ArrayList<>();
    private final OnNotificationClickListener listener;

    public NotificationAdapter(@NonNull OnNotificationClickListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<Notification> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView card;
        private final FrameLayout iconBg;
        private final ImageView iconView;
        private final TextView tvTitle;
        private final TextView tvMessage;
        private final TextView tvTime;
        private final View dotUnread;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardNotification);
            iconBg = itemView.findViewById(R.id.flNotifIconBg);
            iconView = itemView.findViewById(R.id.ivNotifIcon);
            tvTitle = itemView.findViewById(R.id.tvNotifTitle);
            tvMessage = itemView.findViewById(R.id.tvNotifMessage);
            tvTime = itemView.findViewById(R.id.tvNotifTime);
            dotUnread = itemView.findViewById(R.id.dotUnread);
        }

        void bind(@NonNull Notification notification, @NonNull OnNotificationClickListener listener) {
            Context context = itemView.getContext();

            if (Notification.TYPE_MATCH.equalsIgnoreCase(notification.getType())) {
                iconBg.setBackgroundResource(R.drawable.bg_icon_circle_purple);
                iconView.setImageResource(R.drawable.ic_search);
                iconView.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.findora_primary)));
            } else if (Notification.TYPE_CLAIM.equalsIgnoreCase(notification.getType())) {
                iconBg.setBackgroundResource(R.drawable.bg_icon_circle_blue);
                iconView.setImageResource(R.drawable.ic_message);
                iconView.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.findora_accent_blue_strong)));
            } else if (Notification.TYPE_STATUS_UPDATE.equalsIgnoreCase(notification.getType())) {
                iconBg.setBackgroundResource(R.drawable.bg_icon_circle_blue);
                iconView.setImageResource(R.drawable.ic_check_circle);
                iconView.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.findora_success)));
            } else {
                iconBg.setBackgroundResource(R.drawable.bg_icon_circle_purple);
                iconView.setImageResource(R.drawable.ic_notifications);
                iconView.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.findora_primary)));
            }

            tvTitle.setText(notification.getTitle());
            tvMessage.setText(notification.getMessage());
            tvTime.setText(DateUtils.formatRelativeTime(notification.getCreatedAt()));

            if (notification.isRead()) {
                dotUnread.setVisibility(View.GONE);
                card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.findora_surface));
            } else {
                dotUnread.setVisibility(View.VISIBLE);
                card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.findora_blue_soft));
            }

            itemView.setOnClickListener(v -> listener.onClick(notification));
        }
    }
}
