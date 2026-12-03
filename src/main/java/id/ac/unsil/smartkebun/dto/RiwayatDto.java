package id.ac.unsil.smartkebun.dto;

import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.RiwayatTindakan;

/** Satu baris riwayat tindakan (UC-12). */
public record RiwayatDto(
        Long id,
        String waktu,
        String bedeng,
        String jenis,
        String prioritas,
        String status,
        String alasan,
        String keterangan) {

    public static RiwayatDto dari(RiwayatTindakan h) {
        Rekomendasi r = h.getRekomendasi();
        return new RiwayatDto(
                h.getId(),
                h.getWaktu().toString(),
                r.getBedeng().getNama(),
                r.getJenisTindakan().name(),
                r.getPrioritas().name(),
                r.getStatus().name(),
                r.getAlasan(),
                h.getKeterangan());
    }
}
