package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.perangkat.PerangkatIoT;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerangkatIoTRepository extends JpaRepository<PerangkatIoT, Long> {
}
