### 1. Identitas dan Lingkungan

| Komponen | Keterangan |
| :--- | :--- |
| **Nama Repo** | PasarKita_ETS_Webdev_Dayan_Aufa |
| **Anggota** | Dayan Restu Anasta, Muhammad Danish Aufa |
| **Tanggal Pengukuran** | 10 November 2026, 14.10 sampai 14.28 WIB (07.10 sampai 07.28 UTC) |
| **Seed kelompok** | Lihat `group.env` pada commit yang diukur |
| **Skala data dan jumlah baris** | Skala M. ISI: jumlah baris orders, product, customer, seller (query `select count(*)`) |
| **Commit yang Diukur** | ISI: hash commit saat run (cek `git log`; `1b2c8aa` dibuat 14.35 WIB, sesudah run selesai 14.28 WIB, jadi kemungkinan bukan yang diukur) |
| **Laptop (OS)** | Windows 11 |
| **Laptop (CPU)** | Intel(R) Core(TM) Ultra 7 155H (16 Cores, 22 Logical Processors) |
| **Laptop (RAM)** | ~32 GB (33.945.935.872 Bytes) |
| **Memori Docker** | 15 GB |
| **Versi Java** | openjdk 21.0.13 2026-10-20 LTS, OpenJDK Runtime Environment Temurin-21.0.13+9 (build 21.0.13+9-LTS), OpenJDK 64-Bit Server VM Temurin-21.0.13+9 (build 21.0.13+9-LTS, mixed mode, sharing) |
| **Versi Docker** | Docker version 29.9.2, build a82e528 |
| **Versi k6** | k6.exe v2.3.0 (commit/e088784614, go1.26.8, windows/amd64) |
| **Versi Task** | 3.54.0 |
| **Versi Database** | PostgreSQL 16.15 (Debian) |

### 2. Metode

Metode pengukuran menggunakan 1 kali run pemanasan yang hasilnya dibuang, dilanjutkan dengan 3 kali run utama yang direkam. Beban per endpoint dihasilkan menggunakan k6 secara lokal dengan durasi sekitar 3 menit per skenario. 

Kondisi pengukuran:
- Pengujian dilakukan di satu laptop yang sama yang juga menjalankan semua infrastruktur (Docker) dan aplikasi.
- Laptop dalam keadaan terhubung ke sumber daya listrik (charger).
- Aplikasi latar belakang seperti VS Code dan proses sistem tetap berjalan.
- Data di database tidak direset di antara ketiga run (hanya melakukan reset `pg_stat_statements`).
- Pengujian dilakukan pada 14.10.48 sampai 14.28.49 WIB (07.10.48 sampai 07.28.49 UTC).
- Sesi video call online saat run: ISI (ya/tidak; kalau ya, apakah kamera dimatikan).
- Perbaikan argumen pada WireMock (`--disable-http2-plain`) telah diaktifkan, dan ini berstatus sebagai perbaikan lingkungan infrastruktur, bukan perbaikan pada kode aplikasi PasarKita.

### 3. Hasil per endpoint

#### Tabel Run 1 (Start 2026-11-10 14:10:48 WIB = 07:10:48 UTC)
| Endpoint | Laju (req/detik) | p50 (ms) | p95 (ms) | p99 (ms) | Error % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| GET /api/products | 10.0 | 28 | 120 | 168 | 0.00 |
| GET /api/products/search | 3.0 | 46 | 161 | 200 | 0.00 |
| GET /api/products/{id} | 10.0 | 6 | 47 | 66 | 0.00 |
| POST /api/auth/login | 2.0 | 139 | 193 | 326 | 0.00 |
| POST /api/cart/items | 2.0 | 43 | 78 | 112 | 0.00 |
| POST /api/checkout | 2.0 | 343 | 402 | 500 | 0.00 |
| GET /api/admin/orders | 2.0 | 137 | 218 | 252 | 0.00 |
| GET /api/sellers/{id}/invoices | 2.0 | 42 | 246 | 266 | 0.00 |

