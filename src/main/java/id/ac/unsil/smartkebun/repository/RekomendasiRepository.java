package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.StatusRekomendasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RekomendasiRepository extends JpaRepository<Rekomendasi, Long> {

    /** Dasar BR-11: cek rekomendasi sejenis dalam 1 jam terakhir. */
    boolean existsByBedengIdAndJenisTindakanAndDibuatPadaAfter(
            Long bedengId, JenisTindakan jenisTindakan, LocalDateTime batas);

    List<Rekomendasi> findByStatusOrderByDibuatPadaDesc(StatusRekomendasi status);
}
