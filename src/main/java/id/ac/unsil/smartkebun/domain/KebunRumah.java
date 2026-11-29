package id.ac.unsil.smartkebun.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Kebun rumah tangga. Komposisi: Bedeng tidak dapat hidup tanpa KebunRumah. */
@Entity
public class KebunRumah {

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

    /** BR-04: lempar LuasMelebihiKebunException bila melebihi sisa luas. */
    public Bedeng tambahBedeng(String namaBedeng, double luasM2) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public double hitungLuasTerpakai() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public double hitungSisaLuas() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public Long getId() { return id; }
    public String getNama() { return nama; }
    public double getLuasTotalM2() { return luasTotalM2; }
    public List<Bedeng> getDaftarBedeng() { return Collections.unmodifiableList(daftarBedeng); }
}
