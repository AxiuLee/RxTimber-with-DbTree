package com.falconjk.rxTimber.logdb.activity;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;

import com.falconjk.rxTimber.R;

import java.util.ArrayList;
import java.util.List;

public class SessionListAdapter extends BaseAdapter {

    public interface SessionActionListener {
        void onReplay(String sessionId);

        void onExport(String sessionId);
    }

    private final List<String> sessions = new ArrayList<>();
    private SessionActionListener listener;

    public void setListener(SessionActionListener listener) {
        this.listener = listener;
    }

    public void setSessions(List<String> sessionIds) {
        sessions.clear();
        if (sessionIds != null) {
            sessions.addAll(sessionIds);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return sessions.size();
    }

    @Nullable
    @Override
    public String getItem(int position) {
        if (position < 0 || position >= sessions.size()) {
            return null;
        }
        return sessions.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_session_list, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        String sessionId = sessions.get(position);
        holder.tvSessionId.setText(sessionId);
        holder.btnReplay.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReplay(sessionId);
            }
        });
        holder.btnExport.setOnClickListener(v -> {
            if (listener != null) {
                listener.onExport(sessionId);
            }
        });

        return convertView;
    }

    private static final class ViewHolder {
        final TextView tvSessionId;
        final AppCompatButton btnReplay;
        final AppCompatButton btnExport;

        ViewHolder(View root) {
            tvSessionId = root.findViewById(R.id.tv_session_id);
            btnReplay = root.findViewById(R.id.btn_replay);
            btnExport = root.findViewById(R.id.btn_export);
        }
    }
}
