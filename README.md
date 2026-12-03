# SmartKebun — Smart Farming Management System

Aplikasi manajemen kebun rumah tangga (pekarangan/polybag) berbasis IoT simulasi.
Proyek **UAS Pemrograman Berorientasi Objek**, Universitas Siliwangi 2026 (Tema D09: Smart Farming Management System).

SmartKebun memantau kelembapan tanah dan suhu tiap bedeng, memberi rekomendasi tindakan (siram, tunda siram, naungi, pupuk, panen, cek perangkat), dan mengendalikan penyiraman otomatis maupun manual. Data sensor berasal dari **simulator internal**, bukan perangkat keras.

## Fitur utama

- Kebun berisi beberapa bedeng; satu bedeng dapat ditanami satu tanaman aktif (tomat, cabai, bawang merah, bawang daun).
- Perhitungan kebutuhan air per tanaman (polimorfik: buah, umbi, daun).
- Simulasi sensor tanah dan suhu setiap 10 detik, lengkap dengan validasi nilai (anomali), deteksi sensor offline, dan hujan acak.
- Penjadwalan penyiraman otomatis (diperiksa setiap 1 menit) dengan aturan: dilewati saat hujan atau tanah sudah cukup basah, ditunda ke 16.30 bila jatuh pada 11.00–14.00 kecuali kondisi KRITIS.
- Kontrol aktuator penyiram secara manual dan pencatatan log setiap aksi NYALA/MATI.
- Rekomendasi berprioritas berbasis Strategy pattern, dengan pencegahan duplikat dalam 1 jam.
- Dashboard status bedeng berwarna (hijau OPTIMAL, kuning WASPADA, merah KRITIS) dengan skor kesehatan kebun, sorotan rekomendasi paling mendesak, kartu ringkasan, dan grafik mini kelembapan per bedeng.
- Riwayat tindakan dengan filter, pencarian, dan ringkasan jumlah diterapkan/diabaikan.

Daftar lengkap aturan bisnis BR-01 s.d. BR-16 ada di [`docs/KICKOFF.md`](docs/KICKOFF.md).

## Teknologi

Java 17 · Spring Boot 3.3.5 (Web, Data JPA, Validation, Thymeleaf) · H2 (mode file) · JUnit 5 + Mockito · Maven Wrapper.

## Prasyarat

- JDK 17 atau lebih baru (`java -version`).
- Tidak perlu memasang Maven; gunakan Maven Wrapper yang sudah ada di repo.
- Port **8080** harus kosong.

## Menjalankan aplikasi

```bash
# Linux / macOS / Git Bash
./mvnw spring-boot:run

# Windows (Command Prompt / PowerShell)
mvnw.cmd spring-boot:run
```

Setelah log menampilkan `Started SmartKebunApplication`, buka <http://localhost:8080>.
Data awal (kebun demo) dibuat otomatis saat database masih kosong. Simulasi sensor mulai berjalan sendiri, jadi nilai di dashboard akan muncul dalam beberapa detik.

### Data tersimpan di file

Database memakai H2 mode file di folder `data/` (diabaikan Git). Data tetap ada setelah aplikasi dihentikan dan dijalankan lagi.
Untuk mengulang dari data awal, hentikan aplikasi lalu hapus folder `data/`.

Konsol database tersedia di <http://localhost:8080/h2-console> dengan JDBC URL `jdbc:h2:file:./data/smartkebun`, user `sa`, tanpa password.

## Halaman dan API

| Alamat | Keterangan |
|---|---|
| `GET /` | Dashboard status bedeng dan rekomendasi |
| `GET /riwayat` | Riwayat rekomendasi yang diterapkan atau diabaikan |
| `GET /jadwal` | Panel kontrol aktuator, jadwal penyiraman, dan log aktuator |
| `GET /api/dashboard` | Data status bedeng (JSON) |
| `GET /api/rekomendasi`, `GET /api/rekomendasi/riwayat` | Daftar rekomendasi dan riwayatnya |
| `POST /api/rekomendasi/{id}/terapkan`, `POST /api/rekomendasi/{id}/abaikan` | Terapkan atau abaikan rekomendasi |
| `POST /api/rekomendasi/bedeng/{bedengId}/buat` | Buat rekomendasi untuk satu bedeng |
| `GET /api/aktuator`, `GET /api/aktuator/log` | Panel aktuator dan log terbaru |
| `POST /api/aktuator/{bedengId}/nyalakan` | Nyalakan aktuator, body `{"durasiMenit": 10}` (1–60) |
| `POST /api/aktuator/{bedengId}/matikan` | Matikan aktuator |

