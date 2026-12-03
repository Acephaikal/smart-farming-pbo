package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KebunRumah;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.domain.tanaman.TanamanFactory;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.KebunRumahRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Milik 102. */
@Service
public class KebunService {

    private final KebunRumahRepository kebunRepository;
    private final BedengRepository bedengRepository;

    public KebunService(KebunRumahRepository kebunRepository, BedengRepository bedengRepository) {
        this.kebunRepository = kebunRepository;
        this.bedengRepository = bedengRepository;
    }

    /** UC-01, BR-04. */
    @Transactional
    public Bedeng tambahBedeng(Long kebunId, String nama, double luasM2) {
        KebunRumah kebun = kebunRepository.findById(kebunId)
                .orElseThrow(() -> new SmartFarmException("Kebun dengan ID " + kebunId + " tidak ditemukan."));
        Bedeng bedeng = kebun.tambahBedeng(nama, luasM2);
        return bedengRepository.save(bedeng); // IDENTITY: id langsung terisi
    }

    /** UC-02, BR-13. */
    @Transactional
    public void tanam(Long bedengId, Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        if (komoditas == null) {
            throw new SmartFarmException("Komoditas wajib diisi.");
        }
        if (tanggalTanam == null) {
            throw new SmartFarmException("Tanggal tanam wajib diisi.");
        }
        Bedeng bedeng = bedengRepository.findById(bedengId)
                .orElseThrow(() -> new SmartFarmException("Bedeng dengan ID " + bedengId + " tidak ditemukan."));
        Tanaman tanaman = TanamanFactory.buat(komoditas, tanggalTanam, bermulsa);
        bedeng.tanam(tanaman);
        bedengRepository.save(bedeng); // cascade ALL ke riwayatTanaman
    }
}