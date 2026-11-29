package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import org.springframework.data.jpa.repository.JpaRepository;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import java.time.LocalDateTime;

public interface RekomendasiRepository extends JpaRepository<Rekomendasi, Long> {

    /** Dasar BR-11: cek rekomendasi sejenis dalam 1 jam terakhir. */
    boolean existsByBedengIdAndJenisTindakanAndDibuatPadaAfter(
            Long bedengId, JenisTindakan jenisTindakan, LocalDateTime batas);
}
