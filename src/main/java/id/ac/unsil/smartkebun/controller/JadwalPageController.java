package id.ac.unsil.smartkebun.controller;

import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.service.AktuatorService;
import id.ac.unsil.smartkebun.service.PenjadwalanService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Halaman Thymeleaf: panel aktuator, manajemen jadwal penyiraman, dan riwayat log. */
@Controller
public class JadwalPageController {
    private static final DateTimeFormatter INPUT_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final AktuatorService aktuatorService;
    private final PenjadwalanService penjadwalanService;
    private final Clock clock;

    public JadwalPageController(AktuatorService aktuatorService, PenjadwalanService penjadwalanService, Clock clock) {
        this.aktuatorService = aktuatorService;
        this.penjadwalanService = penjadwalanService;
        this.clock = clock;
    }

    @GetMapping("/")
    public String beranda() { return "redirect:/jadwal"; }

    @GetMapping("/jadwal")
    public String halaman(Model model) {
        model.addAttribute("panel", aktuatorService.daftarPanel());
        model.addAttribute("jadwalList", penjadwalanService.daftarJadwal());
        model.addAttribute("logList", aktuatorService.logTerbaru(20));
        model.addAttribute("waktuDefault", LocalDateTime.now(clock).plusMinutes(5).withSecond(0).withNano(0).format(INPUT_DATETIME));
        return "jadwal";
    }

    @PostMapping("/jadwal/tambah")
    public String tambah(@RequestParam Long bedengId,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime waktuJadwal,
                         @RequestParam double targetKelembapan, @RequestParam int durasiMaksimalMenit, RedirectAttributes ra) {
        return jalankan(ra, "Jadwal penyiraman ditambahkan.",
                () -> penjadwalanService.tambahJadwal(bedengId, waktuJadwal, targetKelembapan, durasiMaksimalMenit));
    }

    @PostMapping("/jadwal/{id}/batalkan")
    public String batalkan(@PathVariable Long id, RedirectAttributes ra) {
        return jalankan(ra, "Jadwal dibatalkan.", () -> penjadwalanService.batalkan(id));
    }

    @PostMapping("/jadwal/aktuator/{bedengId}/nyalakan")
    public String nyalakan(@PathVariable Long bedengId, @RequestParam int durasiMenit, RedirectAttributes ra) {
        return jalankan(ra, "Aktuator dinyalakan " + durasiMenit + " menit.", () -> aktuatorService.nyalakanManual(bedengId, durasiMenit));
    }

    @PostMapping("/jadwal/aktuator/{bedengId}/matikan")
    public String matikan(@PathVariable Long bedengId, RedirectAttributes ra) {
        return jalankan(ra, "Aktuator dimatikan.", () -> aktuatorService.matikanManual(bedengId));
    }

    /** Menjalankan aksi; galat domain/validasi ditampilkan sebagai pesan, bukan halaman error. */
    private String jalankan(RedirectAttributes ra, String pesanSukses, Runnable aksi) {
        try {
            aksi.run();
            ra.addFlashAttribute("sukses", pesanSukses);
        } catch (SmartFarmException | IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/jadwal";
    }
}
