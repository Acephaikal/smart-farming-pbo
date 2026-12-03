package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.RiwayatTindakan;
import id.ac.unsil.smartkebun.dto.RiwayatDto;
import id.ac.unsil.smartkebun.repository.RiwayatTindakanRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Milik 120. Mencatat dan menampilkan riwayat tindakan yang diterapkan atau diabaikan (UC-12, FR-11). */
@Service
public class RiwayatService {

    private final RiwayatTindakanRepository repository;
    private final Clock clock;

    public RiwayatService(RiwayatTindakanRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public RiwayatTindakan catat(Rekomendasi rekomendasi, String keterangan) {
        return repository.save(new RiwayatTindakan(rekomendasi, LocalDateTime.now(clock), keterangan));
    }

    @Transactional(readOnly = true)
    public List<RiwayatDto> daftar() {
        return repository.findAllByOrderByWaktuDesc().stream().map(RiwayatDto::dari).toList();
    }
}