#### Tabel Run 2 (Start 2026-11-10 14:17:07 WIB = 07:17:07 UTC)
| Endpoint | Laju (req/detik) | p50 (ms) | p95 (ms) | p99 (ms) | Error % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| GET /api/products | 10.0 | 30 | 126 | 195 | 0.00 |
| GET /api/products/search | 3.0 | 48 | 155 | 209 | 0.00 |
| GET /api/products/{id} | 10.0 | 7 | 47 | 69 | 0.00 |
| POST /api/auth/login | 2.0 | 131 | 180 | 213 | 0.00 |
| POST /api/cart/items | 2.0 | 42 | 73 | 137 | 0.00 |
| POST /api/checkout | 2.0 | 342 | 404 | 493 | 0.00 |
| GET /api/admin/orders | 2.0 | 134 | 237 | 306 | 0.00 |
| GET /api/sellers/{id}/invoices | 2.0 | 39 | 249 | 297 | 0.00 |

#### Tabel Run 3 (Start 2026-11-10 14:24:36 WIB = 07:24:36 UTC)
| Endpoint | Laju (req/detik) | p50 (ms) | p95 (ms) | p99 (ms) | Error % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| GET /api/products | 10.0 | 27 | 115 | 151 | 0.00 |
| GET /api/products/search | 3.0 | 49 | 157 | 191 | 0.00 |
| GET /api/products/{id} | 10.0 | 6 | 43 | 56 | 0.00 |
| POST /api/auth/login | 2.0 | 132 | 172 | 269 | 0.00 |
| POST /api/cart/items | 2.0 | 39 | 71 | 129 | 0.00 |
| POST /api/checkout | 2.0 | 339 | 399 | 435 | 0.00 |
| GET /api/admin/orders | 2.0 | 132 | 209 | 241 | 0.00 |
| GET /api/sellers/{id}/invoices | 2.0 | 38 | 254 | 288 | 0.00 |

#### Ringkasan Median dan Rentang [min - maks] dari 3 Run
| Endpoint | Median p50 (ms) | Rentang p50 | Median p95 (ms) | Rentang p95 | Median p99 (ms) | Rentang p99 | Error % |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| GET /api/products | **28** | [27 - 30] | **120** | [115 - 126] | **168** | [151 - 195] | 0.00 |
| GET /api/products/search | **48** | [46 - 49] | **157** | [155 - 161] | **200** | [191 - 209] | 0.00 |
| GET /api/products/{id} | **6** | [6 - 7] | **47** | [43 - 47] | **66** | [56 - 69] | 0.00 |
| POST /api/auth/login | **132** | [131 - 139] | **180** | [172 - 193] | **269** | [213 - 326] | 0.00 |
| POST /api/cart/items | **42** | [39 - 43] | **73** | [71 - 78] | **129** | [112 - 137] | 0.00 |
| POST /api/checkout | **342** | [339 - 343] | **402** | [399 - 404] | **493** | [435 - 500] | 0.00 |
| GET /api/admin/orders | **134** | [132 - 137] | **218** | [209 - 237] | **252** | [241 - 306] | 0.00 |
| GET /api/sellers/{id}/invoices| **39** | [38 - 42] | **249** | [246 - 254] | **288** | [266 - 297] | 0.00 |

#### Query per request (ISI dari pengukuran nyata)
Cara: di `task psql` jalankan `select pg_stat_statements_reset();`, kirim **satu** request ke endpoint, lalu
`select sum(calls) from pg_stat_statements where query not ilike '%pg_stat_statements%' and query !~* '^(begin|commit|rollback)';`
Tulis hasilnya di sini (jangan diisi dengan perkiraan).

| Endpoint | Query/request |
| :--- | :--- |
| GET /api/products | ISI |
| GET /api/products/search | ISI |
| GET /api/products/{id} | ISI |
| POST /api/auth/login | ISI |
| POST /api/cart/items | ISI |
| POST /api/checkout | ISI |
| GET /api/admin/orders | ISI |
| GET /api/sellers/{id}/invoices | ISI |

**Laporan Pengamatan dan Tafsiran**
- **Pengamatan:** Ketiga run diselesaikan tanpa error (0.00%) pada seluruh endpoint. Sebagian besar metrik konsisten di rentang yang sempit. Endpoint paling lambat secara keseluruhan pada metrik p95 dan p99 adalah `POST /api/checkout` (Median p99: 493 ms). Terdapat fluktuasi cukup lebar pada p99 di `POST /api/auth/login` (antara 213 ms pada Run 2 hingga 326 ms pada Run 1).
- **Tafsiran:** Tingkat ketahanan aplikasi sudah baik karena tidak ada crash saat dibebani trafik. Metrik `POST /api/checkout` kemungkinan menjadi lambat karena beban transaksi logika penulisan ke database (tabel pesanan dan invoice) ditambah latensi komunikasi dengan layanan pihak ketiga. Fluktuasi pada fitur login di Run 1 kemungkinan merupakan efek Garbage Collection (GC) sesaat di awal putaran.

