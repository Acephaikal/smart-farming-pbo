# SmartKebun - Dokumen Kick-Off (Milestone M0)

Tema D09: Smart Farming Management System (kebun rumah tangga/pekarangan).
Package root: `id.ac.unsil.smartkebun`

## 1. Aturan Bisnis (BR-01 s.d. BR-16)

> Angka pada kolom "Parameter" adalah **usulan default** (dapat dikonfigurasi). Sepakati bersama tim/dosen pada kick-off.

| Kode | Aturan | Pemicu / Kondisi | Hasil | Kelas utama | Parameter usulan |
|------|--------|------------------|-------|-------------|------------------|
| BR-01 | Validasi rentang sensor | Nilai sensor di luar rentang valid | Pembacaan ditandai **anomali** (tidak dipakai evaluasi), status sensor **ERROR** | `Sensor` | Kelembapan 0-100 %; suhu -10..60 °C |
| BR-02 | Deteksi sensor mati | Tidak ada data > 30 menit | Status sensor **OFFLINE** | `PerangkatIoT.perbaruiStatus` | 30 menit |
| BR-03 | Rekomendasi siram | Kelembapan < ambang minimum tanaman | Rekomendasi **SIRAM**, prioritas **TINGGI**, disertai volume air | `AturanKelembapan`, `Rekomendasi` | Volume (L) = (target - aktual)/100 x luas bedeng (m²) x kedalaman akar efektif (m) x 10 |
| BR-04 | Validasi luas kebun | Menambah/mengubah bedeng | Ditolak bila luas <= 0 atau total luas bedeng > luas kebun | `KebunRumah` | - |
| BR-05 | Ambang batas konsisten | Konfigurasi ambang per komoditas & fase | Ambang minimum harus < target; nilai 0-100 %. Menentukan `StatusKondisi` (OPTIMAL/WASPADA/KRITIS) | `Tanaman`, `DapatDievaluasi` | KRITIS bila kelembapan jauh di bawah minimum (mis. < min - 10) |
| BR-06 | Hujan | Sensor/simulasi mendeteksi hujan | Rekomendasi **TUNDA_SIRAM** (prioritas SEDANG); jadwal siram otomatis **DILEWATI** | `AturanHujan` | - |
| BR-07 | Penyiraman selesai | Aktuator menyala hingga kelembapan >= target | Aktuator **mati**, jadwal **SELESAI**, log tersimpan | `AktuatorPenyiram`, `JadwalPenyiraman` | Target per komoditas |
| BR-08 | Larangan siram siang | Penyiraman otomatis terjadwal pada 11.00-14.00 dan status bukan KRITIS | Eksekusi **ditunda** (cegah penguapan/syok termal) | `JadwalPenyiraman` | Jendela 11.00-14.00 |
| BR-09 | Waktu penundaan | Akibat BR-08 | Jadwal dipindah ke **16.30** hari yang sama; bila KRITIS tetap jalan | `JadwalPenyiraman` | 16.30 |
| BR-10 | Suhu ekstrem | Suhu udara melewati batas | Rekomendasi **NAUNGI** (prioritas SEDANG; TINGGI bila bersamaan dengan kelembapan rendah) | `KondisiLingkungan`, `AturanSuhu` | Suhu > 35 °C |
| BR-11 | Anti-duplikasi rekomendasi | Rekomendasi dengan bedeng + jenis tindakan sama sudah dibuat < 1 jam lalu | Rekomendasi baru **tidak dibuat** | `RekomendasiEngine`, `RekomendasiRepository` | 1 jam |
| BR-12 | Tunda pupuk saat kering | Jadwal pupuk jatuh tempo dan tanah kering (di bawah ambang minimum) | Rekomendasi **TUNDA_PUPUK**, anjuran **siram terlebih dahulu** | `JadwalPemupukan`, `AturanPemupukan` | - |
| BR-13 | Satu tanaman aktif per bedeng | Menanam pada bedeng yang sudah memiliki tanaman aktif | Ditolak (`BedengSudahTerisiException`) | `Bedeng` | - |
| BR-14 | Rekomendasi tidak dari data rusak | Sensor bedeng berstatus ERROR/OFFLINE | Aturan berbasis sensor dilewati; dibuat rekomendasi **CEK_PERANGKAT** | `AturanSensor` | - |
| BR-15 | Tanaman umbi menjelang panen | `TanamanUmbi` fase MENJELANG_PANEN | Penyiraman dihentikan kecuali status **KRITIS** | `TanamanUmbi` | - |
| BR-16 | Panen bertahap daun | `TanamanDaun` dengan HST > batas panen | Rekomendasi **PANEN** bertahap | `TanamanDaun`, `AturanPanen` | Batas HST per komoditas |

Catatan perancangan: BR-14 dan detail BR-04/05/06/10/11 dirancang oleh Claude sebagai pelengkap logis; silakan sesuaikan.

## 2. Diagram UML (PlantUML)

- Use Case Diagram: [`uml/usecase.puml`](uml/usecase.puml)
- Conceptual Class Diagram: [`uml/class-conceptual.puml`](uml/class-conceptual.puml)

Render: <https://www.plantuml.com/plantuml> atau ekstensi PlantUML di VS Code/IntelliJ.

## 3. Alur Git Milestone M0

```
git checkout -b chore/117-skeleton
./mvnw compile        # atau: mvn compile
git add . && git commit -m "chore(#117): skeleton proyek SmartKebun"
```

## 4. Kontrak antar-modul (sesuai Pembagian Tugas bagian 7)

| Penyedia | Signature | Pemakai |
|---|---|---|
| 102 | `Tanaman.evaluasiKondisi(KondisiLingkungan) : StatusKondisi` | 120 |
| 102 | `Tanaman.rekomendasiTindakan(KondisiLingkungan, Bedeng) : List<Rekomendasi>` | 120 |
| 102 | `Tanaman.hitungKebutuhanAir(KondisiLingkungan, double luasM2) : double` | 117, 120 |
| 102 | `Tanaman.getJadwalPemupukanHst() : int[]` | 120 |
| 102 | `Bedeng.getTanamanAktif() : Optional<Tanaman>`, `getSensor(JenisBesaran) : Optional<Sensor>`, `getAktuator() : Optional<AktuatorPenyiram>` | 117, 120 |
| 117 | `Sensor.baca(KondisiLingkungan) : double`, `buatPembacaan(double, LocalDateTime) : PembacaanSensor` | 120 |
| 117 | `AktuatorPenyiram.nyalakan(int menit) : LogAktuator`, `matikan()`, `isMenyala()` | 120 |
| 117 | `SimulatorLingkungan.bangkitkan(Bedeng, LocalDateTime) : KondisiLingkungan` | 120 |
| 120 | `RekomendasiEngine.evaluasiBedeng(Bedeng, KondisiLingkungan) : List<Rekomendasi>` | 117 |

Catatan: `getSensor`/`getAktuator` dibuat `Optional` (dokumen tidak menyebut tipe kembalian); `KondisiLingkungan` berupa value object, bukan entitas.
