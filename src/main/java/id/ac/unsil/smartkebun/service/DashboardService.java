package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.rekomendasi.RekomendasiEngine;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.dto.StatusBedengDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Milik 120. Menyusun kartu status bedeng untuk dashboard (UC-05). */
@Service
public class DashboardService {

    private final BedengRepository bedengRepository;
    private final RekomendasiEngine engine;

    public DashboardService(BedengRepository bedengRepository, RekomendasiEngine engine) {
        this.bedengRepository = bedengRepository;
        this.engine = engine;
    }

    @Transactional(readOnly = true)
    public List<StatusBedengDto> statusSemuaBedeng() {
        List<StatusBedengDto> hasil = new ArrayList<>();
        for (Bedeng bedeng : bedengRepository.findAll()) {
            Optional<Tanaman> aktif = bedeng.getTanamanAktif();
            if (aktif.isEmpty()) {
                continue; // bedeng kosong tidak punya kondisi untuk ditampilkan
            }
            Tanaman t = aktif.get();
            Optional<KondisiLingkungan> kondisi = engine.getKondisiTerakhir(bedeng.getId());
            if (kondisi.isEmpty()) {
                hasil.add(new StatusBedengDto(bedeng.getId(), bedeng.getNama(), t.getKomoditas().name(),
                        null, null, false, "BELUM_ADA_DATA", null,
                        t.getAmbangKelembapanMin(), t.getAmbangKelembapanMaks(), null));
                continue;
            }
            KondisiLingkungan k = kondisi.get();
            hasil.add(new StatusBedengDto(bedeng.getId(), bedeng.getNama(), t.getKomoditas().name(),
                    k.getKelembapanTanah(), k.getSuhuUdara(), k.isHujan(),
                    t.evaluasiKondisi(k).name(),
                    t.hitungKebutuhanAir(k, bedeng.getLuasM2()),
                    t.getAmbangKelembapanMin(), t.getAmbangKelembapanMaks(),
                    k.getWaktu().toString()));
        }
        return hasil;
    }
}
