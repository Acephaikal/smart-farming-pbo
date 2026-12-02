package id.ac.unsil.smartkebun.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record NyalakanRequest(
        @NotNull(message = "Durasi wajib diisi")
        @Min(value = 1, message = "Durasi minimal 1 menit")
        @Max(value = 60, message = "Durasi maksimal 60 menit") Integer durasiMenit) { }
