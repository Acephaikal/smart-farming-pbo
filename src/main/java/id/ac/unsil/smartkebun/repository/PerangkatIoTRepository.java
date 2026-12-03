package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.perangkat.PerangkatIoT;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PerangkatIoTRepository extends JpaRepository<PerangkatIoT, Long> {
    List<PerangkatIoT> findByBedeng(Bedeng bedeng);
    Optional<PerangkatIoT> findByKodePerangkat(String kodePerangkat);
}