package id.ac.unsil.smartkebun.dto;

/** Ringkasan kondisi satu bedeng untuk kartu dashboard. status: OPTIMAL, WASPADA, KRITIS, atau BELUM_ADA_DATA. */
public record StatusBedengDto(
        Long id,
        String nama,
        String tanaman,
        Double kelembapan,
        Double suhu,
        boolean hujan,
        String status,
        Double kebutuhanAirLiter,
        Double kelembapanMin,
        Double kelembapanMaks,
        String waktu) {
}
