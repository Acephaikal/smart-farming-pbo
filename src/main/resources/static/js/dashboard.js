(function () {
  "use strict";

  var INTERVAL_MS = 5000; // polling tiap 5 detik (NFR-01)
  var elBedeng = document.getElementById("bedeng");
  var elRek = document.getElementById("rekomendasi");
  var elInfo = document.getElementById("info");
  var elGalat = document.getElementById("galat");

  var LABEL_STATUS = {
    OPTIMAL: "Optimal",
    WASPADA: "Waspada",
    KRITIS: "Kritis",
    BELUM_ADA_DATA: "Menunggu data",
  };
  var LABEL_JENIS = {
    SIRAM: "Siram",
    TUNDA_SIRAM: "Tunda siram",
    PUPUK: "Pupuk",
    TUNDA_PUPUK: "Tunda pupuk",
    NAUNGI: "Naungi",
    PANEN: "Panen",
    CEK_PERANGKAT: "Cek perangkat",
  };

  function el(tag, kelas, teks) {
    var e = document.createElement(tag);
    if (kelas) {
      e.className = kelas;
    }
    if (teks !== undefined && teks !== null) {
      e.textContent = teks;
    }
    return e;
  }
  function angka(n, digit) {
    return n === null || n === undefined ? "-" : Number(n).toFixed(digit);
  }
  function waktu(iso) {
    return iso ? iso.replace("T", " ").substring(11, 19) : "-";
  }
  function tampilkanGalat(pesan) {
    elGalat.style.display = pesan ? "block" : "none";
    elGalat.textContent = pesan || "";
  }
  function ambil(url, opsi) {
    return fetch(url, opsi).then(function (res) {
      if (!res.ok) {
        return res
          .json()
          .catch(function () {
            return {};
          })
          .then(function (b) {
            throw new Error(b.pesan || "Server menjawab " + res.status);
          });
      }
      return res.json();
    });
  }

  function kartuBedeng(b) {
    var kartu = el("article", "bedeng " + b.status);
    var judul = el("div", "judul");
    judul.appendChild(el("strong", null, b.nama));
    judul.appendChild(
      el("span", "status " + b.status, LABEL_STATUS[b.status] || b.status),
    );
    kartu.appendChild(judul);
    kartu.appendChild(
      el("p", "tanaman", b.tanaman.replace("_", " ").toLowerCase()),
    );

    // Palang kelembapan: pita hijau = rentang ideal tanaman, garis hitam = nilai saat ini.
    var palang = el("div", "palang");
    palang.setAttribute("role", "img");
    palang.setAttribute(
      "aria-label",
      "Kelembapan tanah " +
        angka(b.kelembapan, 0) +
        " persen, rentang ideal " +
        angka(b.kelembapanMin, 0) +
        " sampai " +
        angka(b.kelembapanMaks, 0) +
        " persen",
    );
    var ideal = el("div", "ideal");
    ideal.style.left = Math.max(0, b.kelembapanMin) + "%";
    ideal.style.width =
      Math.max(0, Math.min(100, b.kelembapanMaks) - b.kelembapanMin) + "%";
    palang.appendChild(ideal);
    if (b.kelembapan !== null && b.kelembapan !== undefined) {
      var penanda = el("div", "penanda");
      penanda.style.left = Math.max(0, Math.min(100, b.kelembapan)) + "%";
      palang.appendChild(penanda);
    }
    kartu.appendChild(palang);
    var skala = el("div", "skala");
    skala.appendChild(el("span", null, "0%"));
    skala.appendChild(
      el(
        "span",
        null,
        "ideal " +
          angka(b.kelembapanMin, 0) +
          "–" +
          angka(b.kelembapanMaks, 0) +
          "%",
      ),
    );
    skala.appendChild(el("span", null, "100%"));
    kartu.appendChild(skala);

    var grid = el("div", "angka");
    [
      ["Kelembapan", angka(b.kelembapan, 0) + "%"],
      ["Suhu", angka(b.suhu, 1) + "°C"],
      ["Cuaca", b.hujan ? "Hujan" : "Tidak hujan"],
      ["Kebutuhan air", angka(b.kebutuhanAirLiter, 1) + " L"],
      ["Diperbarui", waktu(b.waktu)],
    ].forEach(function (p) {
      var baris = el("div");
      baris.appendChild(el("span", null, p[0] + " "));
      baris.appendChild(el("b", null, p[1]));
      grid.appendChild(baris);
    });
    kartu.appendChild(grid);

    var evaluasi = el("button", "sekunder", "Evaluasi sekarang");
    evaluasi.style.marginTop = "12px";
    evaluasi.addEventListener("click", function () {
      evaluasi.disabled = true;
      ambil("/api/rekomendasi/bedeng/" + b.id + "/buat", { method: "POST" })
        .then(function () {
          tampilkanGalat("");
          muat();
        })
        .catch(function (e) {
          evaluasi.disabled = false;
          tampilkanGalat("Evaluasi gagal: " + e.message);
        });
    });
    kartu.appendChild(evaluasi);
    return kartu;
  }

  function barisRekomendasi(r) {
    var baris = el("article", "rek");
    baris.appendChild(
      el("span", "prio " + r.prioritas, r.prioritas.toLowerCase()),
    );
    var isi = el("div", "isi");
    isi.appendChild(
      el("b", null, (LABEL_JENIS[r.jenis] || r.jenis) + " · " + r.bedeng),
    );
    isi.appendChild(el("span", null, r.alasan));
    isi.appendChild(el("small", null, "Dibuat " + waktu(r.waktu)));
    baris.appendChild(isi);

    var aksi = el("div", "aksi");
    var terapkan = el("button", null, "Terapkan");
    var abaikan = el("button", "sekunder", "Abaikan");
    terapkan.addEventListener("click", function () {
      kirim(r.id, "terapkan", [terapkan, abaikan]);
    });
    abaikan.addEventListener("click", function () {
      kirim(r.id, "abaikan", [terapkan, abaikan]);
    });
    aksi.appendChild(terapkan);
    aksi.appendChild(abaikan);
    baris.appendChild(aksi);
    return baris;
  }

  function kirim(id, aksi, tombol) {
    tombol.forEach(function (t) {
      t.disabled = true;
    });
    ambil("/api/rekomendasi/" + id + "/" + aksi, { method: "POST" })
      .then(function () {
        tampilkanGalat("");
        muat();
      })
      .catch(function (e) {
        tombol.forEach(function (t) {
          t.disabled = false;
        });
        tampilkanGalat("Tindakan gagal: " + e.message);
      });
  }

  function muat() {
    Promise.all([ambil("/api/dashboard"), ambil("/api/rekomendasi")])
      .then(function (hasil) {
        var bedeng = hasil[0],
          rek = hasil[1];
        elBedeng.textContent = "";
        if (bedeng.length === 0) {
          elBedeng.appendChild(
            el(
              "p",
              "kosong",
              "Belum ada bedeng bertanaman. Tambahkan bedeng dan tanaman, lalu aktifkan simulasi.",
            ),
          );
        }
        bedeng.forEach(function (b) {
          elBedeng.appendChild(kartuBedeng(b));
        });

        elRek.textContent = "";
        if (rek.length === 0) {
          elRek.appendChild(
            el(
              "p",
              "kosong",
              "Tidak ada rekomendasi baru. Semua bedeng dalam kondisi baik.",
            ),
          );
        }
        rek.forEach(function (r) {
          elRek.appendChild(barisRekomendasi(r));
        });

        elInfo.textContent =
          "Diperbarui otomatis tiap 5 detik. Terakhir: " +
          new Date().toLocaleTimeString("id-ID");
        tampilkanGalat("");
      })
      .catch(function (e) {
        tampilkanGalat(
          "Data tidak dapat dimuat: " +
            e.message +
            ". Coba lagi dalam beberapa detik.",
        );
      });
  }

  muat();
  setInterval(muat, INTERVAL_MS);
})();
