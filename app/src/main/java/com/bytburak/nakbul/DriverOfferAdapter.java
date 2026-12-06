package com.bytburak.nakbul;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DriverOfferAdapter
        extends RecyclerView.Adapter<
        DriverOfferAdapter.DriverOfferViewHolder> {

    public interface OnLoadClickListener {

        void onLoadClick(OfferListing offer);
    }

    private final List<OfferListing> offerList;
    private final OnLoadClickListener listener;

    public DriverOfferAdapter(
            List<OfferListing> offerList,
            OnLoadClickListener listener
    ) {
        this.offerList = offerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DriverOfferViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_driver_offer_card,
                        parent,
                        false
                );

        return new DriverOfferViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DriverOfferViewHolder holder,
            int position
    ) {

        OfferListing offer =
                offerList.get(position);

        holder.tvDriverOfferTitle.setText(
                offer.getLoadTitle()
        );

        holder.tvDriverOfferRoute.setText(
                offer.getRoute()
        );

        holder.tvDriverOfferAmount.setText(
                offer.getAmountText()
        );

        holder.tvDriverOfferStatus.setText(
                offer.getStatus()
        );

        String description =
                offer.getDescription();

        if (description == null
                || description.trim().isEmpty()) {

            holder.tvDriverOfferDescription.setText(
                    "Açıklama belirtilmedi."
            );

        } else {

            holder.tvDriverOfferDescription.setText(
                    description
            );
        }

        setStatusColor(
                holder.tvDriverOfferStatus,
                offer.getStatus()
        );

        holder.btnDriverOpenLoad.setOnClickListener(
                view -> {

                    if (listener != null) {
                        listener.onLoadClick(offer);
                    }
                }
        );

        holder.itemView.setOnClickListener(
                view -> {

                    if (listener != null) {
                        listener.onLoadClick(offer);
                    }
                }
        );
    }

    private void setStatusColor(
            TextView statusView,
            String status
    ) {

        if ("Kabul Edildi".equalsIgnoreCase(status)) {

            statusView.setTextColor(
                    Color.parseColor("#16834D")
            );

            statusView.setBackgroundColor(
                    Color.parseColor("#E5F6EC")
            );

        } else if ("Reddedildi".equalsIgnoreCase(status)) {

            statusView.setTextColor(
                    Color.parseColor("#B3261E")
            );

            statusView.setBackgroundColor(
                    Color.parseColor("#FCE8E6")
            );

        } else {

            statusView.setTextColor(
                    Color.parseColor("#C45E00")
            );

            statusView.setBackgroundColor(
                    Color.parseColor("#FFF2E5")
            );
        }
    }

    @Override
    public int getItemCount() {
        return offerList.size();
    }

    static class DriverOfferViewHolder
            extends RecyclerView.ViewHolder {

        private final TextView tvDriverOfferTitle;
        private final TextView tvDriverOfferRoute;
        private final TextView tvDriverOfferAmount;
        private final TextView tvDriverOfferDescription;
        private final TextView tvDriverOfferStatus;
        private final Button btnDriverOpenLoad;

        public DriverOfferViewHolder(
                @NonNull View itemView
        ) {
            super(itemView);

            tvDriverOfferTitle = itemView.findViewById(
                    R.id.tvDriverOfferTitle
            );

            tvDriverOfferRoute = itemView.findViewById(
                    R.id.tvDriverOfferRoute
            );

            tvDriverOfferAmount = itemView.findViewById(
                    R.id.tvDriverOfferAmount
            );

            tvDriverOfferDescription = itemView.findViewById(
                    R.id.tvDriverOfferDescription
            );

            tvDriverOfferStatus = itemView.findViewById(
                    R.id.tvDriverOfferStatus
            );

            btnDriverOpenLoad = itemView.findViewById(
                    R.id.btnDriverOpenLoad
            );
        }
    }
}