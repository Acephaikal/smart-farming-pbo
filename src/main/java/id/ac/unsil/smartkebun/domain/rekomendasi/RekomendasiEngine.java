package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.repository.RekomendasiRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Context pada Strategy pattern. Spring menyuntikkan semua bean AturanRekomendasi.
 * Hasil semua aturan digabung menjadi satu rekomendasi per jenis tindakan (prioritas tertinggi
 * menang; saat sama, aturan khusus kelompok tanaman menang), duplikat 1 jam dibuang (BR-11),
 * lalu disimpan. Bila sensor bermasalah hanya CEK_PERANGKAT yang dihasilkan (BR-14).
 */
@Component
public class RekomendasiEngine {

    private static final Logger log = LoggerFactory.getLogger(RekomendasiEngine.class);
    private static final Duration JENDELA_DUPLIKAT = Duration.ofHours(1); // BR-11

    private final List<AturanRekomendasi> daftarAturan;
    private final RekomendasiRepository repository;
    private final Map<Long, KondisiLingkungan> kondisiTerakhir = new ConcurrentHashMap<>();

    public RekomendasiEngine(List<AturanRekomendasi> daftarAturan, RekomendasiRepository repository) {
        this.daftarAturan = List.copyOf(daftarAturan);
        this.repository = repository;
    }

    /** Kontrak 120 -> 117. Mengembalikan rekomendasi baru yang sudah tersimpan. */
    @Transactional(noRollbackFor = RuntimeException.class)
    public List<Rekomendasi> evaluasiBedeng(Bedeng bedeng, KondisiLingkungan kondisi) {
        kondisiTerakhir.put(bedeng.getId(), kondisi);

        Optional<Tanaman> aktif = bedeng.getTanamanAktif();
        if (aktif.isEmpty()) {
            return List.of();
        }

        List<Rekomendasi> semua = new ArrayList<>();
        for (AturanRekomendasi aturan : daftarAturan) {
            try {
                semua.addAll(aturan.evaluasi(bedeng, kondisi));
            } catch (RuntimeException e) { // satu aturan gagal tidak menghentikan aturan lain
                log.warn("Aturan {} gagal untuk {}: {}", aturan.kode(), bedeng.getNama(), e.getMessage());
            }
        }
        try { // polimorfisme: aturan khusus kelompok tanaman, ditambahkan terakhir
            semua.addAll(aktif.get().rekomendasiTindakan(kondisi, bedeng));
        } catch (RuntimeException e) {
            log.warn("Aturan tanaman gagal untuk {}: {}", bedeng.getNama(), e.getMessage());
        }

        Map<JenisTindakan, Rekomendasi> terbaik = gabungkan(semua);
        if (terbaik.containsKey(JenisTindakan.CEK_PERANGKAT)) { // BR-14
            terbaik.keySet().retainAll(EnumSet.of(JenisTindakan.CEK_PERANGKAT));
        }

        LocalDateTime batas = kondisi.getWaktu().minus(JENDELA_DUPLIKAT);
        List<Rekomendasi> baru = new ArrayList<>();
        for (Rekomendasi r : terbaik.values()) {
            boolean duplikat = repository.existsByBedengIdAndJenisTindakanAndDibuatPadaAfter(
                    bedeng.getId(), r.getJenisTindakan(), batas);
            if (!duplikat) { // BR-11
                baru.add(r);
            }
        }
        if (baru.isEmpty()) {
            return List.of();
        }
        baru.sort(Comparator.comparing(Rekomendasi::getPrioritas).reversed());
        return repository.saveAll(baru);
    }

    /** Kondisi terakhir yang dievaluasi untuk sebuah bedeng (dipakai dashboard). */
    public Optional<KondisiLingkungan> getKondisiTerakhir(Long bedengId) {
        return Optional.ofNullable(kondisiTerakhir.get(bedengId));
    }

    public List<AturanRekomendasi> getDaftarAturan() {
        return daftarAturan;
    }

    private Map<JenisTindakan, Rekomendasi> gabungkan(List<Rekomendasi> semua) {
        Map<JenisTindakan, Rekomendasi> terbaik = new EnumMap<>(JenisTindakan.class);
        for (Rekomendasi r : semua) {
            Rekomendasi sebelumnya = terbaik.get(r.getJenisTindakan());
            if (sebelumnya == null || !sebelumnya.getPrioritas().lebihTinggiDari(r.getPrioritas())) {
                terbaik.put(r.getJenisTindakan(), r); // sama tinggi: yang datang belakangan menang
            }
        }
        return terbaik;
    }
}
