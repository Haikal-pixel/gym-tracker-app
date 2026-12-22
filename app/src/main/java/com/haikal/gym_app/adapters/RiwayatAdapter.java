package com.haikal.gym_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.haikal.gym_app.R;
import com.haikal.gym_app.models.SesiLatihan;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(SesiLatihan sesi);
    }

    private List<SesiLatihan> sesiList;
    private final OnItemClickListener listener;

    public RiwayatAdapter(List<SesiLatihan> sesiList, OnItemClickListener listener) {
        this.sesiList = sesiList != null ? sesiList : new ArrayList<>();
        this.listener = listener;
    }

    public void setData(List<SesiLatihan> data) {
        this.sesiList = data != null ? data : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_riwayat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SesiLatihan sesi = sesiList.get(position);

        String nama = sesi.getNamaSesi();
        holder.tvNamaSesi.setText(nama != null && !nama.trim().isEmpty()
                ? nama
                : holder.itemView.getContext().getString(R.string.sesi_default_nama));
        holder.tvTanggal.setText(formatTanggal(sesi.getTanggal()));
        holder.tvDurasi.setText(
                holder.itemView.getContext().getString(
                        R.string.format_menit,
                        sesi.getDurasiTotalMenit()
                )
        );
        holder.tvKalori.setText(
                holder.itemView.getContext().getString(
                        R.string.format_kalori,
                        sesi.getTotalKalori()
                )
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(sesi);
            }
        });
    }

    @Override
    public int getItemCount() {
        return sesiList != null ? sesiList.size() : 0;
    }

    private String formatTanggal(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "-";
        }

        String value = raw.trim();
        String datePart = value.length() >= 10 ? value.substring(0, 10) : value;

        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(datePart);
            if (date != null) {
                return new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"))
                        .format(date);
            }
        } catch (ParseException ignored) {
            // Tampilkan nilai asli kalau format tanggal tidak dikenali.
        }

        return value;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaSesi;
        private final TextView tvTanggal;
        private final TextView tvDurasi;
        private final TextView tvKalori;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaSesi = itemView.findViewById(R.id.tvNamaSesi);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvDurasi = itemView.findViewById(R.id.tvDurasi);
            tvKalori = itemView.findViewById(R.id.tvKalori);
        }
    }
}
