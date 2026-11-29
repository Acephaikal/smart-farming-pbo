package id.ac.unsil.smartkebun.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Milik 117. Setiap siklus: bangkitkan kondisi -> baca sensor -> simpan PembacaanSensor -> panggil RekomendasiEngine. */
@Service
public class SimulasiSensorService {

    /** Kegagalan satu sensor tidak boleh menghentikan sensor lain (NFR-03). */
    @Scheduled(fixedRate = 10_000)
    public void simulasi() {
        // TODO(117): implementasi siklus simulasi
    }
}
