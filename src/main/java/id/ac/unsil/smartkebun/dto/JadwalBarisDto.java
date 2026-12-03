package id.ac.unsil.smartkebun.dto;

import java.time.LocalDateTime;

public record JadwalBarisDto(Long id, String jenis, String namaBedeng, LocalDateTime waktuJadwal, String status,
                             Double targetKelembapan, Integer durasiMaksimalMenit, String catatan) {
    /** Kelas badge Bootstrap berdasarkan status. */
    public String kelasBadge() {
        return switch (status) {
            case "TERJADWAL" -> "text-bg-secondary";
            case "BERJALAN" -> "text-bg-primary";
            case "SELESAI" -> "text-bg-success";
            case "DILEWATI", "TERLEWAT" -> "text-bg-warning";
            default -> "text-bg-danger";            // GAGAL, DIBATALKAN
        };
    }

    public boolean bisaDibatalkan() { return "TERJADWAL".equals(status) || "BERJALAN".equals(status); }
}
