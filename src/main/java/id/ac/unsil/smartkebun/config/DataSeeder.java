package id.ac.unsil.smartkebun.config;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KebunRumah;
import id.ac.unsil.smartkebun.domain.enums.FaseTumbuh;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.PerangkatIoT;
import id.ac.unsil.smartkebun.domain.perangkat.SensorSuhu;
import id.ac.unsil.smartkebun.domain.perangkat.SensorTanah;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.domain.tanaman.TanamanFactory;
import id.ac.unsil.smartkebun.repository.KebunRumahRepository;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;

/** Milik 120. Data awal demo (Lampiran B): Kebun Pekarangan 60 m2, bedeng A-D. Hanya berjalan bila database kosong. */
@Component
@ConditionalOnProperty(name = "smartkebun.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final double DEBIT_LITER_PER_MENIT = 5.0;

    private final KebunRumahRepository kebunRepository;
    private final PerangkatIoTRepository perangkatRepository;
    private final Clock clock;

    public DataSeeder(KebunRumahRepository kebunRepository,
                      PerangkatIoTRepository perangkatRepository,
                      Clock clock) {
        this.kebunRepository = kebunRepository;
        this.perangkatRepository = perangkatRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (kebunRepository.count() > 0) {
            return;
        }
        KebunRumah kebun = new KebunRumah("Kebun Pekarangan", 60.0);
        List<PerangkatIoT> perangkat = new ArrayList<>();

        //            bedeng  komoditas             luas  mulsa  HST  fase
        tambah(kebun, perangkat, "A", Komoditas.TOMAT,        12.0, true,  50, FaseTumbuh.GENERATIF);
        tambah(kebun, perangkat, "B", Komoditas.CABAI,        10.0, true,  30, FaseTumbuh.VEGETATIF);
        tambah(kebun, perangkat, "C", Komoditas.BAWANG_MERAH,  8.0, false, 40, FaseTumbuh.GENERATIF);
        tambah(kebun, perangkat, "D", Komoditas.BAWANG_DAUN,   6.0, false, 25, FaseTumbuh.VEGETATIF);

        kebunRepository.save(kebun);        // menyimpan bedeng dan tanaman (cascade)
        perangkatRepository.saveAll(perangkat); // perangkat milik bedeng, disimpan terpisah (agregasi)
    }

    private void tambah(KebunRumah kebun, List<PerangkatIoT> perangkat, String kode, Komoditas komoditas,
                        double luasM2, boolean bermulsa, int hst, FaseTumbuh fase) {
        Bedeng bedeng = kebun.tambahBedeng("Bedeng " + kode, luasM2);

        Tanaman tanaman = TanamanFactory.buat(komoditas, LocalDate.now(clock).minusDays(hst), bermulsa);
        tanaman.setFase(fase);
        bedeng.tanam(tanaman);

        PerangkatIoT sensorTanah = new SensorTanah("ST-" + kode);
        PerangkatIoT sensorSuhu = new SensorSuhu("SS-" + kode);
        PerangkatIoT aktuator = new AktuatorPenyiram("AP-" + kode, DEBIT_LITER_PER_MENIT);
        for (PerangkatIoT p : List.of(sensorTanah, sensorSuhu, aktuator)) {
            bedeng.pasangPerangkat(p);
            perangkat.add(p);
        }
    }
}
