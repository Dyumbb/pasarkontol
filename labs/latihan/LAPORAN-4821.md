# Laporan latihan membedah tiket #4821

| | |
| --- | --- |
| Repo kelompok | PasarKita_ETS_Webdev_Dayan_Aufa |
| Anggota yang mengerjakan | Dayan Restu Anasta (pengukuran dan laporan ini) |
| Tiket | #4821, Issue kelompok: #2 (ISI: cek nomornya di tab Issues) |
| Kondisi dinyalakan | 14.25.58 WIB (07.25.58 UTC), 8 November 2026 |
| Jam tiket dilaporkan | 14.35 WIB (07.35 UTC) |
| Laju beban dan lingkungan | RATE=1 (default 2, dikurangi karena RAM 8 GB), Linux Mint 22, Docker Engine, Intel i7-8650U, RAM 8 GB |

## Gejala
Tiket #4821 (Tim Dukungan Penjual) melaporkan halaman profil toko (`GET /api/sellers/{id}/profile`) terasa sangat lama dibuka, terutama pada toko dengan produk banyak, sejak sekitar 14.35 WIB (07.35 UTC). Halaman lain tidak dikeluhkan. Pengukuran kami menunjukkan endpoint profil memang lebih lambat daripada endpoint lain pada jam yang sama.

## Reproduksi
1. Data skala S: `task up PROFILE=core,observability`, `task seed SCALE=S`, lalu `task app` di terminal terpisah.
2. `task latihan:mulai` pada 14.25.58 WIB (07.25.58 UTC).
3. `task traffic DURATION=3h` di terminal lain, ditunggu sekitar 10 menit.
4. `k6 run -e RATE=1 labs/latihan/profile.k6.js` (3 menit, sekitar 14.45 sampai 14.48 WIB). Hasil: lihat Bukti 1.
5. Grafana "PasarKita Overview" (zona UTC, rentang 07.20 sampai 07.50 UTC), `curl` per penjual, `pg_stat_statements`.
6. Mengulang `curl` per penjual (ISI: berapa kali) dan menghitung query per request untuk penjual 1 dan penjual lain (ISI: hasil).

## Bukti
| # | Sumber | Pengamatan (fakta, berangka) | Lokasi |
| --- | --- | --- | --- |
| 1 | k6 | 180 request, 0% gagal. Latensi: rata-rata 572 ms, p50 434 ms, p95 1 s, p99 1,07 s, maksimum 1,25 s | ringkasan k6, run sekitar 14.45 sampai 14.48 WIB (ISI: jam persis) |
| 2 | Grafana | p95 `/api/sellers/{id}/profile` sekitar 1 s, endpoint lain mendekati 0 s. CPU proses 5 sampai 10% (puncak sekitar 17%), HikariCP "menunggu" 0, tidak ada data error 5xx | panel "p95 per endpoint", "CPU proses", "HikariCP koneksi", 07.34 sampai 07.50 UTC; `labs/latihan/bukti/` |
| 3 | `curl` | Penjual 1: 0,94 s. Penjual 2, 3, 50, 150: 0,38 sampai 0,41 s (satu sampel tiap penjual). ISI: hasil ulangan dan ukuran respons (`%{size_download}`) | `GET /api/sellers/{id}/profile`, 8 Nov 2026 |
| 4 | Database | ISI: jumlah query dan baris untuk satu request penjual 1 dibanding penjual lain, setelah `pg_stat_statements_reset()` | `task psql`, `pg_stat_statements` |
| 5 | Trace | ISI: langkah terlama dalam satu trace profil penjual 1 dan durasinya | Grafana Explore, Tempo, ISI jam UTC |

## Hipotesis
1. (belum terbukti) Waktu tambahan terjadi di dalam penanganan request profil penjual, bukan karena CPU, memori, atau pool koneksi database jenuh. Alasan: sumber daya tampak longgar dan tidak ada error, sementara latensi endpoint ini konsisten sekitar 1 s di p95.
2. (belum terbukti) Penjual 1 (yang menerima 30% request dari script beban) membutuhkan pekerjaan lebih banyak daripada penjual lain. Alasan: satu pengukuran `curl` menunjukkan 0,94 s dibanding sekitar 0,4 s. ISI: sesuaikan dengan hasil ulangan, jumlah query, dan trace.

## Yang diabaikan
- Peringatan `pasarkita.legacy.timeout is deprecated` tiap 30 detik: muncul sebelum dan sesudah kondisi dinyalakan dan tidak terkait endpoint profil.
- Peringatan `spring.jpa.open-in-view` saat aplikasi menyala: peringatan bawaan, tanpa bukti keterkaitan dengan tiket.
- Error `Failed to export spans` ke port 4318: terjadi karena container Tempo sempat mati dan sudah dinyalakan kembali.
- Query `count(orders)` di `pg_stat_statements`: statistik belum di-reset saat itu sehingga belum bisa dikaitkan ke endpoint profil.

## Langkah berikutnya
- Bandingkan trace profil penjual 1 dan penjual lain untuk mencari langkah yang durasinya berbeda.
- Hitung query per request kedua penjual setelah `pg_stat_statements_reset()`, lalu `EXPLAIN (ANALYZE, BUFFERS)` pada query yang dicurigai.
- Bandingkan jumlah produk tiap penjual dengan waktu responsnya (ISI: query `select seller_id, count(*) from product group by seller_id`).

## Keterbatasan
- Laptop 8 GB RAM menjalankan Docker, aplikasi, `task traffic`, dan k6 bersamaan; `RATE=1` dipakai.
- Satu run k6 (180 request); `curl` per penjual masih sedikit sampel.
- Grafana tidak punya data sebelum sekitar 07.34 UTC (traffic baru dinyalakan), jadi tidak ada pembanding sebelum dan sesudah kondisi dinyalakan.
- Tidak ada baseline Lab 0 untuk endpoint profil penjual.
