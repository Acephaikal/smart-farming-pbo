package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogAktuatorRepository extends JpaRepository<LogAktuator, Long> {
    List<LogAktuator> findTop20ByOrderByWaktuEksekusiDesc();
}