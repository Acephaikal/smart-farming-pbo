package id.ac.unsil.smartkebun.repository;

import id.ac.unsil.smartkebun.domain.perangkat.PembacaanSensor;
import id.ac.unsil.smartkebun.domain.perangkat.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PembacaanSensorRepository extends JpaRepository<PembacaanSensor, Long> {
    void deleteByWaktuBacaBefore(LocalDateTime batas);
    Optional<PembacaanSensor> findFirstBySensorAndAnomaliFalseOrderByWaktuBacaDesc(Sensor sensor);
}