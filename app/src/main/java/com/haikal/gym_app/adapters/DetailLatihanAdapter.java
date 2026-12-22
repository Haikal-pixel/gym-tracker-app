package com.haikal.gym_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.haikal.gym_app.R;
import com.haikal.gym_app.models.DetailLatihan;
import com.haikal.gym_app.models.MasterLatihan;
import com.haikal.gym_app.utils.FormatUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Menampilkan detail sesi dikelompokkan per latihan: header nama latihan lalu daftar set-nya. */
public class DetailLatihanAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TIPE_HEADER = 0;
    private static final int TIPE_SET = 1;

    private static class Row {
        final int tipe;
        final String judul;      // header: nama latihan
        final String subjudul;   // header: kelompok otot + jumlah set
        final DetailLatihan detail;
        final boolean kardio;

        Row(String judul, String subjudul) {
            this.tipe = TIPE_HEADER;
            this.judul = judul;
            this.subjudul = subjudul;
            this.detail = null;
            this.kardio = false;
        }

        Row(DetailLatihan detail, boolean kardio) {
            this.tipe = TIPE_SET;
            this.judul = null;
            this.subjudul = null;
            this.detail = detail;
            this.kardio = kardio;
        }
    }

    private final List<Row> rows = new ArrayList<>();

    public DetailLatihanAdapter(List<DetailLatihan> detailList,
                                Map<Integer, MasterLatihan> masterMap) {
        List<DetailLatihan> data = detailList != null ? detailList : new ArrayList<>();
        Map<Integer, MasterLatihan> master = masterMap != null ? masterMap : new HashMap<>();

        int i = 0;
        while (i < data.size()) {
            int latihanId = data.get(i).getLatihanId();

            int j = i;
            while (j < data.size() && data.get(j).getLatihanId() == latihanId) {
                j++;
            }

            MasterLatihan m = master.get(latihanId);
            String nama = m != null ? m.getNamaLatihan() : "Latihan " + latihanId;
            String kategori = m != null ? m.getKategori() : "";
            boolean kardio = m != null && m.isKardio();
            int jumlahSet = j - i;

            String sub = (kategori.isEmpty() ? "" : kategori + " • ") + jumlahSet + (kardio ? " entri" : " set");
            rows.add(new Row(nama, sub));
            for (int k = i; k < j; k++) {
                rows.add(new Row(data.get(k), kardio));
            }
            i = j;
        }
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).tipe;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TIPE_HEADER) {
            return new HeaderHolder(inflater.inflate(R.layout.item_detail_header, parent, false));
        }
        return new SetHolder(inflater.inflate(R.layout.item_detail_latihan, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = rows.get(position);

        if (holder instanceof HeaderHolder) {
            HeaderHolder h = (HeaderHolder) holder;
            h.tvNama.setText(row.judul);
            h.tvInfo.setText(row.subjudul);
            return;
        }

        SetHolder h = (SetHolder) holder;
        DetailLatihan d = row.detail;
        String teks;

        if (row.kardio) {
            teks = d.getDurasiMenit() + " menit";
            if (d.getJarakKm() > 0) {
                teks += " • " + FormatUtils.angka(d.getJarakKm()) + " km";
            }
        } else {
            teks = "Set " + d.getSetKe() + " • " + FormatUtils.angka(d.getBebanKg())
                    + " kg × " + d.getRepetisi() + " rep";
            if (!DetailLatihan.TIPE_NORMAL.equals(d.getTipeSet())) {
                teks += " (" + d.getTipeSet() + ")";
            }
        }
        h.tvDetail.setText(teks);
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView tvNama;
        final TextView tvInfo;

        HeaderHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvHeaderNama);
            tvInfo = itemView.findViewById(R.id.tvHeaderInfo);
        }
    }

    static class SetHolder extends RecyclerView.ViewHolder {
        final TextView tvDetail;

        SetHolder(@NonNull View itemView) {
            super(itemView);
            tvDetail = itemView.findViewById(R.id.tvDetail);
        }
    }
}
