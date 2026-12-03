package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TanamanRepository extends JpaRepository<Tanaman, Long> {
}
