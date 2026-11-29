package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.RekomendasiEngine;
import id.ac.unsil.smartkebun.repository.RekomendasiRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Milik 120. */
@Service
public class RekomendasiService {

    private final RekomendasiEngine engine;
    private final RekomendasiRepository rekomendasiRepository;

    public RekomendasiService(RekomendasiEngine engine, RekomendasiRepository rekomendasiRepository) {
        this.engine = engine;
        this.rekomendasiRepository = rekomendasiRepository;
    }

    /** UC-06. */
    public List<Rekomendasi> buatUntukBedeng(Long bedengId) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    /** Menerapkan rekomendasi SIRAM memanggil AktuatorPenyiram.nyalakan(int). */
    public void terapkan(Long rekomendasiId) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}
