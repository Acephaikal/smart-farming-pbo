package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.rekomendasi.RiwayatTindakan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiwayatTindakanRepository extends JpaRepository<RiwayatTindakan, Long> {

    List<RiwayatTindakan> findAllByOrderByWaktuDesc();
}