### 4. Database

5 query teratas (`pg_stat_statements`), diambil pada run ISI (tulis run ke berapa):

calls | total_ms | mean_ms | rows |                                           query                                            
-------+----------+---------+------+--------------------------------------------------------------------------------------------
   361 |    15913 |   44.08 |  361 | select c1_0.id,c1_0.credit_limit,c1_0.email,c1_0.name,c1_0.password_hash from customer c1_
   361 |    14489 |   40.13 |  361 | select count(o1_0.id) from orders o1_0
   541 |    14115 |   26.09 |  541 | select count(p1_0.id) from product p1_0 where lower(p1_0.name) like lower(('%'||$1||'%')) 
   361 |    13227 |   36.64 | 6780 | select i1_0.id,i1_0.amount,i1_0.issued_at,i1_0.order_id,i1_0.seller_id from invoice i1_0 w
   339 |     6338 |   18.69 |  339 | select count(i1_0.id) from invoice i1_0 where i1_0.seller_id=$1

Hasil EXPLAIN untuk query yang dicurigai (Query Invoice):
                                                                        QUERY PLAN                                                                        
----------------------------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=24244.18..24246.51 rows=20 width=38) (actual time=70.394..73.076 rows=20 loops=1)
   Buffers: shared hit=20 read=17856
   ->  Gather Merge  (cost=24244.18..43647.90 rows=166306 width=38) (actual time=70.380..73.059 rows=20 loops=1)
         Workers Planned: 2
         Workers Launched: 2
         Buffers: shared hit=20 read=17856
         ->  Sort  (cost=23244.16..23452.04 rows=83153 width=38) (actual time=67.287..67.289 rows=17 loops=3)
               Sort Key: issued_at DESC
               Sort Method: top-N heapsort  Memory: 27kB
               Buffers: shared hit=20 read=17856
               Worker 0:  Sort Method: top-N heapsort  Memory: 27kB
               Worker 1:  Sort Method: top-N heapsort  Memory: 27kB
               ->  Parallel Bitmap Heap Scan on invoice  (cost=2287.07..21031.49 rows=83153 width=38) (actual time=8.808..59.680 rows=64543 loops=3)
                     Recheck Cond: (seller_id = 1)
                     Heap Blocks: exact=6012
                     Buffers: shared hit=4 read=17856
                     ->  Bitmap Index Scan on idx_invoice_seller  (cost=0.00..2237.18 rows=199567 width=0) (actual time=8.740..8.740 rows=193630 loops=1)
                           Index Cond: (seller_id = 1)
                           Buffers: shared hit=4 read=153
 Planning:
   Buffers: shared hit=100 read=4
 Planning Time: 0.644 ms
 Execution Time: 73.163 ms
(23 rows)

### 5. Sumber daya

Pemantauan sumber daya seperti CPU, pemakaian heap JVM, pool koneksi (HikariCP), dan jeda Garbage Collection dipantau secara real-time melalui Grafana pada rentang waktu pengukuran (UTC 07:10 hingga 07:28).

Angka yang dibaca dari panel (ISI per run, dalam satuan): CPU proses (puncak dan rata-rata, %), JVM heap (puncak, GiB), HikariCP aktif dan menunggu (puncak), jeda GC (puncak, ms/detik).

| Run | CPU puncak / rata-rata | Heap puncak | HikariCP aktif / menunggu | Jeda GC puncak |
| :--- | :--- | :--- | :--- | :--- |
| 1 | ISI | ISI | ISI | ISI |
| 2 | ISI | ISI | ISI | ISI |
| 3 | ISI | ISI | ISI | ISI |

![Grafana Screenshot 1](lab0-bukti/ssAtas.png)

![Grafana Screenshot 2](lab0-bukti/ssBawah.png)

### 6. Temuan mencurigakan (minimal 3)

