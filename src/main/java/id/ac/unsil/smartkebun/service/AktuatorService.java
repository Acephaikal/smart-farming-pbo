package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.enums.SumberPemicu;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;
import id.ac.unsil.smartkebun.domain.perangkat.PembacaanSensor;
import id.ac.unsil.smartkebun.domain.perangkat.Sensor;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.dto.LogBarisDto;
import id.ac.unsil.smartkebun.dto.PanelBedengDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.LogAktuatorRepository;
import id.ac.unsil.smartkebun.repository.PembacaanSensorRepository;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AktuatorService {
    private final PerangkatIoTRepository perangkatRepository;
    private final BedengRepository bedengRepository;
    private final LogAktuatorRepository logAktuatorRepository;
    private final PembacaanSensorRepository pembacaanRepository;
    private final SimulatorLingkungan simulator;
    private final Clock clock;

    public AktuatorService(PerangkatIoTRepository perangkatRepository, BedengRepository bedengRepository,
    LogAktuatorRepository logAktuatorRepository, PembacaanSensorRepository pembacaanRepository,
    SimulatorLingkungan simulator, Clock clock) {
        this.perangkatRepository = perangkatRepository;
        this.bedengRepository = bedengRepository;
        this.logAktuatorRepository = logAktuatorRepository;
        this.pembacaanRepository = pembacaanRepository;
        this.simulator = simulator;
        this.clock = clock;
    }

    @Transactional
    public LogAktuator nyalakanManual(Long bedengId, int durasiMenit) {
        AktuatorPenyiram aktuator = cariAktuator(bedengId);
        LogAktuator log = aktuator.nyalakan(durasiMenit, SumberPemicu.MANUAL, LocalDateTime.now(clock));
        perangkatRepository.save(aktuator);
        return logAktuatorRepository.save(log);
    }

    @Transactional
    public LogAktuator matikanManual(Long bedengId) {
        AktuatorPenyiram aktuator = cariAktuator(bedengId);
        LogAktuator log = aktuator.matikan(SumberPemicu.MANUAL, LocalDateTime.now(clock));
        perangkatRepository.save(aktuator);
        return logAktuatorRepository.save(log);
    }

    @Transactional
    public LogAktuator matikanOtomatis(AktuatorPenyiram aktuator, LocalDateTime waktu) {
        LogAktuator log = aktuator.matikan(SumberPemicu.OTOMATIS, waktu);
        perangkatRepository.save(aktuator);
        return logAktuatorRepository.save(log);
    }

    @Transactional
    public int matikanYangHabis(LocalDateTime waktu) {
        int jumlah = 0;
        List<AktuatorPenyiram> semuaAktuator = perangkatRepository.findAll().stream()
            .filter(AktuatorPenyiram.class::isInstance)
            .map(AktuatorPenyiram.class::cast)
            .toList();
        for (AktuatorPenyiram a : semuaAktuator) {
            if (a.isDurasiTercapai(waktu)) {
                logAktuatorRepository.save(a.matikan(SumberPemicu.OTOMATIS, waktu));
                perangkatRepository.save(a);
                jumlah++;
            }
        }
        return jumlah;
    }

    @Transactional
    public LogAktuator simpanLog(LogAktuator log) {
        return logAktuatorRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<PanelBedengDto> daftarPanel() {
        LocalDateTime sekarang = LocalDateTime.now(clock);
        List<PanelBedengDto> hasil = new ArrayList<>();
        for (Bedeng b : bedengRepository.findAll()) {
            List<Sensor> sensors = perangkatRepository.findByBedeng(b).stream()
                .filter(Sensor.class::isInstance)
                .map(Sensor.class::cast)                    .toList();
            Optional<Sensor> tanah = cariSensor(sensors, JenisBesaran.KELEMBAPAN_TANAH);
            Optional<Sensor> suhu = cariSensor(sensors, JenisBesaran.SUHU_UDARA);
            Optional<PembacaanSensor> bacaTanah = tanah.flatMap(pembacaanRepository::findFirstBySensorAndAnomaliFalseOrderByWaktuBacaDesc);
            Optional<PembacaanSensor> bacaSuhu = suhu.flatMap(pembacaanRepository::findFirstBySensorAndAnomaliFalseOrderByWaktuBacaDesc);
            Optional<AktuatorPenyiram> a = perangkatRepository.findByBedeng(b).stream()
                .filter(AktuatorPenyiram.class::isInstance)
                .map(AktuatorPenyiram.class::cast)
                .findFirst();

            Integer sisa = null;
            if (a.isPresent() && a.get().isMenyala() && a.get().getWaktuMulaiNyala() != null) {
                long lewat = Duration.between(a.get().getWaktuMulaiNyala(), sekarang).toMinutes();
                sisa = (int) Math.max(0, a.get().getTargetDurasiMenit() - lewat);
            }

            Optional<KondisiLingkungan> kondisi = simulator.kondisiTerakhir(b.getId());
            String statusKondisi = b.getTanamanAktif()
                .flatMap(t -> kondisi.map(k -> t.evaluasiKondisi(k).name()))
                .orElse(StatusKondisi.OPTIMAL.name());

            hasil.add(new PanelBedengDto(b.getId(), b.getNama(), statusKondisi,
                a.isPresent(), a.map(x -> x.getStatus().name()).orElse("-"), a.map(AktuatorPenyiram::isMenyala).orElse(false),
                a.map(AktuatorPenyiram::getDebitLiterPerMenit).orElse(null), sisa,
                bacaTanah.map(PembacaanSensor::getNilai).orElse(null), bacaSuhu.map(PembacaanSensor::getNilai).orElse(null),
                tanah.map(s -> s.getStatus().name()).orElse("-"), suhu.map(s -> s.getStatus().name()).orElse("-"),
                bacaTanah.map(PembacaanSensor::getWaktuBaca).orElse(null)));
        }
        return hasil;
    }

    @Transactional(readOnly = true)
    public List<LogBarisDto> logTerbaru(int batas) {
        List<LogBarisDto> hasil = new ArrayList<>();
        for (LogAktuator l : logAktuatorRepository.findTop20ByOrderByWaktuEksekusiDesc()) {
            if (hasil.size() >= batas) break;
                Bedeng b = l.getAktuator().getBedeng();
                hasil.add(new LogBarisDto(l.getWaktuEksekusi(), l.getAktuator().getKodePerangkat(), b != null ? b.getNama() : "(dilepas)",
                l.getAksi().name(), l.getSumberPemicu().name(), l.getDurasiMenit(), l.getEstimasiVolumeLiter(), l.getKeterangan()));
        }
        return hasil;
    }

    private AktuatorPenyiram cariAktuator(Long bedengId) {
        Bedeng bedeng = bedengRepository.findById(bedengId)
            .orElseThrow(() -> new SmartFarmException("Bedeng dengan ID " + bedengId + " tidak ditemukan."));
        return perangkatRepository.findByBedeng(bedeng).stream()
            .filter(AktuatorPenyiram.class::isInstance)
            .map(AktuatorPenyiram.class::cast)
            .findFirst()
            .orElseThrow(() -> new SmartFarmException("Bedeng '" + bedeng.getNama() + "' belum memiliki aktuator penyiram."));
    }

    private static Optional<Sensor> cariSensor(List<Sensor> sensors, JenisBesaran jenis) {
        return sensors.stream().filter(s -> s.getJenisBesaran() == jenis).findFirst();
    }
}