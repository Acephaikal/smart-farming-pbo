package id.ac.unsil.smartkebun.dto;

import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;

/** Data rekomendasi untuk JSON; dibuat di dalam transaksi agar relasi lazy aman diakses. */
public record RekomendasiDto(
        Long id,
        Long bedengId,
        String bedeng,
        String jenis,
        String prioritas,
        String status,
        String alasan,
        Double volumeLiter,
        String waktu) {

    public static RekomendasiDto dari(Rekomendasi r) {
        return new RekomendasiDto(
                r.getId(),
                r.getBedeng().getId(),
                r.getBedeng().getNama(),
                r.getJenisTindakan().name(),
                r.getPrioritas().name(),
                r.getStatus().name(),
                r.getAlasan(),
                r.getVolumeAirLiter(),
                r.getDibuatPada() == null ? null : r.getDibuatPada().toString());
    }
}
