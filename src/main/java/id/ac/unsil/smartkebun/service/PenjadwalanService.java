package id.ac.unsil.smartkebun.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Milik 117. Kedua method TIDAK boleh memblokir thread scheduler. */
@Service
public class PenjadwalanService {

    @Scheduled(fixedRate = 60_000)
    public void periksaJadwal() {
        // TODO(117): cari JadwalPerawatan jatuh tempo, terapkan BR-08/BR-09
    }

    @Scheduled(fixedRate = 60_000)
    public void periksaAktuator() {
        // TODO(117): matikan aktuator bila target tercapai (BR-07)
    }
}
