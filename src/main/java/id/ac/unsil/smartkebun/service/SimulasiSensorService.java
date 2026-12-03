package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.exception.NilaiSensorTidakValidException;
import id.ac.unsil.smartkebun.domain.perangkat.PerangkatIoT;
import id.ac.unsil.smartkebun.domain.perangkat.Sensor;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.domain.rekomendasi.RekomendasiEngine;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.PembacaanSensorRepository;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Service
public class SimulasiSensorService {
    private static final Logger log = LoggerFactory.getLogger(SimulasiSensorService.class);

    private final SimulatorLingkungan simulator;
    private final BedengRepository bedengRepository;
    private final PerangkatIoTRepository perangkatRepository;
    private final PembacaanSensorRepository pembacaanRepository;
    private final RekomendasiEngine rekomendasiEngine;
    private final TransactionOperations transaksi;
    private final Clock clock;

    public SimulasiSensorService(SimulatorLingkungan simulator, BedengRepository bedengRepository,
    PerangkatIoTRepository perangkatRepository, PembacaanSensorRepository pembacaanRepository,
    RekomendasiEngine rekomendasiEngine, TransactionOperations transaksi, Clock clock) {
        this.simulator = simulator;
        this.bedengRepository = bedengRepository;
        this.perangkatRepository = perangkatRepository;
        this.pembacaanRepository = pembacaanRepository;
        this.rekomendasiEngine = rekomendasiEngine;
        this.transaksi = transaksi;
        this.clock = clock;
    }

    @Scheduled(fixedRate = 10000)
    public void jalankanSiklus() { jalankanSiklus(LocalDateTime.now(clock)); }

    /**
     * Satu siklus untuk semua bedeng. Daftar bedeng dimuat DI DALAM transaksi agar relasi lazy
     * (tanaman, perangkat) tetap dapat diakses oleh evaluasi rekomendasi. Kegagalan satu bedeng
     * ditangkap sendiri sehingga bedeng lain tetap diproses (NFR-03).
     */
    public void jalankanSiklus(LocalDateTime waktu) {
        try {
            transaksi.executeWithoutResult(status -> {
                for (Bedeng bedeng : bedengRepository.findAll()) {
                    try {
                        prosesBedeng(bedeng, waktu);
                    } catch (RuntimeException e) {
                        log.error("Bedeng '{}' gagal diproses: {}", bedeng.getNama(), e.getMessage(), e);
                    }
                }
            });
        } catch (RuntimeException e) {
            log.error("Siklus simulasi gagal: {}", e.getMessage(), e);
        }
    }

    public boolean prosesBedeng(Bedeng bedeng, LocalDateTime waktu) {
        KondisiLingkungan kondisi = simulator.bangkitkan(bedeng, waktu);
        List<Sensor> sensors = perangkatRepository.findByBedeng(bedeng).stream()
                .filter(Sensor.class::isInstance)
                .map(Sensor.class::cast)
                .toList();

        boolean semuaValid = true;
        for (Sensor sensor : sensors) {
            try {
                pembacaanRepository.save(sensor.buatPembacaan(kondisi));
            } catch (NilaiSensorTidakValidException e) {
                semuaValid = false;
                log.warn("{}", e.getMessage());
                if (e.getPembacaanAnomali() != null) pembacaanRepository.save(e.getPembacaanAnomali());
            } catch (RuntimeException e) {
                semuaValid = false;
                log.error("Sensor {} gagal dibaca: {}", sensor.getKodePerangkat(), e.getMessage());
            }
        }

        tandaiSensorOffline(sensors, waktu);

        if (semuaValid) {
            try {
                rekomendasiEngine.evaluasiBedeng(bedeng, kondisi);
            } catch (RuntimeException e) {
                log.error("Evaluasi bedeng '{}' gagal: {}", bedeng.getNama(), e.getMessage());
            }
        }
        return semuaValid;
    }

    public int tandaiSensorOffline(Collection<? extends PerangkatIoT> perangkat, LocalDateTime waktu) {
        int jumlah = 0;
        for (PerangkatIoT p : perangkat) {
            boolean sebelumnyaAktif = p.isTersedia();
            p.periksaKonektivitas(waktu);
            if (sebelumnyaAktif && !p.isTersedia()) jumlah++;
        }
        return jumlah;
    }

    @Scheduled(cron = "0 5 * * * *")
    @Transactional
    public void bersihkanPembacaanLama() {
        pembacaanRepository.deleteByWaktuBacaBefore(LocalDateTime.now(clock).minusHours(24));
    }
}