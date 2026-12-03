package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusJadwal;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.domain.jadwal.JadwalPenyiraman;
import id.ac.unsil.smartkebun.domain.jadwal.JadwalPerawatan;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.dto.JadwalBarisDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.JadwalPerawatanRepository;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PenjadwalanService {
    private static final Logger log = LoggerFactory.getLogger(PenjadwalanService.class);
    static final LocalTime MULAI_JAM_TERLARANG = LocalTime.of(11, 0);
    static final LocalTime AKHIR_JAM_TERLARANG = LocalTime.of(14, 0);
    static final LocalTime JAM_PENYIRAMAN_SORE = LocalTime.of(16, 30);

    private final JadwalPerawatanRepository jadwalRepository;
    private final BedengRepository bedengRepository;
    private final PerangkatIoTRepository perangkatRepository;
    private final AktuatorService aktuatorService;
    private final SimulatorLingkungan simulator;
    private final TransactionOperations transaksi;
    private final Clock clock;

    public PenjadwalanService(JadwalPerawatanRepository jadwalRepository, BedengRepository bedengRepository, PerangkatIoTRepository perangkatRepository, AktuatorService aktuatorService, SimulatorLingkungan simulator, TransactionOperations transaksi, Clock clock) {
        this.jadwalRepository = jadwalRepository;
        this.bedengRepository = bedengRepository;
        this.perangkatRepository = perangkatRepository;
        this.aktuatorService = aktuatorService;
        this.simulator = simulator;
        this.transaksi = transaksi;
        this.clock = clock;
    }

    @Scheduled(fixedRate = 60000)
    public void periksaJadwal() { periksaJadwal(LocalDateTime.now(clock)); }

    public void periksaJadwal(LocalDateTime sekarang) {
        try {
            transaksi.executeWithoutResult(status -> {
                List<JadwalPenyiraman> jatuhTempo = jadwalRepository.findAll().stream()
                    .filter(JadwalPenyiraman.class::isInstance)
                    .map(JadwalPenyiraman.class::cast)
                    .filter(j -> j.getStatus() == StatusJadwal.TERJADWAL && !sekarang.isBefore(j.getWaktuRencana()))
                    .toList();
                for (JadwalPenyiraman jadwal : jatuhTempo) {
                    try {
                        prosesJadwalJatuhTempo(jadwal, sekarang);
                    } catch (RuntimeException e) {
                        log.error("Jadwal {} gagal diproses: {}", jadwal.getId(), e.getMessage(), e);
                    }
                }
            });
        } catch (RuntimeException e) {
            log.error("periksaJadwal gagal: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRate = 60000)
    public void periksaAktuator() { periksaAktuator(LocalDateTime.now(clock)); }

    public void periksaAktuator(LocalDateTime sekarang) {
        try {
            transaksi.executeWithoutResult(status -> {
                List<JadwalPenyiraman> berjalan = jadwalRepository.findAll().stream()
                    .filter(JadwalPenyiraman.class::isInstance)
                    .map(JadwalPenyiraman.class::cast)
                    .filter(j -> j.getStatus() == StatusJadwal.BERJALAN)
                    .toList();
                for (JadwalPenyiraman jadwal : berjalan) {
                    try {
                        prosesJadwalBerjalan(jadwal, sekarang);
                    } catch (RuntimeException e) {
                        log.error("Jadwal berjalan {} gagal diperiksa: {}", jadwal.getId(), e.getMessage(), e);
                    }
                }
                aktuatorService.matikanYangHabis(sekarang);
            });
        } catch (RuntimeException e) {
            log.error("periksaAktuator gagal: {}", e.getMessage(), e);
        }
    }

    void prosesJadwalJatuhTempo(JadwalPenyiraman jadwal, LocalDateTime sekarang) {
        Bedeng bedeng = jadwal.getBedeng();
        Optional<KondisiLingkungan> kondisiOpt = simulator.kondisiTerakhir(bedeng.getId());
        if (kondisiOpt.isEmpty()) return;

        KondisiLingkungan kondisi = kondisiOpt.get();
        jadwal.eksekusi(kondisi, sekarang);
        jadwal.ambilLogPenyalaan().ifPresent(aktuatorService::simpanLog); // BR-07: setiap siklus siram otomatis tercatat
        jadwalRepository.save(jadwal);
    }

    void prosesJadwalBerjalan(JadwalPenyiraman jadwal, LocalDateTime sekarang) {
        AktuatorPenyiram aktuator = cariAktuatorBedeng(jadwal.getBedeng()).orElse(null);
        if (aktuator == null || !aktuator.isMenyala()) {
            jadwal.tandaiSelesai();
            jadwal.setCatatan("Selesai: aktuator sudah mati sebelum diperiksa");
            jadwalRepository.save(jadwal);
            return;
        }
        Optional<KondisiLingkungan> kondisi = simulator.kondisiTerakhir(jadwal.getBedeng().getId());
        boolean targetTercapai = kondisi.map(k -> k.getKelembapanTanah() >= jadwal.getTargetKelembapan()).orElse(false);
        boolean durasiHabis = aktuator.isDurasiTercapai(sekarang);
        if (!targetTercapai && !durasiHabis) return;

        aktuatorService.matikanOtomatis(aktuator, sekarang);
        jadwal.tandaiSelesai();
        jadwal.setCatatan(targetTercapai
            ? String.format("Selesai: kelembapan mencapai target %.0f%%", jadwal.getTargetKelembapan())
            : "Selesai: durasi maksimal " + jadwal.getDurasiMaksimalMenit() + " menit tercapai");
        jadwalRepository.save(jadwal);
    }

    static boolean isJamTerlarang(LocalTime jam) {
        return !jam.isBefore(MULAI_JAM_TERLARANG) && jam.isBefore(AKHIR_JAM_TERLARANG);
    }

    @Transactional
    public JadwalPenyiraman tambahJadwal(Long bedengId, LocalDateTime waktu, double targetKelembapan, int durasiMaksimalMenit) {
        if (waktu == null) {
            throw new SmartFarmException("Waktu jadwal wajib diisi.");
        }
        if (Double.isNaN(targetKelembapan) || targetKelembapan <= 0 || targetKelembapan > 100) {
            throw new SmartFarmException("Target kelembapan harus di antara 1 dan 100 persen.");
        }
        if (durasiMaksimalMenit < 1 || durasiMaksimalMenit > AktuatorPenyiram.MAKS_DURASI_MENIT) {
            throw new SmartFarmException("Durasi maksimal harus 1–" + AktuatorPenyiram.MAKS_DURASI_MENIT + " menit.");
        }
        Bedeng bedeng = bedengRepository.findById(bedengId)
            .orElseThrow(() -> new SmartFarmException("Bedeng dengan ID " + bedengId + " tidak ditemukan."));
        cariAktuatorBedeng(bedeng)
            .orElseThrow(() -> new SmartFarmException("Bedeng '" + bedeng.getNama() + "' belum memiliki aktuator penyiram."));
        return jadwalRepository.save(new JadwalPenyiraman(bedeng, waktu, targetKelembapan, durasiMaksimalMenit));
    }

    @Transactional
    public void batalkan(Long jadwalId) {
        JadwalPerawatan jadwal = jadwalRepository.findById(jadwalId)
            .orElseThrow(() -> new SmartFarmException("Jadwal dengan ID " + jadwalId + " tidak ditemukan."));
        boolean berjalan = jadwal.getStatus() == StatusJadwal.BERJALAN;
        jadwal.setStatus(StatusJadwal.DIBATALKAN);
        jadwal.setCatatan("Dibatalkan pengguna");
        if (berjalan) {
            cariAktuatorBedeng(jadwal.getBedeng())
                .filter(AktuatorPenyiram::isMenyala)
                .ifPresent(a -> aktuatorService.matikanOtomatis(a, LocalDateTime.now(clock)));
        }
        jadwalRepository.save(jadwal);
    }

    @Transactional(readOnly = true)
    public List<JadwalBarisDto> daftarJadwal() {
        List<JadwalBarisDto> hasil = new ArrayList<>();
        for (JadwalPerawatan j : jadwalRepository.findAll()) {
            String jenis = (j instanceof JadwalPenyiraman) ? "Penyiraman" : "Pemupukan";
            Double target = null;
            Integer durasi = null;
            if (j instanceof JadwalPenyiraman jp) {
                target = jp.getTargetKelembapan();
                durasi = jp.getDurasiMaksimalMenit();
            }
            hasil.add(new JadwalBarisDto(j.getId(), jenis, j.getBedeng().getNama(), j.getWaktuRencana(),
                j.getStatus().name(), target, durasi, j.getCatatan()));
        }
        return hasil;
    }

    private Optional<AktuatorPenyiram> cariAktuatorBedeng(Bedeng bedeng) {
        return perangkatRepository.findByBedeng(bedeng).stream()
            .filter(AktuatorPenyiram.class::isInstance)
            .map(AktuatorPenyiram.class::cast)
            .findFirst();
    }
}