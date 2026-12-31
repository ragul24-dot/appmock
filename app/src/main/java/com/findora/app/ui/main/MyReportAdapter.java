package com.findora.app.ui.main;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.findora.app.R;
import com.findora.app.model.ItemReport;
import com.findora.app.util.DateUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for the current user's own reports with inline Edit, Resolve, and Delete actions.
 */
public class MyReportAdapter extends RecyclerView.Adapter<MyReportAdapter.ViewHolder> {

    public interface ReportActionListener {
        void onOpenDetails(@NonNull ItemReport report);
        void onEdit(@NonNull ItemReport report);
        void onToggleResolved(@NonNull ItemReport report);
        void onDelete(@NonNull ItemReport report);
    }

    private final List<ItemReport> items = new ArrayList<>();
    private final ReportActionListener listener;

    public MyReportAdapter(@NonNull ReportActionListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<ItemReport> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_report_card, parent, false);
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

        private final TextView tvTypeBadge;
        private final TextView tvStatusBadge;
        private final TextView tvTime;
        private final TextView tvTitle;
        private final TextView tvDescription;
        private final TextView tvLocation;
        private final MaterialButton btnEdit;
        private final MaterialButton btnResolve;
        private final MaterialButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTypeBadge = itemView.findViewById(R.id.tvMyTypeBadge);
            tvStatusBadge = itemView.findViewById(R.id.tvMyStatusBadge);
            tvTime = itemView.findViewById(R.id.tvMyTime);
            tvTitle = itemView.findViewById(R.id.tvMyTitle);
            tvDescription = itemView.findViewById(R.id.tvMyDescription);
            tvLocation = itemView.findViewById(R.id.tvMyLocation);
            btnEdit = itemView.findViewById(R.id.btnMyEdit);
            btnResolve = itemView.findViewById(R.id.btnMyResolve);
            btnDelete = itemView.findViewById(R.id.btnMyDelete);
        }

        void bind(@NonNull ItemReport report, @NonNull ReportActionListener listener) {
            Context context = itemView.getContext();
            if (report.isLost()) {
                tvTypeBadge.setBackgroundResource(R.drawable.bg_status_lost);
                tvTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.findora_primary));
                tvTypeBadge.setText(R.string.badge_lost);
            } else {
                tvTypeBadge.setBackgroundResource(R.drawable.bg_status_found);
                tvTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.findora_on_blue_soft));
                tvTypeBadge.setText(R.string.badge_found);
            }

            tvStatusBadge.setText(report.getStatus());
            int statusColor = report.isResolved()
                    ? R.color.findora_success
                    : ItemReport.STATUS_CLAIMED.equalsIgnoreCase(report.getStatus())
                    ? R.color.findora_warning
                    : R.color.findora_accent_blue_strong;
            tvStatusBadge.setTextColor(ContextCompat.getColor(context, statusColor));

            tvTime.setText(DateUtils.formatRelativeTime(report.getCreatedAt()));
            tvTitle.setText(report.getTitle());
            tvDescription.setText(report.getDescription());
            tvLocation.setText(report.getLocation());

            btnResolve.setText(report.isResolved() ? R.string.btn_reopen_short : R.string.btn_resolve_short);

            itemView.setOnClickListener(v -> listener.onOpenDetails(report));
            btnEdit.setOnClickListener(v -> listener.onEdit(report));
            btnResolve.setOnClickListener(v -> listener.onToggleResolved(report));
            btnDelete.setOnClickListener(v -> listener.onDelete(report));
        }
    }
}
