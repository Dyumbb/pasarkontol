# Laporan latihan membedah tiket

| | |
| --- | --- |
| Repo kelompok | PasarKita_ETS_Webdev_Dayan_Aufa |
| Anggota yang mengerjakan | Dayan Restu Anasta, Muhammad Danish Aufa |
| Tiket | #4821, Issue kelompok: #1 |
| Kondisi dinyalakan | 21.25 WIB (14.25 UTC) |
| Jam tiket dilaporkan | 21.35 WIB (14.35 UTC) |
| Laju beban dan lingkungan | RATE=2 (default), Windows 11, Docker, Intel Ultra 7 155H, RAM 32GB |

## Gejala
Pengguna mengeluhkan bahwa halaman profil toko tertentu terasa sangat lambat atau mengalami lonjakan latensi yang parah saat diakses di bawah beban trafik, terutama pada toko-toko yang memiliki katalog produk besar. Masalah ini teramati mulai pukul 21:35 WIB (14:35 UTC) saat beban latihan dijalankan.

## Reproduksi
1. Jalankan `task reset` lalu `task lab LAB=latihan` untuk menyiapkan data skala S.
2. Jalankan aplikasi Spring Boot dengan `task app` di terminal terpisah.
3. Nyalakan kondisi latihan dengan perintah `java tools/Kondisi.java mulai` (pukul 21.25 WIB).
4. Jalankan background traffic menggunakan `task traffic DURATION=3h`.
5. Berikan beban pengujian spesifik pada endpoint profil menggunakan k6: `k6 run labs/latihan/profile.k6.js`.
6. Amati lonjakan latensi di Grafana serta lakukan pengecekan waktu respons per toko via skrip curl/PowerShell.

## Bukti
| # | Sumber | Pengamatan (fakta, berangka) | Lokasi |
| --- | --- | --- | --- |
| 1 | k6 | Median p50: 332.2 ms, p95: 846.04 ms, p99: 1.32 s, maks: 2.67 s, total request: 361, error: 0.00% | Terminal k6 run |
| 2 | Grafana | Terjadi lonjakan p95 pada endpoint `/api/sellers/{id}/profile` hingga >20 detik, antrean HikariCP melonjak bersamaan dengan naiknya beban | Dashboard Grafana (Rentang 21:25 - 21:50 WIB) |
| 3 | PowerShell / curl | Toko 1 (500 produk) memiliki median latensi 0.735 detik dengan payload 6081 bytes; sedangkan Toko 2 (25 produk) memiliki median latensi 0.285 detik dengan payload 2623 bytes | Terminal 4 (Uji respons per toko) |

## Hipotesis
1. (belum terbukti) Terjadi pemrosesan data secara berlebihan di memori (*in-memory processing*) pada kode aplikasi *endpoint* profil toko, di mana seluruh relasi produk penjual ditarik sekaligus tanpa paginasi yang efisien, sehingga penjual dengan produk masif (seperti Toko 1 dengan 500 produk) mengalami lonjakan waktu muat dan ukuran payload drastis.

## Yang diabaikan
- Fluktuasi penggunaan CPU proses yang relatif rendah (2% - 7%), karena bottleneck utama terbukti berada di tingkat antrean koneksi database (HikariCP) dan pemrosesan data payload profil, bukan keterbatasan kapasitas CPU laptop.

## Langkah berikutnya
- Memeriksa kode sumber backend pada *controller/service* profil penjual untuk melihat apakah ada pengambilan data koleksi produk tanpa limit/paginasi.
- Mengubah status *feature flag* `seller.dynamic-thumbnail` menjadi aktif untuk menguji apakah fitur tersebut memengaruhi atau meredakan lonjakan latensi pada toko berproduk banyak.

## Keterbatasan
- Pengujian dijalankan secara lokal di satu mesin yang sama (menjalankan k6, Docker PostgreSQL, dan Spring Boot secara bersamaan), sehingga potensi kompetisi sumber daya perangkat keras dapat memengaruhi kestabilan angka milidetik.
- Rentang waktu pemantauan Grafana menggunakan resolusi agregasi rate tertentu yang menyamarkan lonjakan mikro pada durasi yang sangat singkat.