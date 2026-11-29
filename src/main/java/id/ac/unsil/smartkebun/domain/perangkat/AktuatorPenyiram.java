package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.kontrak.DapatDikendalikan;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AKTUATOR_PENYIRAM")
public class AktuatorPenyiram extends PerangkatIoT implements DapatDikendalikan {

    private Double debitLiterPerMenit;
    private Boolean menyala = Boolean.FALSE;

    protected AktuatorPenyiram() {
    }

    public AktuatorPenyiram(String kode, double debitLiterPerMenit) {
        super(kode);
        this.debitLiterPerMenit = debitLiterPerMenit;
    }

    @Override
    public String getTipe() {
        return "AKTUATOR_PENYIRAM";
    }

    /** Durasi (menit, dibulatkan ke atas) untuk mengalirkan volume tertentu. */
    public int hitungDurasiMenit(double volumeLiter) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    /** Nyalakan selama `menit`; mengembalikan LogAktuator yang dibuka. Error -> AktuatorTidakTersediaException. */
    @Override
    public LogAktuator nyalakan(int menit) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    /** BR-07: matikan aktuator. */
    @Override
    public void matikan() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public boolean isMenyala() {
        return Boolean.TRUE.equals(menyala);
    }

    public Double getDebitLiterPerMenit() { return debitLiterPerMenit; }
}
