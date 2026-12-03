(function () {
  'use strict';
  var INTERVAL_MS = 5000; // polling tiap 5 detik
  var $ = function (id) { return document.getElementById(id); };
  var LABEL = { OPTIMAL: 'Optimal', WASPADA: 'Waspada', KRITIS: 'Kritis', BELUM_ADA_DATA: 'Menunggu data' };
  var JENIS = {
    SIRAM: ['💧', 'Siram'], TUNDA_SIRAM: ['⏸️', 'Tunda siram'], PUPUK: ['🌱', 'Pupuk'], TUNDA_PUPUK: ['⏳', 'Tunda pupuk'],
    NAUNGI: ['⛱️', 'Naungi'], PANEN: ['🧺', 'Panen'], CEK_PERANGKAT: ['🔧', 'Cek perangkat']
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
  function angka(n, d) { return n === null || n === undefined ? '-' : Number(n).toFixed(d); }
  function jam(iso) { return iso ? iso.replace('T', ' ').substring(11, 19) : '-'; }
  function galat(pesan) { var g = $('galat'); g.style.display = pesan ? 'block' : 'none'; g.textContent = pesan || ''; }
  function ambil(url, opsi) {
    return fetch(url, opsi).then(function (res) {
      if (!res.ok) {
        return res.json().catch(function () { return {}; }).then(function (b) { throw new Error(b.pesan || ('Server menjawab ' + res.status)); });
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
    if (b.kelembapan !== null) {
      var p = el('div', 'penanda'); p.style.left = Math.max(0, Math.min(100, b.kelembapan)) + '%'; palang.appendChild(p);
    }
    isi.appendChild(palang);
    var skala = el('div', 'skala');
    ['0%', 'ideal ' + angka(b.kelembapanMin, 0) + '–' + angka(b.kelembapanMaks, 0) + '%', '100%'].forEach(function (t) { skala.appendChild(el('span', null, t)); });
    isi.appendChild(skala);

    var chip = el('div', 'chip');
    chip.appendChild(el('span', null, '🌡️ ' + angka(b.suhu, 1) + ' °C'));
    chip.appendChild(el('span', null, b.hujan ? '🌧️ Hujan' : '☀️ Tidak hujan'));
    chip.appendChild(el('span', null, '💧 ' + angka(b.kebutuhanAirLiter, 1) + ' L/hari'));
    isi.appendChild(chip);
    k.appendChild(isi);

    var kaki = el('div', 'kaki');
    kaki.appendChild(el('span', null, 'Diperbarui ' + jam(b.waktu)));
    var tombol = el('button', 'sekunder', 'Evaluasi sekarang');
    tombol.addEventListener('click', function () {
      tombol.disabled = true;
      ambil('/api/rekomendasi/bedeng/' + b.id + '/buat', { method: 'POST' })
        .then(function () { galat(''); muat(); })
        .catch(function (e) { tombol.disabled = false; galat('Evaluasi gagal: ' + e.message); });
    });
    kaki.appendChild(tombol); k.appendChild(kaki);
    return k;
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
    tombol.forEach(function (t) { t.disabled = true; });
    ambil('/api/rekomendasi/' + id + '/' + aksi, { method: 'POST' })
      .then(function () { galat(''); muat(); })
      .catch(function (e) { tombol.forEach(function (t) { t.disabled = false; }); galat('Tindakan gagal: ' + e.message); });
  }

  // ---------- pemuatan data ----------
  function muat() {
    Promise.all([ambil('/api/dashboard'), ambil('/api/rekomendasi')]).then(function (h) {
      var bedeng = h[0], rek = h[1];
      statistik(bedeng, rek);
      var gb = $('bedeng'); gb.textContent = '';
      if (!bedeng.length) { gb.appendChild(el('p', 'kosong', 'Belum ada bedeng bertanaman. Tambahkan bedeng dan tanaman, lalu aktifkan simulasi.')); }
      bedeng.forEach(function (b) { gb.appendChild(kartu(b)); });
      var gr = $('rekomendasi'); gr.textContent = '';
      if (!rek.length) { gr.appendChild(el('p', 'kosong', '✅ Tidak ada rekomendasi baru. Semua bedeng dalam kondisi baik.')); }
      rek.forEach(function (r) { gr.appendChild(baris(r)); });
      $('info').textContent = 'Diperbarui otomatis tiap 5 detik · terakhir ' + new Date().toLocaleTimeString('id-ID');
      galat('');
    }).catch(function (e) { galat('Data tidak dapat dimuat: ' + e.message + '. Coba lagi dalam beberapa detik.'); });
  }

  perbaruiJam();
  setInterval(perbaruiJam, 1000);
  muat();
  setInterval(muat, INTERVAL_MS);
})();