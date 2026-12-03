package id.ac.unsil.smartkebun.controller;

import id.ac.unsil.smartkebun.domain.exception.AktuatorTidakTersediaException;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.dto.GalatDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Milik 117. Memetakan galat domain pada {@link AktuatorApiController} menjadi respons JSON {@link GalatDto}
 * dengan status HTTP yang tepat, sehingga klien tidak menerima HTTP 500 atau stack trace.
 * Hanya berlaku untuk AktuatorApiController; controller lain (mis. RekomendasiController) punya penanganan sendiri.
 */
@RestControllerAdvice(assignableTypes = AktuatorApiController.class)
public class ApiExceptionHandler {
    private final Clock clock;

    public ApiExceptionHandler(Clock clock) { this.clock = clock; }

    /** Aktuator error/offline/sedang menyala: konflik dengan keadaan perangkat saat ini. */
    @ExceptionHandler(AktuatorTidakTersediaException.class)
    public ResponseEntity<GalatDto> aktuatorTidakTersedia(AktuatorTidakTersediaException e) {
        return galat(HttpStatus.CONFLICT, "AKTUATOR_TIDAK_TERSEDIA", e.getMessage());
    }

    /** Pelanggaran aturan bisnis lain (bedeng tidak ditemukan, belum punya aktuator, dst). */
    @ExceptionHandler(SmartFarmException.class)
    public ResponseEntity<GalatDto> aturanBisnis(SmartFarmException e) {
        return galat(HttpStatus.BAD_REQUEST, "ATURAN_BISNIS", e.getMessage());
    }

    /** Validasi @Valid pada NyalakanRequest (durasi kosong, di bawah 1 atau di atas 60). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GalatDto> validasi(MethodArgumentNotValidException e) {
        String pesan = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return galat(HttpStatus.BAD_REQUEST, "VALIDASI", pesan.isBlank() ? "Data permintaan tidak valid." : pesan);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<GalatDto> badan(HttpMessageNotReadableException e) {
        return galat(HttpStatus.BAD_REQUEST, "BADAN_TIDAK_VALID", "Isi permintaan bukan JSON yang valid.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<GalatDto> argumenTidakValid(IllegalArgumentException e) {
        return galat(HttpStatus.BAD_REQUEST, "PARAMETER_TIDAK_VALID", e.getMessage());
    }

    /** Mis. mematikan aktuator yang sedang tidak menyala. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<GalatDto> statusTidakValid(IllegalStateException e) {
        return galat(HttpStatus.CONFLICT, "STATUS_TIDAK_VALID", e.getMessage());
    }

    private ResponseEntity<GalatDto> galat(HttpStatus status, String kode, String pesan) {
        return ResponseEntity.status(status).body(new GalatDto(kode, pesan, LocalDateTime.now(clock)));
    }
}
