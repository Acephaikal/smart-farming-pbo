package id.ac.unsil.smartkebun.domain;

import id.ac.unsil.smartkebun.domain.exception.LuasMelebihiKebunException;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Kebun rumah tangga. Komposisi: Bedeng tidak dapat hidup tanpa KebunRumah. */
@Entity
public class KebunRumah {

    /** Toleransi pembulatan double agar penjumlahan yang pas penuh (mis. 36 + 24 = 60) tidak ditolak karena selisih kecil. */
    private static final double TOLERANSI_M2 = 1e-9;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nama;
    private double luasTotalM2;

    @OneToMany(mappedBy = "kebun", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bedeng> daftarBedeng = new ArrayList<>();

    protected KebunRumah() {
    }

    public KebunRumah(String nama, double luasTotalM2) {
        this.nama = nama;
        this.luasTotalM2 = luasTotalM2;
    }

    /** BR-04: ditolak bila luas <= 0 atau melebihi sisa luas kebun (LuasMelebihiKebunException). */
    public Bedeng tambahBedeng(String namaBedeng, double luasM2) {
        if (namaBedeng == null || namaBedeng.isBlank()) {
            throw new SmartFarmException("Nama bedeng wajib diisi.");
        }
        if (Double.isNaN(luasM2) || luasM2 <= 0) {
            throw new SmartFarmException("[BR-04] Luas bedeng harus lebih besar dari 0 m2 (diminta " + luasM2 + ").");
        }
        double sisa = hitungSisaLuas();
        if (luasM2 > sisa + TOLERANSI_M2) {
            throw new LuasMelebihiKebunException(sisa, luasM2);
        }
        Bedeng bedeng = new Bedeng(this, namaBedeng.trim(), luasM2);
        daftarBedeng.add(bedeng);
        return bedeng;
    }

    public double hitungLuasTerpakai() {
        return daftarBedeng.stream().mapToDouble(Bedeng::getLuasM2).sum();
    }

    public double hitungSisaLuas() {
        return Math.max(0, luasTotalM2 - hitungLuasTerpakai());
    }

    public Long getId() { return id; }
    public String getNama() { return nama; }
    public double getLuasTotalM2() { return luasTotalM2; }
    public List<Bedeng> getDaftarBedeng() { return Collections.unmodifiableList(daftarBedeng); }
}