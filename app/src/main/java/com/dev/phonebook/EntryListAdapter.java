package com.dev.phonebook;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class EntryListAdapter extends RecyclerView.Adapter<EntryListAdapter.EntryHolder> {

    public interface ActionHandler {
        void onTap(PhoneEntry entry, int pos);
        void onHold(PhoneEntry entry, int pos);
    }

    private List<PhoneEntry> shown;
    private List<PhoneEntry> full;
    private final ActionHandler handler;

    public EntryListAdapter(List<PhoneEntry> data, ActionHandler handler) {
        this.shown   = new ArrayList<>(data);
        this.full    = new ArrayList<>(data);
        this.handler = handler;
    }

    @NonNull
    @Override
    public EntryHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new EntryHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryHolder holder, int pos) {
        PhoneEntry e = shown.get(pos);
        holder.tvName.setText(e.getName());
        holder.tvPhone.setText(e.getPhone());

        // Build initials avatar
        String display = e.getName() != null ? e.getName().trim() : "?";
        String[] tokens = display.split("\\s+");
        String initials = tokens.length >= 2
                ? "" + tokens[0].charAt(0) + tokens[1].charAt(0)
                : display.length() >= 2 ? display.substring(0, 2) : display;
        holder.tvAvatar.setText(initials.toUpperCase());

        // Sync indicator
        holder.syncBadge.setVisibility(e.getId() > 0 ? View.VISIBLE : View.INVISIBLE);

        // Fade-in animation
        holder.itemView.setAlpha(0f);
        holder.itemView.animate()
                .alpha(1f)
                .translationYBy(-8f)
                .setDuration(250)
                .setStartDelay(pos * 35L)
                .start();

        holder.itemView.setOnClickListener(v -> {
            if (handler != null) handler.onTap(e, pos);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (handler != null) handler.onHold(e, pos);
            return true;
        });
    }

    @Override
    public int getItemCount() { return shown.size(); }

    public void refresh(List<PhoneEntry> newData) {
        shown = new ArrayList<>(newData);
        full  = new ArrayList<>(newData);
        notifyDataSetChanged();
    }

    public void append(PhoneEntry e) {
        shown.add(e);
        full.add(e);
        notifyItemInserted(shown.size() - 1);
    }

    public void deleteAt(int pos) {
        PhoneEntry removed = shown.get(pos);
        shown.remove(pos);
        full.remove(removed);
        notifyItemRemoved(pos);
    }

    public PhoneEntry get(int pos) { return shown.get(pos); }

    public void applyFilter(String term) {
        shown.clear();
        if (term.isEmpty()) {
            shown.addAll(full);
        } else {
            String lc = term.toLowerCase();
            for (PhoneEntry e : full) {
                if (e.getName().toLowerCase().contains(lc)
                        || e.getPhone().toLowerCase().contains(lc)) {
                    shown.add(e);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class EntryHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvAvatar;
        View     syncBadge;

        EntryHolder(@NonNull View v) {
            super(v);
            tvName    = v.findViewById(R.id.tvName);
            tvPhone   = v.findViewById(R.id.tvPhone);
            tvAvatar  = v.findViewById(R.id.tvAvatar);
            syncBadge = v.findViewById(R.id.syncDot);
        }
    }
}
