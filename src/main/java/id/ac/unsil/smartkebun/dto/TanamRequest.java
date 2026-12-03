package id.ac.unsil.smartkebun.dto;

import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record TanamRequest(
        @NotNull(message = "Komoditas wajib diisi") Komoditas komoditas,
        @NotNull(message = "Tanggal tanam wajib diisi") LocalDate tanggalTanam,
        boolean bermulsa) { }