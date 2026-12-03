package id.ac.unsil.smartkebun.domain.enums;

public enum Komoditas {

    TOMAT("Tomat",
            60, 80, 20, 30,
            new double[]{0.60, 0.85, 1.15, 0.80},
            15, 45, 80,
            new int[]{10, 24, 38, 52}),

    CABAI("Cabai",
            55, 75, 21, 30,
            new double[]{0.60, 0.80, 1.05, 0.85},
            15, 50, 90,
            new int[]{14, 28, 42, 56}),

    BAWANG_MERAH("Bawang Merah",
            50, 70, 20, 30,
            new double[]{0.50, 0.75, 1.05, 0.75},
            12, 35, 60,
            new int[]{7, 21, 35}),

    BAWANG_DAUN("Bawang Daun",
            60, 80, 18, 28,
            new double[]{0.70, 0.85, 1.00, 1.00},
            14, 30, 50,
            new int[]{7, 21, 35, 49});

    private static final int HARI_MENJELANG_PANEN = 7;

    private final String nama;
    private final double kelembapanMin;
    private final double kelembapanMaks;
    private final double suhuMin;
    private final double suhuMaks;
    private final double[] kc;
    private final int hstVegetatif;
    private final int hstGeneratif;
    private final int hstPanen;
    private final int[] jadwalPupukHst;

    Komoditas(String nama,
              double kelembapanMin, double kelembapanMaks,
              double suhuMin, double suhuMaks,
              double[] kc,
              int hstVegetatif, int hstGeneratif, int hstPanen,
              int[] jadwalPupukHst) {
        this.nama = nama;
        this.kelembapanMin = kelembapanMin;
        this.kelembapanMaks = kelembapanMaks;
        this.suhuMin = suhuMin;
        this.suhuMaks = suhuMaks;
        this.kc = kc;
        this.hstVegetatif = hstVegetatif;
        this.hstGeneratif = hstGeneratif;
        this.hstPanen = hstPanen;
        this.jadwalPupukHst = jadwalPupukHst;
    }

    public String getNama() {
        return nama;
    }

    public double getKelembapanMin() {
        return kelembapanMin;
    }

    public double getKelembapanMaks() {
        return kelembapanMaks;
    }

    public double getSuhuMin() {
        return suhuMin;
    }

    public double getSuhuMaks() {
        return suhuMaks;
    }

    public int getHstPanen() {
        return hstPanen;
    }

    public int[] getJadwalPupukHst() {
        return jadwalPupukHst.clone();
    }

    public double getKc(FaseTumbuh fase) {
        return switch (fase) {
            case SEMAI -> kc[0];
            case VEGETATIF -> kc[1];
            case GENERATIF -> kc[2];
            case MENJELANG_PANEN, PANEN -> kc[3];
        };
    }

    public FaseTumbuh faseUntuk(int hst) {
        if (hst >= hstPanen) {
            return FaseTumbuh.PANEN;
        }
        if (hst >= hstPanen - HARI_MENJELANG_PANEN) {
            return FaseTumbuh.MENJELANG_PANEN;
        }
        if (hst >= hstGeneratif) {
            return FaseTumbuh.GENERATIF;
        }
        if (hst >= hstVegetatif) {
            return FaseTumbuh.VEGETATIF;
        }
        return FaseTumbuh.SEMAI;
    }
}