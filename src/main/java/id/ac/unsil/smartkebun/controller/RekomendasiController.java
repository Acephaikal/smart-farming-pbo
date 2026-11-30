package id.ac.unsil.smartkebun.controller;

import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.dto.RekomendasiDto;
import id.ac.unsil.smartkebun.dto.RiwayatDto;
import id.ac.unsil.smartkebun.service.RekomendasiService;
import id.ac.unsil.smartkebun.service.RiwayatService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Milik 120. Endpoint JSON rekomendasi dan riwayat. */
@RestController
@RequestMapping("/api/rekomendasi")
public class RekomendasiController {

    private final RekomendasiService rekomendasiService;
    private final RiwayatService riwayatService;

    public RekomendasiController(RekomendasiService rekomendasiService, RiwayatService riwayatService) {
        this.rekomendasiService = rekomendasiService;
        this.riwayatService = riwayatService;
    }

    @GetMapping
    public List<RekomendasiDto> daftarBaru() {
        return rekomendasiService.daftarBaru();
    }

    @GetMapping("/riwayat")
    public List<RiwayatDto> riwayat() {
        return riwayatService.daftar();
    }

    @PostMapping("/{id}/terapkan")
    public Map<String, String> terapkan(@PathVariable Long id) {
        rekomendasiService.terapkan(id);
        return Map.of("status", "DITERAPKAN");
    }

    @PostMapping("/{id}/abaikan")
    public Map<String, String> abaikan(@PathVariable Long id) {
        rekomendasiService.abaikan(id);
        return Map.of("status", "DIABAIKAN");
    }

    /** Evaluasi satu bedeng sekarang (UC-06), mis. setelah kondisi dipaksa saat demo. */
    @PostMapping("/bedeng/{bedengId}/buat")
    public Map<String, Integer> buat(@PathVariable Long bedengId) {
        return Map.of("dibuat", rekomendasiService.buatUntukBedeng(bedengId).size());
    }

    /** Kesalahan aturan bisnis dikembalikan sebagai pesan yang jelas, bukan stack trace. */
    @ExceptionHandler(SmartFarmException.class)
    public ResponseEntity<Map<String, String>> tanganiKesalahan(SmartFarmException e) {
        return ResponseEntity.badRequest().body(Map.of("pesan", e.getMessage()));
    }
}
