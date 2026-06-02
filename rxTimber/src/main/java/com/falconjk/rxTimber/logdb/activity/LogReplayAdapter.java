package com.falconjk.rxTimber.logdb.activity;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.falconjk.rxTimber.R;
import com.falconjk.rxTimber.logdb.db.LogDbEntry;
import com.falconjk.rxTimber.logdb.replay.LogEntryTimeUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LogReplayAdapter extends RecyclerView.Adapter<LogReplayAdapter.ViewHolder> {
    private final List<LogDbEntry> entries = new ArrayList<>();
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault());

    public void append(LogDbEntry entry) {
        entries.add(entry);
        notifyItemInserted(entries.size() - 1);
    }

    public void clear() {
        int size = entries.size();
        entries.clear();
        notifyItemRangeRemoved(0, size);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_log_replay, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LogDbEntry entry = entries.get(position);
        long eventMs = LogEntryTimeUtil.effectiveEventTimeMs(entry);
        holder.tvTime.setText(timeFormat.format(new Date(eventMs)));
        holder.tvLevel.setText(entry.getLogLevel());
        holder.tvLevel.setTextColor(levelColor(entry.getLogLevel()));
        holder.tvTag.setText(entry.getTag() != null ? entry.getTag() : "");
        holder.tvMessage.setText(entry.getMessage() != null ? entry.getMessage() : "");
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    private static int levelColor(String level) {
        if (level == null) {
            return Color.DKGRAY;
        }
        switch (level) {
            case "ERROR":
            case "ASSERT":
                return Color.parseColor("#e74c3c");
            case "WARN":
                return Color.parseColor("#f39c12");
            case "INFO":
                return Color.parseColor("#27ae60");
            case "DEBUG":
                return Color.parseColor("#3498db");
            default:
                return Color.DKGRAY;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTime;
        final TextView tvLevel;
        final TextView tvTag;
        final TextView tvMessage;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvLevel = itemView.findViewById(R.id.tv_level);
            tvTag = itemView.findViewById(R.id.tv_tag);
            tvMessage = itemView.findViewById(R.id.tv_message);
        }
    }
}
