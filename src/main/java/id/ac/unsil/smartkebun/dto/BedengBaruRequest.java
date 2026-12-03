package id.ac.unsil.smartkebun.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BedengBaruRequest(
        @NotBlank(message = "Nama bedeng wajib diisi") String nama,
        @NotNull(message = "Luas wajib diisi")
        @DecimalMin(value = "0.01", message = "Luas harus lebih besar dari 0") Double luasM2) { }