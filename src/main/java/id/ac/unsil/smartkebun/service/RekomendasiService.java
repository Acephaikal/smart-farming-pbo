package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.StatusRekomendasi;
import id.ac.unsil.smartkebun.domain.exception.AktuatorTidakTersediaException;
import id.ac.unsil.smartkebun.domain.exception.RekomendasiTidakDitemukanException;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.RekomendasiEngine;
import id.ac.unsil.smartkebun.dto.RekomendasiDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.RekomendasiRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Milik 120. */
@Service
public class RekomendasiService {

    private final RekomendasiEngine engine;
    private final RekomendasiRepository rekomendasiRepository;
    private final BedengRepository bedengRepository;
    private final RiwayatService riwayatService;
    private final SimulatorLingkungan simulator;
    private final Clock clock;

    public RekomendasiService(RekomendasiEngine engine,
                              RekomendasiRepository rekomendasiRepository,
                              BedengRepository bedengRepository,
                              RiwayatService riwayatService,
                              SimulatorLingkungan simulator,
                              Clock clock) {
        this.engine = engine;
        this.rekomendasiRepository = rekomendasiRepository;
        this.bedengRepository = bedengRepository;
        this.riwayatService = riwayatService;
        this.simulator = simulator;
        this.clock = clock;
    }

    /** UC-06: evaluasi satu bedeng sekarang. Memakai kondisi terakhir bila ada, bila tidak simulator membangkitkannya. */
    @Transactional
    public List<Rekomendasi> buatUntukBedeng(Long bedengId) {
        Bedeng bedeng = bedengRepository.findById(bedengId)
                .orElseThrow(() -> new SmartFarmException("Bedeng dengan id " + bedengId + " tidak ditemukan."));
        KondisiLingkungan kondisi = engine.getKondisiTerakhir(bedengId)
                .orElseGet(() -> simulator.bangkitkan(bedeng, LocalDateTime.now(clock)));
        return engine.evaluasiBedeng(bedeng, kondisi);
    }

    /** Menerapkan rekomendasi. Untuk SIRAM memanggil AktuatorPenyiram.nyalakan(int). */
    @Transactional
    public void terapkan(Long rekomendasiId) {
        Rekomendasi r = cari(rekomendasiId);
        if (r.getStatus() != StatusRekomendasi.BARU) {
            return; // sudah diproses; jangan menyalakan aktuator dua kali
        }
        String keterangan = "Rekomendasi diterapkan pengguna.";
        if (r.getJenisTindakan() == JenisTindakan.SIRAM && r.getVolumeAirLiter() != null) {
            AktuatorPenyiram aktuator = r.getBedeng().getAktuator()
                    .orElseThrow(() -> new AktuatorTidakTersediaException(
                            "belum ada aktuator pada " + r.getBedeng().getNama()));
            int menit = Math.max(1, Math.min(aktuator.hitungDurasiMenit(r.getVolumeAirLiter()), AktuatorPenyiram.MAKS_DURASI_MENIT));
            aktuator.nyalakan(menit);
            keterangan = String.format("Aktuator dinyalakan %d menit untuk %.1f liter.",
                    menit, r.getVolumeAirLiter());
        }
        r.terapkan();
        rekomendasiRepository.save(r);
        riwayatService.catat(r, keterangan);
    }

    @Transactional
    public void abaikan(Long rekomendasiId) {
        Rekomendasi r = cari(rekomendasiId);
        if (r.getStatus() != StatusRekomendasi.BARU) {
            return;
        }
        r.abaikan();
        rekomendasiRepository.save(r);
        riwayatService.catat(r, "Rekomendasi diabaikan pengguna.");
    }

    /** Rekomendasi berstatus BARU, prioritas tertinggi di atas. */
    @Transactional(readOnly = true)
    public List<RekomendasiDto> daftarBaru() {
        return rekomendasiRepository.findByStatusOrderByDibuatPadaDesc(StatusRekomendasi.BARU).stream()
                .sorted(Comparator.comparing(Rekomendasi::getPrioritas).reversed())
                .map(RekomendasiDto::dari)
                .toList();
    }

    private Rekomendasi cari(Long id) {
        return rekomendasiRepository.findById(id).orElseThrow(() -> new RekomendasiTidakDitemukanException(id));
    }
}
