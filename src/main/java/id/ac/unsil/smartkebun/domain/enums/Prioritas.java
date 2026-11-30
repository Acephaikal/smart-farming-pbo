package id.ac.unsil.smartkebun.domain.enums;

/** Tingkat prioritas; urutan deklarasi = urutan tingkat (RENDAH terendah, KRITIS tertinggi). */
public enum Prioritas {
    RENDAH, SEDANG, TINGGI, KRITIS;

    public boolean lebihTinggiDari(Prioritas lain) {
        return this.compareTo(lain) > 0;
    }
}
