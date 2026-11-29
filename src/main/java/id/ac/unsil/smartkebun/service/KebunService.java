package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/** Milik 102. */
@Service
public class KebunService {

    /** UC-01, BR-04. */
    public Bedeng tambahBedeng(Long kebunId, String nama, double luasM2) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    /** UC-02, BR-13. */
    public void tanam(Long bedengId, Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}
