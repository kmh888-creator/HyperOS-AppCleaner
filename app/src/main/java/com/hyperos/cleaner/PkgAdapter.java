package com.hyperos.cleaner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PkgAdapter extends RecyclerView.Adapter<PkgAdapter.VH> {

    public interface Listener {
        void onToggle(PkgEntry entry, boolean checked);
    }

    private final List<PkgEntry> data;
    private final Listener listener;

    public PkgAdapter(List<PkgEntry> data, Listener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pkg, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        PkgEntry e = data.get(position);
        h.checkBox.setOnCheckedChangeListener(null);
        h.checkBox.setChecked(e.checked);
        h.title.setText(e.label);
        h.pkg.setText(e.pkg);
        h.note.setText(e.note);
        h.status.setText(e.installed ? "已安装" : "已卸载 · 可恢复");
        h.status.setSelected(e.installed);
        h.checkBox.setOnCheckedChangeListener((b, checked) -> {
            e.checked = checked;
            listener.onToggle(e, checked);
        });
        h.itemView.setOnClickListener(v -> h.checkBox.toggle());
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView title, pkg, note, status;

        VH(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBox);
            title = itemView.findViewById(R.id.title);
            pkg = itemView.findViewById(R.id.pkg);
            note = itemView.findViewById(R.id.note);
            status = itemView.findViewById(R.id.status);
        }
    }
}
