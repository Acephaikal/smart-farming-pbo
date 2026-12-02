package id.ac.unsil.smartkebun.dto;

import java.time.LocalDateTime;

public record LogBarisDto(LocalDateTime waktu, String kodeAktuator, String namaBedeng, String aksi, String sumber,
                          int durasiMenit, double volumeLiter, String keterangan) { }
