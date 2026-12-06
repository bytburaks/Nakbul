package com.bytburak.nakbul;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FreightAdapter
        extends RecyclerView.Adapter<
        FreightAdapter.FreightViewHolder> {

    public interface OnFreightClickListener {

        void onFreightClick(
                FreightListing freight
        );
    }

    private final List<FreightListing> freightList;
    private final OnFreightClickListener listener;

    public FreightAdapter(
            List<FreightListing> freightList,
            OnFreightClickListener listener
    ) {
        this.freightList = freightList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FreightViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_freight_card,
                        parent,
                        false
                );

        return new FreightViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull FreightViewHolder holder,
            int position
    ) {

        FreightListing freight =
                freightList.get(position);

        holder.tvRoute.setText(
                freight.getRoute()
        );

        holder.tvMeta.setText(
                freight.getMeta()
        );

        holder.tvCargo.setText(
                "Yük: " + freight.getCargoType()
        );

        holder.tvDistance.setText(
                freight.getDistanceText()
        );

        holder.tvPrice.setText(
                freight.getPriceText()
        );

        holder.itemView.setOnClickListener(view ->
                openFreight(freight)
        );

        holder.tvDetails.setOnClickListener(view ->
                openFreight(freight)
        );
    }

    private void openFreight(
            FreightListing freight
    ) {

        if (listener != null) {
            listener.onFreightClick(freight);
        }
    }

    @Override
    public int getItemCount() {
        return freightList.size();
    }

    static class FreightViewHolder
            extends RecyclerView.ViewHolder {

        private final TextView tvRoute;
        private final TextView tvMeta;
        private final TextView tvCargo;
        private final TextView tvDistance;
        private final TextView tvPrice;
        private final TextView tvDetails;

        public FreightViewHolder(
                @NonNull View itemView
        ) {
            super(itemView);

            tvRoute = itemView.findViewById(
                    R.id.tvRoute
            );

            tvMeta = itemView.findViewById(
                    R.id.tvMeta
            );

            tvCargo = itemView.findViewById(
                    R.id.tvCargo
            );

            tvDistance = itemView.findViewById(
                    R.id.tvDistance
            );

            tvPrice = itemView.findViewById(
                    R.id.tvPrice
            );

            tvDetails = itemView.findViewById(
                    R.id.tvDetails
            );
        }
    }
}