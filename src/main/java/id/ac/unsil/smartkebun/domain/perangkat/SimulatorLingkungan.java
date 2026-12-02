package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Pengganti perangkat keras: membangkitkan kondisi lingkungan per bedeng.
 */
@Component
public class SimulatorLingkungan {
    public static final double PERSEN_PER_MM = 2.5;
    private static final double KELEMBAPAN_AWAL = 62.0;
    private static final double ET_MM_PER_HARI_PER_DERAJAT = 0.15;
    private static final long DURASI_HUJAN_MENIT = 10;
    private static final double MAKS_DT_MENIT = 60.0;

    private static final class Keadaan {
        double kelembapan;
        LocalDateTime waktu;
        LocalDateTime hujanSampai;
        KondisiLingkungan kondisi;
    }

    private final PerangkatIoTRepository perangkatRepository;
    private final double percepatanEvapotranspirasi;
    private final double peluangHujan;
    private final Random random;
    private final Map<Long, Keadaan> keadaan = new HashMap<>();

    @Autowired
    public SimulatorLingkungan(PerangkatIoTRepository perangkatRepository,
                               @Value("${smartkebun.simulasi.percepatan-evapotranspirasi:60}") double percepatanEvapotranspirasi,
                               @Value("${smartkebun.simulasi.peluang-hujan:0.01}") double peluangHujan) {
        this(perangkatRepository, percepatanEvapotranspirasi, peluangHujan, new Random());
    }

    public SimulatorLingkungan(PerangkatIoTRepository perangkatRepository, double percepatanEvapotranspirasi,
                               double peluangHujan, Random random) {
        this.perangkatRepository = perangkatRepository;
        this.percepatanEvapotranspirasi = percepatanEvapotranspirasi;
        this.peluangHujan = peluangHujan;
        this.random = random;
    }

    public synchronized KondisiLingkungan bangkitkan(Bedeng bedeng, LocalDateTime waktu) {
        Long id = Objects.requireNonNull(bedeng.getId(), "Bedeng harus sudah tersimpan (id tidak boleh null).");
        Keadaan k = keadaan.computeIfAbsent(id, x -> awal(KELEMBAPAN_AWAL, waktu));
        double dtMenit = Math.max(0, Math.min(MAKS_DT_MENIT, Duration.between(k.waktu, waktu).toMillis() / 60000.0));

        double suhu = bulat(hitungSuhuHarian(waktu) + random.nextGaussian() * 0.3);
        double m = k.kelembapan;

        // 1) evapotranspirasi sebanding suhu
        double etMm = ET_MM_PER_HARI_PER_DERAJAT * Math.max(suhu, 0) / 1440.0 * dtMenit * percepatanEvapotranspirasi;
        m -= etMm * PERSEN_PER_MM;

        // 2) penyiraman bertahap bila aktuator menyala
        Optional<AktuatorPenyiram> aktuator = perangkatRepository.findByBedeng(bedeng).stream()
                .filter(AktuatorPenyiram.class::isInstance)
                .map(AktuatorPenyiram.class::cast)
                .findFirst();
        if (aktuator.isPresent() && aktuator.get().isMenyala()) {
            m += kenaikanDariPenyiraman(aktuator.get(), bedeng, k.waktu, waktu);
        }

        // 3) hujan acak
        boolean hujan = k.hujanSampai != null && waktu.isBefore(k.hujanSampai);
        if (!hujan && peluangHujan > 0 && random.nextDouble() < peluangHujan) {
            k.hujanSampai = waktu.plusMinutes(DURASI_HUJAN_MENIT);
            m += 10 + random.nextDouble() * 10;
            hujan = true;
        }

        k.kelembapan = Math.max(0, Math.min(100, m));
        k.waktu = waktu;
        k.kondisi = new KondisiLingkungan(bulat(k.kelembapan), suhu, hujan, waktu);
        return k.kondisi;
    }

    public synchronized Optional<KondisiLingkungan> kondisiTerakhir(Long bedengId) {
        Keadaan k = keadaan.get(bedengId);
        return k == null ? Optional.empty() : Optional.ofNullable(k.kondisi);
    }

    public synchronized void setKelembapanAwal(Long bedengId, double kelembapan, LocalDateTime waktu) {
        Keadaan k = awal(kelembapan, waktu);
        k.kondisi = new KondisiLingkungan(bulat(kelembapan), bulat(hitungSuhuHarian(waktu)), false, waktu);
        keadaan.put(bedengId, k);
    }

    public double hitungSuhuHarian(LocalDateTime waktu) {
        double jam = waktu.getHour() + waktu.getMinute() / 60.0 + waktu.getSecond() / 3600.0;
        return 28.0 + 5.5 * Math.sin(2 * Math.PI * (jam - 8.0) / 24.0);
    }

    private double kenaikanDariPenyiraman(AktuatorPenyiram a, Bedeng bedeng, LocalDateTime dari, LocalDateTime sampai) {
        LocalDateTime mulai = a.getWaktuMulaiNyala();
        if (mulai == null) return 0;
        LocalDateTime awal = mulai.isAfter(dari) ? mulai : dari;
        LocalDateTime batas = mulai.plusMinutes(a.getTargetDurasiMenit());
        LocalDateTime akhir = sampai.isBefore(batas) ? sampai : batas;
        double menit = Math.max(0, Duration.between(awal, akhir).toMillis() / 60000.0);
        double liter = a.getDebitLiterPerMenit() * menit;
        return liter / bedeng.getLuasM2() * PERSEN_PER_MM;
    }

    private static Keadaan awal(double kelembapan, LocalDateTime waktu) {
        Keadaan k = new Keadaan();
        k.kelembapan = kelembapan;
        k.waktu = waktu;
        return k;
    }

    private static double bulat(double v) { return Math.round(v * 10) / 10.0; }
}