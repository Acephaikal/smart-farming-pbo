package id.ac.unsil.smartkebun.dto;

import java.time.LocalDateTime;

/** Data satu kartu "Panel Kontrol Aktuator" per bedeng. */
public record PanelBedengDto(Long bedengId, String namaBedeng, String statusKondisi,
                             boolean adaAktuator, String statusAktuator, boolean menyala, Double debitLiterPerMenit, Integer sisaMenit,
                             Double kelembapan, Double suhu, String statusSensorTanah, String statusSensorSuhu, LocalDateTime waktuBaca) { }