Galat pada API aktuator dikembalikan sebagai JSON `{kode, pesan, waktu}` dengan status 400 (aturan bisnis/validasi) atau 409 (aktuator tidak tersedia/status tidak sesuai).

## Konfigurasi

Semua berada di `src/main/resources/application.properties`; nilai di bawah bersifat opsional.

| Properti | Bawaan | Fungsi |
|---|---|---|
| `smartkebun.simulasi.percepatan-evapotranspirasi` | `60` | Pengali kecepatan penguapan agar perubahan kelembapan terlihat saat demo |
| `smartkebun.simulasi.peluang-hujan` | `0.01` | Peluang hujan per siklus simulasi (0 untuk mematikan hujan) |
| `smartkebun.seed.enabled` | `true` | Isi data awal bila database kosong |

## Data awal demo

Kebun Pekarangan 60 m² dengan 4 bedeng (total 36 m²), masing-masing memiliki 1 sensor tanah, 1 sensor suhu, dan 1 aktuator penyiram.

| Bedeng | Tanaman | Luas | Mulsa | Umur (HST) | Fase |
|---|---|---|---|---|---|
| A | Tomat | 12 m² | ya | 50 | generatif |
| B | Cabai | 10 m² | ya | 30 | vegetatif |
| C | Bawang merah | 8 m² | tidak | 40 | generatif |
| D | Bawang daun | 6 m² | tidak | 25 | vegetatif |

## Struktur proyek

```
src/main/java/id/ac/unsil/smartkebun/
├── config/        konfigurasi (Clock, scheduling) dan DataSeeder
├── controller/    controller halaman (Thymeleaf) dan REST
├── domain/
│   ├── tanaman/      Tanaman (abstrak) + TanamanBuah/Umbi/Daun + TanamanFactory
│   ├── perangkat/    PerangkatIoT > Sensor > SensorTanah/SensorSuhu, AktuatorPenyiram, SimulatorLingkungan
│   ├── jadwal/       JadwalPerawatan (abstrak), JadwalPenyiraman, JadwalPemupukan
│   ├── rekomendasi/  RekomendasiEngine dan aturan-aturannya (Strategy pattern)
│   ├── kontrak/      interface antar-modul
│   ├── enums/ dan exception/
├── dto/           objek transfer data untuk tampilan dan API
├── repository/    repositori Spring Data JPA
└── service/       logika aplikasi dan tugas terjadwal
src/main/resources/   templates/ (dashboard, riwayat, jadwal), static/js/, application.properties
src/test/java/        pengujian unit (domain, aturan rekomendasi, service, controller)
docs/                 KICKOFF.md, diagram UML (docs/uml) dan perancangan OOD (docs/ood)
```

## Menjalankan pengujian

```bash
./mvnw test        # Windows: mvnw.cmd test
```

Pengujian memakai database H2 in-memory dan tidak mengisi data awal, sehingga tidak mengganggu folder `data/`.
Cakupan: logika domain (tanaman, perangkat, jadwal), seluruh aturan rekomendasi dan engine, service (aktuator, penjadwalan, simulasi sensor, rekomendasi, riwayat, dashboard), serta controller.

## Tim

| Anggota | Peran |
|---|---|
| 102 | Domain dan data (kebun, bedeng, tanaman, penyimpanan) |
| 117 | Perangkat, simulasi, dan penyiraman |
| 120 | Rekomendasi, pemupukan, dan dashboard |

Alur kerja Git: branch kerja per fitur (`feat/<nomor>-<topik>`), Pull Request ke `develop`, review silang, merge commit. Branch `main` hanya menerima merge dari `develop` pada milestone.
