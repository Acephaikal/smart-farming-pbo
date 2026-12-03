package id.ac.unsil.smartkebun.controller;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.dto.BedengBaruRequest;
import id.ac.unsil.smartkebun.dto.TanamRequest;
import id.ac.unsil.smartkebun.service.KebunService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Milik 102. UC-01 (tambah bedeng) dan UC-02 (tanam). */
@RestController
@RequestMapping("/api/kebun")
public class KebunApiController {

    private final KebunService kebunService;

    public KebunApiController(KebunService kebunService) {
        this.kebunService = kebunService;
    }

    @PostMapping("/{kebunId}/bedeng")
    public ResponseEntity<Map<String, Object>> tambahBedeng(@PathVariable Long kebunId,
                                                            @Valid @RequestBody BedengBaruRequest req) {
        Bedeng b = kebunService.tambahBedeng(kebunId, req.nama(), req.luasM2());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", b.getId(), "nama", b.getNama(), "luasM2", b.getLuasM2()));
    }

    @PostMapping("/bedeng/{bedengId}/tanam")
    public ResponseEntity<Map<String, String>> tanam(@PathVariable Long bedengId,
                                                     @Valid @RequestBody TanamRequest req) {
        kebunService.tanam(bedengId, req.komoditas(), req.tanggalTanam(), req.bermulsa());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "DITANAM"));
    }

    /** Pelanggaran BR-04/BR-13 dikembalikan sebagai pesan jelas, bukan stack trace. */
    @ExceptionHandler(SmartFarmException.class)
    public ResponseEntity<Map<String, String>> tanganiKesalahan(SmartFarmException e) {
        return ResponseEntity.badRequest().body(Map.of("pesan", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tanganiValidasi(MethodArgumentNotValidException e) {
        String pesan = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage()).findFirst().orElse("Permintaan tidak valid.");
        return ResponseEntity.badRequest().body(Map.of("pesan", pesan));
    }
}