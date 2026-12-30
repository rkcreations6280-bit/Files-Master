package com.mt.filesmaster.ui;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.mt.filesmaster.R;
import com.mt.filesmaster.core.FileNode;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class FileListAdapter extends RecyclerView.Adapter<FileListAdapter.Holder> {
    public interface Listener {
        void onOpen(FileNode node);

        void onMore(FileNode node, View anchor);
    }

    private final List<FileNode> items = new ArrayList<>();
    private final Listener listener;
    private final DateFormat dateFormat =
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault());

    public FileListAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<FileNode> nodes) {
        items.clear();
        if (nodes != null) items.addAll(nodes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_file_row, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        final FileNode node = items.get(position);
        h.name.setText(node.name);

        if (node.directory) {
            h.meta.setText(R.string.folder_meta_fmt);
            h.icon.setImageResource(R.drawable.ic_folder);
            int color = ContextCompat.getColor(h.itemView.getContext(), R.color.cat_downloads);
            tintIcon(h, color);
        } else {
            h.meta.setText(formatSize(node.size) + " · " + dateFormat.format(new Date(node.modified)));
            h.icon.setImageResource(R.drawable.ic_file);
            int color = ContextCompat.getColor(h.itemView.getContext(), R.color.cat_audio);
            tintIcon(h, color);
        }

        h.itemView.setOnClickListener(v -> listener.onOpen(node));
        h.more.setOnClickListener(v -> listener.onMore(node, v));
    }

    private void tintIcon(Holder h, int color) {
        h.icon.setColorFilter(0xFFFFFFFF);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(h.itemView.getResources().getDimension(R.dimen.radius_s));
        bg.setColor(color);
        h.iconBg.setBackground(bg);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double v = bytes;
        String[] units = {"KB", "MB", "GB", "TB"};
        int i = -1;
        do {
            v /= 1024.0;
            i++;
        } while (v >= 1024 && i < units.length - 1);
        return String.format(Locale.US, i == 0 ? "%.0f %s" : "%.1f %s", v, units[i]);
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final View iconBg;
        final ImageView icon;
        final TextView name;
        final TextView meta;
        final View more;

        Holder(View v) {
            super(v);
            iconBg = v.findViewById(R.id.icon_bg);
            icon = v.findViewById(R.id.icon);
            name = v.findViewById(R.id.name);
            meta = v.findViewById(R.id.meta);
            more = v.findViewById(R.id.btn_more);
        }
    }
}