**Temuan 1: Pengambilan Data Invoice Sangat Mahal secara I/O**
- **Pengamatan:** Rencana eksekusi (EXPLAIN) untuk pengambilan invoice berdasarkan `seller_id = 1` memicu pembacaan 17.856 buffer dari disk (read), dan membaca lebih dari 193.630 baris data hanya untuk mengembalikan 20 baris.
- **Bukti:** Berkas `explain-invoice.txt` yang menunjukkan `Rows Removed/Sorted` secara implisit dalam proses `Sort Method: top-N heapsort` dan indikator `Buffers: shared hit=4 read=17856`.
- **Hipotesis (belum terbukti):** Database mengambil terlalu banyak data dari tabel invoice menggunakan indeks `seller_id` saja, namun karena tidak ada indeks pada `issued_at`, database harus menyortir ratusan ribu data tersebut di memori sebelum memotongnya dengan *Limit 20*.
- **Dampak:** Memakan bandwidth I/O disk yang sangat besar dan membuang RAM untuk proses sorting.
- **Cara memverifikasi:** Buat indeks gabungan (composite index) pada `(seller_id, issued_at DESC)` di PostgreSQL, lalu jalankan `EXPLAIN (ANALYZE)` kembali.

**Temuan 2: Potensi Sequential Scan pada Endpoint Login**
- **Pengamatan:** Endpoint `POST /api/auth/login` mengalami p99 yang cukup lambat. Log query menunjukkan aplikasi menggunakan fungsi `upper()` pada pencarian email pelanggan.
- **Bukti:** Berkas log query lambat (`runN-pgss-full.txt`) menampilkan klausa: `select ... from customer ... where upper(email) = ...`.
- **Hipotesis (belum terbukti):** Penggunaan fungsi `upper()` membuat PostgreSQL tidak bisa menggunakan indeks B-Tree standar pada kolom email. Ini memaksa database mengeksekusi *Sequential Scan* dan mengkonversi setiap baris email ke huruf besar.
- **Dampak:** Proses login sangat tidak efisien dan akan terus melambat seiring bertambahnya jumlah pelanggan.
- **Cara memverifikasi:** Jalankan EXPLAIN pada query pencarian email login tersebut untuk membuktikan munculnya aktivitas `Seq Scan` pada tabel customer.

**Temuan 3: Endpoint Checkout Paling Lambat Secara Keseluruhan**
- **Pengamatan:** Endpoint `POST /api/checkout` menjadi endpoint paling lambat, dengan median p99 mencapai 493 ms.
- **Bukti:** Tabel Ringkasan Median (Bagian 3) pada endpoint `/api/checkout`.
- **Hipotesis (belum terbukti; kode belum dibaca, ini dugaan dari pola latensi):** Endpoint checkout menjalankan komunikasi sinkron ke layanan eksternal (via HTTP) di dalam *scope* koneksi database tunggal (terbungkus `@Transactional`).
- **Dampak:** Koneksi database dari pool HikariCP ditahan terlalu lama saat menunggu respon layanan eksternal, yang dapat memicu *connection starvation* jika *traffic* memuncak.
- **Cara memverifikasi:** Lakukan *profiling* metode checkout di sisi kode (Java/Spring) dan pisahkan komunikasi HTTP ke layanan eksternal (WireMock) agar berada di luar blok transaksi database.

### 7. Keterbatasan

Pengukuran performa (baseline) ini memiliki keterbatasan yang membuat angka yang dihasilkan tidak sepenuhnya merepresentasikan kondisi *production*:
1. Laptop digunakan untuk menjalankan semuanya sekaligus: k6 (penghasil beban), Docker/PostgreSQL, dan aplikasi Spring Boot. Terjadi kompetisi penggunaan CPU dan RAM antar-komponen secara lokal.
2. Data database tidak direset ulang ke skala awal (scale M) di antara jeda run 1, 2, dan 3. Tabel yang menerima `INSERT` akan terus membengkak jumlah datanya di tiap putaran pengujian.
3. Pemantauan Grafana menggunakan *query* dengan rate/resolusi 1 menit, sehingga *spike* atau lonjakan CPU berdurasi sangat singkat (milidetik) berpotensi tidak tergambar jelas pada grafik.

### 8. Lampiran

**Daftar perintah utama yang dijalankan:**
- `task doctor`
- `task warmup`
- `task lab LAB=0`
- `task app`
- `task reproduce LAB=0`
- `docker exec pasarkita-postgres-1 psql -U pasarkita -d pasarkita -c "EXPLAIN (ANALYZE, BUFFERS) select ..."`

**Daftar berkas (bukti run) di folder `lab0-bukti/`** (ISI: ganti `runN` dengan nomor run yang sebenarnya, dan simpan `waktu.txt` sebagai UTF-8):
- `explain-invoice.txt`
- `runN-baseline-table.md`
- `runN-pgss-calls.txt`
- `runN-pgss-full.txt`
- `runN-pgss.txt`
- `ssAtas.png`
- `ssBawah.png`
- `waktu.txt`