package com.bytburak.nakbul;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OwnerLoadAdapter extends RecyclerView.Adapter<OwnerLoadAdapter.Holder> {
    public interface Listener {
        void onDetail(OwnerLoadItem item);
        void onEdit(OwnerLoadItem item);
        void onDelete(OwnerLoadItem item);
        void onCancel(OwnerLoadItem item);
        void onComplete(OwnerLoadItem item);
        void onTrack(OwnerLoadItem item);
    }

    private final List<OwnerLoadItem> items;
    private final Listener listener;

    public OwnerLoadAdapter(List<OwnerLoadItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_owner_load, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        OwnerLoadItem item = items.get(position);
        holder.title.setText(item.getTitle());
        holder.route.setText(item.getRoute());
        holder.status.setText("Durum: " + item.getStatus());
        holder.schedule.setText(item.getLoadScope() + " • Hazır olma: " + item.getReadyDate());
        holder.offers.setText(item.getOfferCount() + " teklif");
        boolean hasCarrier = item.getAcceptedBidderId() != null && !item.getAcceptedBidderId().isEmpty();
        holder.carrier.setText(hasCarrier ? "Taşıyıcı atandı" : "Taşıyıcı bekleniyor");
        boolean active = "Aktif".equalsIgnoreCase(item.getStatus());
        holder.edit.setVisibility(active ? View.VISIBLE : View.GONE);
        boolean closed = "Tamamlandı".equalsIgnoreCase(item.getStatus())
                || "İptal Edildi".equalsIgnoreCase(item.getStatus());
        holder.delete.setVisibility(active || closed ? View.VISIBLE : View.GONE);
        boolean assigned = "Taşıyıcı Bulundu".equalsIgnoreCase(item.getStatus());
        holder.cancel.setVisibility(active ? View.VISIBLE : View.GONE);
        holder.complete.setVisibility(assigned ? View.VISIBLE : View.GONE);
        boolean trackable = assigned
                || "Yük Alındı".equalsIgnoreCase(item.getStatus())
                || "Yolda".equalsIgnoreCase(item.getStatus())
                || "Teslim Edildi".equalsIgnoreCase(item.getStatus());
        holder.track.setVisibility(trackable ? View.VISIBLE : View.GONE);
        holder.detail.setOnClickListener(v -> listener.onDetail(item));
        holder.edit.setOnClickListener(v -> listener.onEdit(item));
        holder.delete.setOnClickListener(v -> listener.onDelete(item));
        holder.cancel.setOnClickListener(v -> listener.onCancel(item));
        holder.complete.setOnClickListener(v -> listener.onComplete(item));
        holder.track.setOnClickListener(v -> listener.onTrack(item));
    }

    @Override public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, route, status, schedule, offers, carrier;
        final Button detail, edit, delete, cancel, complete, track;
        Holder(@NonNull View view) {
            super(view);
            title = view.findViewById(R.id.tvOwnerLoadTitle);
            route = view.findViewById(R.id.tvOwnerLoadRoute);
            status = view.findViewById(R.id.tvOwnerLoadStatus);
            schedule = view.findViewById(R.id.tvOwnerLoadSchedule);
            offers = view.findViewById(R.id.tvOwnerLoadOffers);
            carrier = view.findViewById(R.id.tvOwnerLoadCarrier);
            detail = view.findViewById(R.id.btnOwnerLoadDetail);
            edit = view.findViewById(R.id.btnOwnerLoadEdit);
            delete = view.findViewById(R.id.btnOwnerLoadDelete);
            cancel = view.findViewById(R.id.btnOwnerLoadCancel);
            complete = view.findViewById(R.id.btnOwnerLoadComplete);
            track = view.findViewById(R.id.btnOwnerLoadTrack);
        }
    }
}
