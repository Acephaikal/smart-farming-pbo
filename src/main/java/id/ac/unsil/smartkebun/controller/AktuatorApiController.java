package id.ac.unsil.smartkebun.controller;

import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;
import id.ac.unsil.smartkebun.dto.LogBarisDto;
import id.ac.unsil.smartkebun.dto.NyalakanRequest;
import id.ac.unsil.smartkebun.dto.PanelBedengDto;
import id.ac.unsil.smartkebun.service.AktuatorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** REST API kontrol aktuator. Galat domain dipetakan oleh {@link ApiExceptionHandler}. */
@RestController
@RequestMapping("/api/aktuator")
public class AktuatorApiController {
    private final AktuatorService aktuatorService;

    public AktuatorApiController(AktuatorService aktuatorService) { this.aktuatorService = aktuatorService; }

    @GetMapping
    public List<PanelBedengDto> panel() { return aktuatorService.daftarPanel(); }

    @GetMapping("/log")
    public List<LogBarisDto> log(@RequestParam(defaultValue = "20") int batas) {
        return aktuatorService.logTerbaru(Math.min(Math.max(batas, 1), 20));
    }

    @PostMapping("/{bedengId}/nyalakan")
    public Map<String, Object> nyalakan(@PathVariable Long bedengId, @Valid @RequestBody NyalakanRequest req) {
        return ringkas(aktuatorService.nyalakanManual(bedengId, req.durasiMenit()));
    }

    @PostMapping("/{bedengId}/matikan")
    public Map<String, Object> matikan(@PathVariable Long bedengId) {
        return ringkas(aktuatorService.matikanManual(bedengId));
    }

    private static Map<String, Object> ringkas(LogAktuator l) {
        return Map.of("aksi", l.getAksi().name(), "sumber", l.getSumberPemicu().name(), "durasiMenit", l.getDurasiMenit(),
                "estimasiVolumeLiter", l.getEstimasiVolumeLiter(), "waktu", l.getWaktuEksekusi().toString(), "keterangan", l.getKeterangan());
    }
}
