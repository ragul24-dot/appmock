package com.findora.app.ui.home;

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
import com.findora.app.model.ItemReport;
import com.findora.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying recent lost and found item cards on the Home dashboard.
 */
public class ItemReportAdapter extends RecyclerView.Adapter<ItemReportAdapter.ReportViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(@NonNull ItemReport report);
    }

    private final List<ItemReport> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public ItemReportAdapter(@NonNull OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<ItemReport> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_card, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ReportViewHolder extends RecyclerView.ViewHolder {

        private final FrameLayout iconBg;
        private final ImageView iconView;
        private final TextView typeBadge;
        private final TextView categoryView;
        private final TextView timeView;
        private final TextView titleView;
        private final TextView descView;
        private final TextView locationView;
        private final TextView statusView;

        ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            iconBg = itemView.findViewById(R.id.flItemIconBg);
            iconView = itemView.findViewById(R.id.ivItemIcon);
            typeBadge = itemView.findViewById(R.id.tvItemTypeBadge);
            categoryView = itemView.findViewById(R.id.tvItemCategory);
            timeView = itemView.findViewById(R.id.tvItemTime);
            titleView = itemView.findViewById(R.id.tvItemTitle);
            descView = itemView.findViewById(R.id.tvItemDescription);
            locationView = itemView.findViewById(R.id.tvItemLocation);
            statusView = itemView.findViewById(R.id.tvItemStatus);
        }

        void bind(@NonNull ItemReport report, @NonNull OnItemClickListener listener) {
            Context context = itemView.getContext();
            boolean isLost = report.isLost();

            if (isLost) {
                iconBg.setBackgroundResource(R.drawable.bg_icon_circle_purple);
                iconView.setImageResource(R.drawable.ic_lost_item);
                iconView.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.findora_primary)));
                typeBadge.setBackgroundResource(R.drawable.bg_status_lost);
                typeBadge.setTextColor(ContextCompat.getColor(context, R.color.findora_primary));
                typeBadge.setText(R.string.badge_lost);
            } else {
                iconBg.setBackgroundResource(R.drawable.bg_icon_circle_blue);
                iconView.setImageResource(R.drawable.ic_found_item);
                iconView.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.findora_accent_blue_strong)));
                typeBadge.setBackgroundResource(R.drawable.bg_status_found);
                typeBadge.setTextColor(ContextCompat.getColor(context, R.color.findora_on_blue_soft));
                typeBadge.setText(R.string.badge_found);
            }

            categoryView.setText(report.getCategoryName());
            timeView.setText(DateUtils.formatRelativeTime(report.getCreatedAt()));
            titleView.setText(report.getTitle());
            descView.setText(report.getDescription());
            locationView.setText(report.getLocation());
            statusView.setText(report.getStatus());

            int statusColorRes;
            if (ItemReport.STATUS_RESOLVED.equalsIgnoreCase(report.getStatus())) {
                statusColorRes = R.color.findora_success;
            } else if (ItemReport.STATUS_CLAIMED.equalsIgnoreCase(report.getStatus())) {
                statusColorRes = R.color.findora_warning;
            } else {
                statusColorRes = R.color.findora_accent_blue_strong;
            }
            statusView.setTextColor(ContextCompat.getColor(context, statusColorRes));

            itemView.setOnClickListener(v -> listener.onItemClick(report));
        }
    }
}
