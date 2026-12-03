(function () {
  "use strict";

  var INTERVAL_MS = 5000; // polling tiap 5 detik (NFR-01)
  var MAKS_TITIK = 24; // jumlah titik grafik mini per bedeng
  var elBedeng = document.getElementById("bedeng");
  var elRek = document.getElementById("rekomendasi");
  var elInfo = document.getElementById("info");
  var elGalat = document.getElementById("galat");
  var elKpi = document.getElementById("kpi");
  var elToast = document.getElementById("toast");
  var riwayatNilai = {}; // id bedeng -> deret kelembapan untuk sparkline
  var nilaiSebelumnya = {};

  var LABEL_STATUS = { OPTIMAL: "Optimal", WASPADA: "Waspada", KRITIS: "Kritis", BELUM_ADA_DATA: "Menunggu data" };
  var LABEL_JENIS = {
    SIRAM: "Siram", TUNDA_SIRAM: "Tunda siram", PUPUK: "Pupuk", TUNDA_PUPUK: "Tunda pupuk",
    NAUNGI: "Naungi", PANEN: "Panen", CEK_PERANGKAT: "Cek perangkat",
  };
  var IKON_JENIS = {
    SIRAM: "💧", TUNDA_SIRAM: "⏳", PUPUK: "🧪", TUNDA_PUPUK: "⏸️", NAUNGI: "⛱️", PANEN: "🧺", CEK_PERANGKAT: "🛠️",
  };
  var IKON_TANAMAN = { TOMAT: "🍅", CABAI: "🌶️", BAWANG_MERAH: "🧅", BAWANG_DAUN: "🌿" };
  var NAMA_TANAMAN = { TOMAT: "Tomat", CABAI: "Cabai", BAWANG_MERAH: "Bawang merah", BAWANG_DAUN: "Bawang daun" };
  var URUT_PRIORITAS = { KRITIS: 4, TINGGI: 3, SEDANG: 2, RENDAH: 1 };

  function el(tag, kelas, teks) {
    var e = document.createElement(tag);
    if (kelas) { e.className = kelas; }
    if (teks !== undefined && teks !== null) { e.textContent = teks; }
    return e;
  }
  function angka(n, digit) {
    return n === null || n === undefined ? "-" : Number(n).toFixed(digit);
  }
  function waktu(iso) {
    return iso ? iso.replace("T", " ").substring(11, 19) : "-";
  }
  function rata(daftar) {
    if (daftar.length === 0) { return null; }
    return daftar.reduce(function (a, b) { return a + b; }, 0) / daftar.length;
  }
  function tampilkanGalat(pesan) {
    elGalat.style.display = pesan ? "block" : "none";
    elGalat.textContent = pesan || "";
  }
  var pewaktuToast = null;
  function toast(pesan) {
    elToast.textContent = pesan;
    elToast.classList.add("tampil");
    clearTimeout(pewaktuToast);
    pewaktuToast = setTimeout(function () { elToast.classList.remove("tampil"); }, 2800);
  }
  function ambil(url, opsi) {
    return fetch(url, opsi).then(function (res) {
      if (!res.ok) {
        return res.json().catch(function () { return {}; }).then(function (b) {
          throw new Error(b.pesan || (b.kode ? b.kode : "Server menjawab " + res.status));
        });
      }
      return res.json();
    });
  }

  // ---------- jam dan sapaan ----------
  function perbaruiJam() {
    var sekarang = new Date();
    var jam = sekarang.getHours();
    var sapa = jam < 11 ? "Selamat pagi" : jam < 15 ? "Selamat siang" : jam < 18 ? "Selamat sore" : "Selamat malam";
    document.getElementById("sapa").textContent = sapa + " 👋";
    document.getElementById("chip-waktu").textContent = "🕒 " + sekarang.toLocaleTimeString("id-ID");
  }

  // ---------- grafik mini kelembapan ----------
  function sparkline(deret) {
    var svgNs = "http://www.w3.org/2000/svg";
    var svg = document.createElementNS(svgNs, "svg");
    svg.setAttribute("class", "spark");
    svg.setAttribute("viewBox", "0 0 200 38");
    svg.setAttribute("preserveAspectRatio", "none");
    svg.setAttribute("aria-hidden", "true");
    if (deret.length < 2) { return svg; }
    var lebar = 200, tinggi = 38, pad = 3;
    var min = Math.min.apply(null, deret), maks = Math.max.apply(null, deret);
    if (maks - min < 4) { var tengah = (maks + min) / 2; min = tengah - 2; maks = tengah + 2; }
    var d = "";
    deret.forEach(function (v, i) {
      var x = (i / (deret.length - 1)) * lebar;
      var y = tinggi - pad - ((v - min) / (maks - min)) * (tinggi - 2 * pad);
      d += (i === 0 ? "M" : "L") + x.toFixed(1) + " " + y.toFixed(1) + " ";
    });
    var area = document.createElementNS(svgNs, "path");
    area.setAttribute("class", "area");
    area.setAttribute("d", d + "L" + lebar + " " + tinggi + " L0 " + tinggi + " Z");
    var garis = document.createElementNS(svgNs, "path");
    garis.setAttribute("class", "garis");
    garis.setAttribute("d", d);
    svg.appendChild(area);
    svg.appendChild(garis);
    return svg;
  }

  function catatRiwayat(daftarBedeng) {
    daftarBedeng.forEach(function (b) {
      if (b.kelembapan === null || b.kelembapan === undefined) { return; }
      var deret = riwayatNilai[b.id] || (riwayatNilai[b.id] = []);
      deret.push(Number(b.kelembapan));
      if (deret.length > MAKS_TITIK) { deret.shift(); }
    });
  }

  // ---------- hero dan ringkasan ----------
  function perbaruiHero(bedeng, rek) {
    var berdata = bedeng.filter(function (b) { return b.status !== "BELUM_ADA_DATA"; });
    var jumlah = function (s) { return berdata.filter(function (b) { return b.status === s; }).length; };
    var optimal = jumlah("OPTIMAL"), waspada = jumlah("WASPADA"), kritis = jumlah("KRITIS");
    var skorEl = document.getElementById("skor");
    var cincin = document.getElementById("cincin");
    var kalimat = document.getElementById("kalimat");

    if (berdata.length === 0) {
      skorEl.textContent = "–";
      cincin.style.setProperty("--p", 0);
      kalimat.textContent = bedeng.length === 0
        ? "Belum ada bedeng bertanaman. Tambahkan bedeng dan tanaman untuk mulai memantau."
        : "Sensor sedang membaca data pertama. Tunggu beberapa detik…";
    } else {
      // Skor: optimal = 100, waspada = 55, kritis = 10, dirata-rata
      var skor = Math.round((optimal * 100 + waspada * 55 + kritis * 10) / berdata.length);
      skorEl.textContent = skor;
      cincin.style.setProperty("--p", skor);
      if (kritis > 0) {
        kalimat.textContent = kritis + " bedeng dalam kondisi kritis. Segera periksa dan lakukan tindakan.";
      } else if (waspada > 0) {
        kalimat.textContent = waspada + " bedeng perlu diwaspadai, sisanya aman.";
      } else {
        kalimat.textContent = "Semua bedeng dalam kondisi optimal. Kebun Anda sehat! 🎉";
      }
    }

    var hujan = berdata.some(function (b) { return b.hujan; });
    var suhu = rata(berdata.filter(function (b) { return b.suhu !== null; }).map(function (b) { return b.suhu; }));
    var cuaca = document.getElementById("chip-cuaca");
    cuaca.textContent = berdata.length === 0 ? "⛅ Cuaca: -" : (hujan ? "🌧️ Hujan" : "☀️ Tidak hujan") + (suhu !== null ? " · " + angka(suhu, 1) + "°C" : "");

    // Sorotan: rekomendasi paling mendesak
    var sorot = document.getElementById("sorotan");
    var mendesak = rek.filter(function (r) { return r.prioritas === "KRITIS" || r.prioritas === "TINGGI"; });
    if (mendesak.length > 0) {
      var utama = mendesak[0];
      document.getElementById("sorot-judul").textContent =
        (IKON_JENIS[utama.jenis] || "") + " " + (LABEL_JENIS[utama.jenis] || utama.jenis) + " · " + utama.bedeng +
        (mendesak.length > 1 ? "  (+" + (mendesak.length - 1) + " lainnya)" : "");
      document.getElementById("sorot-isi").textContent = utama.alasan;
      sorot.classList.add("tampil");
    } else {
      sorot.classList.remove("tampil");
    }

    // Kartu angka ringkas
    var rataLembap = rata(berdata.filter(function (b) { return b.kelembapan !== null; }).map(function (b) { return b.kelembapan; }));
    var totalAir = berdata.reduce(function (a, b) { return a + (b.kebutuhanAirLiter || 0); }, 0);
    var data = [
      { ikon: "🌱", judul: "Bedeng aktif", nilai: bedeng.length, ket: optimal + " optimal · " + waspada + " waspada" },
      { ikon: "💧", judul: "Rata-rata kelembapan", nilai: rataLembap === null ? "-" : angka(rataLembap, 0) + "%", ket: "seluruh bedeng" },
      { ikon: "🚰", judul: "Kebutuhan air", nilai: angka(totalAir, 1) + " L", ket: "estimasi per hari" },
      { ikon: "🔔", judul: "Rekomendasi baru", nilai: rek.length, ket: mendesak.length + " mendesak" },
      { ikon: "⚠️", judul: "Bedeng kritis", nilai: kritis, ket: kritis > 0 ? "butuh tindakan" : "tidak ada", sorot: kritis > 0 },
    ];
    elKpi.textContent = "";
    data.forEach(function (d) {
      var k = el("div", "k" + (d.sorot ? " sorot" : ""));
      k.appendChild(el("span", null, d.ikon + " " + d.judul));
      k.appendChild(el("b", null, String(d.nilai)));
      k.appendChild(el("small", null, d.ket));
      elKpi.appendChild(k);
    });
  }

  // ---------- kartu bedeng ----------
  function kartuBedeng(b) {
    var kartu = el("article", "bedeng " + b.status);
    var judul = el("div", "judul");
    judul.appendChild(el("strong", null, b.nama));
    judul.appendChild(el("span", "status " + b.status, LABEL_STATUS[b.status] || b.status));
    kartu.appendChild(judul);

    var tokoh = el("div", "tokoh");
    tokoh.appendChild(el("div", "emoji", IKON_TANAMAN[b.tanaman] || "🌱"));
    var nama = el("div");
    nama.appendChild(el("div", "nama", NAMA_TANAMAN[b.tanaman] || b.tanaman));
    nama.appendChild(el("small", null, "Ideal " + angka(b.kelembapanMin, 0) + "–" + angka(b.kelembapanMaks, 0) + "% kelembapan"));
    tokoh.appendChild(nama);
    kartu.appendChild(tokoh);

    var besar = el("div", "nilai-besar");
    besar.appendChild(el("b", null, b.kelembapan === null ? "-" : angka(b.kelembapan, 0)));
    besar.appendChild(el("span", null, "% kelembapan tanah"));
    var sebelum = nilaiSebelumnya[b.id];
    if (b.kelembapan !== null && sebelum !== undefined && Math.abs(b.kelembapan - sebelum) >= 0.1) {
      var selisih = b.kelembapan - sebelum;
      besar.appendChild(el("em", selisih > 0 ? "naik" : "turun", (selisih > 0 ? "▲ +" : "▼ ") + angka(selisih, 1)));
    }
    if (b.kelembapan !== null) { nilaiSebelumnya[b.id] = b.kelembapan; }
    kartu.appendChild(besar);

    // Palang: pita hijau = rentang ideal tanaman, garis hitam = nilai saat ini.
    var palang = el("div", "palang " + b.status);
    palang.setAttribute("role", "img");
    palang.setAttribute("aria-label",
      "Kelembapan tanah " + angka(b.kelembapan, 0) + " persen, rentang ideal " +
      angka(b.kelembapanMin, 0) + " sampai " + angka(b.kelembapanMaks, 0) + " persen");
    var ideal = el("div", "ideal");
    ideal.style.left = Math.max(0, b.kelembapanMin) + "%";
    ideal.style.width = Math.max(0, Math.min(100, b.kelembapanMaks) - b.kelembapanMin) + "%";
    palang.appendChild(ideal);
    if (b.kelembapan !== null && b.kelembapan !== undefined) {
      var penanda = el("div", "penanda");
      penanda.style.left = Math.max(0, Math.min(100, b.kelembapan)) + "%";
      palang.appendChild(penanda);
    }
    kartu.appendChild(palang);
    var skala = el("div", "skala");
    skala.appendChild(el("span", null, "0%"));
    skala.appendChild(el("span", null, "zona ideal (hijau muda)"));
    skala.appendChild(el("span", null, "100%"));
    kartu.appendChild(skala);

    kartu.appendChild(sparkline(riwayatNilai[b.id] || []));

    var grid = el("div", "angka");
    [
      ["🌡️ Suhu", angka(b.suhu, 1) + "°C"],
      ["☁️ Cuaca", b.hujan ? "Hujan" : "Cerah"],
      ["🚰 Kebutuhan air", angka(b.kebutuhanAirLiter, 1) + " L"],
      ["🕒 Diperbarui", waktu(b.waktu)],
    ].forEach(function (p) {
      var baris = el("div");
      baris.appendChild(el("span", null, p[0]));
      baris.appendChild(el("b", null, p[1]));
      grid.appendChild(baris);
    });
    kartu.appendChild(grid);

    var evaluasi = el("button", "sekunder", "Evaluasi sekarang");
    evaluasi.style.marginTop = "12px";
    evaluasi.addEventListener("click", function () {
      evaluasi.disabled = true;
      ambil("/api/rekomendasi/bedeng/" + b.id + "/buat", { method: "POST" })
        .then(function (hasil) {
          tampilkanGalat("");
          toast(hasil && hasil.dibuat > 0 ? hasil.dibuat + " rekomendasi baru dibuat" : "Tidak ada rekomendasi baru untuk " + b.nama);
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

  // ---------- rekomendasi ----------
  function barisRekomendasi(r) {
    var baris = el("article", "rek " + r.prioritas);
    baris.appendChild(el("div", "jenis", IKON_JENIS[r.jenis] || "💡"));
    var isi = el("div", "isi");
    var judul = el("b");
    judul.appendChild(document.createTextNode((LABEL_JENIS[r.jenis] || r.jenis) + " · " + r.bedeng));
    judul.appendChild(el("span", "prio " + r.prioritas, r.prioritas.toLowerCase()));
    isi.appendChild(judul);
    isi.appendChild(el("span", "alasan", r.alasan));
    isi.appendChild(el("small", null, "Dibuat " + waktu(r.waktu) + (r.volumeLiter ? " · " + angka(r.volumeLiter, 1) + " liter" : "")));
    baris.appendChild(isi);

    var aksi = el("div", "aksi");
    var terapkan = el("button", null, "Terapkan");
    var abaikan = el("button", "sekunder", "Abaikan");
    terapkan.addEventListener("click", function () { kirim(r.id, "terapkan", [terapkan, abaikan], "Rekomendasi diterapkan ✅"); });
    abaikan.addEventListener("click", function () { kirim(r.id, "abaikan", [terapkan, abaikan], "Rekomendasi diabaikan"); });
    aksi.appendChild(terapkan);
    aksi.appendChild(abaikan);
    baris.appendChild(aksi);
    return baris;
  }

  function kirim(id, aksi, tombol, pesanSukses) {
    tombol.forEach(function (t) { t.disabled = true; });
    ambil("/api/rekomendasi/" + id + "/" + aksi, { method: "POST" })
      .then(function () {
        tampilkanGalat("");
        toast(pesanSukses);
        muat();
      })
      .catch(function (e) {
        tombol.forEach(function (t) { t.disabled = false; });
        tampilkanGalat("Tindakan gagal: " + e.message);
      });
  }

  // ---------- pemuatan data ----------
  function muat() {
    Promise.all([ambil("/api/dashboard"), ambil("/api/rekomendasi")])
      .then(function (hasil) {
        var bedeng = hasil[0];
        var rek = hasil[1].slice().sort(function (a, b) {
          return (URUT_PRIORITAS[b.prioritas] || 0) - (URUT_PRIORITAS[a.prioritas] || 0);
        });

        catatRiwayat(bedeng);
        perbaruiHero(bedeng, rek);

        elBedeng.textContent = "";
        document.getElementById("n-bedeng").textContent = bedeng.length;
        if (bedeng.length === 0) {
          elBedeng.appendChild(el("p", "kosong", "Belum ada bedeng bertanaman. Tambahkan bedeng dan tanaman, lalu aktifkan simulasi."));
        }
        bedeng.forEach(function (b) { elBedeng.appendChild(kartuBedeng(b)); });

        elRek.textContent = "";
        document.getElementById("n-rek").textContent = rek.length;
        if (rek.length === 0) {
          elRek.appendChild(el("p", "kosong", "✅ Tidak ada rekomendasi baru. Semua bedeng dalam kondisi baik."));
        }
        rek.forEach(function (r) { elRek.appendChild(barisRekomendasi(r)); });

        elInfo.textContent = "Diperbarui otomatis tiap 5 detik. Terakhir: " + new Date().toLocaleTimeString("id-ID");
        tampilkanGalat("");
      })
      .catch(function (e) {
        tampilkanGalat("Data tidak dapat dimuat: " + e.message + ". Coba lagi dalam beberapa detik.");
      });
  }

  perbaruiJam();
  setInterval(perbaruiJam, 1000);
  muat();
  setInterval(muat, INTERVAL_MS);
})();
