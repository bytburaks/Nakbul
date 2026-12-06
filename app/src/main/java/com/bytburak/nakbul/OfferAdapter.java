package com.bytburak.nakbul;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OfferAdapter
        extends RecyclerView.Adapter<
        OfferAdapter.OfferViewHolder> {

    public interface OfferActionListener {

        void onAccept(OfferListing offer);

        void onReject(OfferListing offer);
    }

    private final List<OfferListing> offerList;
    private final OfferActionListener listener;

    public OfferAdapter(
            List<OfferListing> offerList,
            OfferActionListener listener
    ) {
        this.offerList = offerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OfferViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_offer_card,
                        parent,
                        false
                );

        return new OfferViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull OfferViewHolder holder,
            int position
    ) {

        OfferListing offer =
                offerList.get(position);

        holder.tvOfferLoadTitle.setText(
                offer.getLoadTitle()
        );

        holder.tvOfferRoute.setText(
                offer.getRoute()
        );

        holder.tvOfferBidder.setText(
                "Teklif veren: "
                        + offer.getBidderText()
        );

        holder.tvOfferAmount.setText(
                offer.getAmountText()
        );

        String description =
                offer.getDescription();

        if (description == null
                || description.trim().isEmpty()) {

            holder.tvOfferDescription.setText(
                    "Açıklama belirtilmedi."
            );

        } else {

            holder.tvOfferDescription.setText(
                    description
            );
        }

        holder.tvOfferStatus.setText(
                offer.getStatus()
        );

        boolean waiting =
                "Bekliyor".equalsIgnoreCase(
                        offer.getStatus()
                );

        holder.btnAcceptOffer.setVisibility(
                waiting ? View.VISIBLE : View.GONE
        );

        holder.btnRejectOffer.setVisibility(
                waiting ? View.VISIBLE : View.GONE
        );

        holder.btnAcceptOffer.setOnClickListener(
                view -> {

                    if (listener != null) {
                        listener.onAccept(offer);
                    }
                }
        );

        holder.btnRejectOffer.setOnClickListener(
                view -> {

                    if (listener != null) {
                        listener.onReject(offer);
                    }
                }
        );
    }

    @Override
    public int getItemCount() {
        return offerList.size();
    }

    static class OfferViewHolder
            extends RecyclerView.ViewHolder {

        private final TextView tvOfferLoadTitle;
        private final TextView tvOfferRoute;
        private final TextView tvOfferBidder;
        private final TextView tvOfferAmount;
        private final TextView tvOfferDescription;
        private final TextView tvOfferStatus;

        private final Button btnAcceptOffer;
        private final Button btnRejectOffer;

        public OfferViewHolder(
                @NonNull View itemView
        ) {
            super(itemView);

            tvOfferLoadTitle = itemView.findViewById(
                    R.id.tvOfferLoadTitle
            );

            tvOfferRoute = itemView.findViewById(
                    R.id.tvOfferRoute
            );

            tvOfferBidder = itemView.findViewById(
                    R.id.tvOfferBidder
            );

            tvOfferAmount = itemView.findViewById(
                    R.id.tvOfferAmount
            );

            tvOfferDescription = itemView.findViewById(
                    R.id.tvOfferDescription
            );

            tvOfferStatus = itemView.findViewById(
                    R.id.tvOfferStatus
            );

            btnAcceptOffer = itemView.findViewById(
                    R.id.btnAcceptOffer
            );

            btnRejectOffer = itemView.findViewById(
                    R.id.btnRejectOffer
            );
        }
    }
}