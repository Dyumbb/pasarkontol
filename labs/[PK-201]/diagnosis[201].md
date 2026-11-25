# Jurnal diagnosis

| | |
| --- | --- |
| Tiket | `PK-201`, Issue kelompok `#9` |
| Pemilik | `Muhammad Danish Aufa` (akun GitHub: `danishaufaa`) |
| Peninjau PR |  `<nama & akun kelompok lain>` |

## 1. Prediksi (isi sebelum mengukur)

| # | Dugaan (belum terbukti) | Yang akan saya ukur | Hasil yang saya harapkan |
| --- | --- | --- | --- |
| 1 | Endpoint `GET /api/admin/orders` mengalami masalah N+1 query saat Spring/Jackson menserialisasi `Page<Order>` (relasi lazy `lines` pada `Order` dan relasi eager `customer`/`product` diakses berulang untuk tiap dari 20 baris), ditambah query `SELECT count(id) FROM orders` pada tabel 1 juta baris di setiap permintaan halaman. | Latensi p50, p95, p99 lewat `task reproduce LAB=pk-201`, jumlah pemanggilan (`calls`) dan waktu eksekusi query di `pg_stat_statements`, serta `EXPLAIN (ANALYZE, BUFFERS)`. | Terlihat puluhan pemanggilan SQL berulang per 1 request HTTP (pola N+1 ke `order_line` dan `customer`) serta eksekusi `count` pada tabel `orders` yang menyumbang mayoritas latensi p95. |

Waktu menulis (WIB): `<11.58>`

## 2. Daftar asumsi dan batasan

| Batasan | Sumber (berkas dan bagian) | Jenis | Dampak pada pilihan |
| --- | --- | --- | --- |
| Struktur dan nama field respons JSON `GET /api/admin/orders` tidak boleh diubah (`content[].id`, `content[].customer.name`, `content[].total`, `content[].status`, `content[].createdAt`, `content[].lines` sebagai array untuk dihitung panjangnya, serta `page.number` dan `page.totalPages`). | `labs/pk-201/konteks/02-thread-tim-frontend.md` | **keras** | Tidak boleh mengubah `lines` menjadi integer `lineCount` dan tidak boleh menghilangkan `page.totalPages` (misal mengganti `Page` menjadi `Slice`). |
| Navigasi nomor halaman beserta total halaman wajib tetap ada dan urutan default harus order terbaru di atas (`createdAt DESC`). | `labs/pk-201/konteks/01-notulen-evaluasi-back-office.md` (Bagian 1) | **keras** | Paginasi berbasis nomor halaman (`page` & `size`) dan pengurutan `createdAt DESC` wajib dipertahankan. |
| Filter `status` pada daftar order paling sering digunakan untuk `PAID` dan `SHIPPED`. | `labs/pk-201/konteks/01-notulen-evaluasi-back-office.md` (Bagian 1) | **konteks** | Optimasi query/indeks juga harus menjaga performa jalur `findByStatus(status, pageable)`. |
| Usulan partisi tabel `orders` per bulan ditunda hingga order melewati 50 juta baris karena memerlukan perubahan skema besar dan penyesuaian foreign key. | `labs/pk-201/konteks/03-notulen-arsitektur-2025.md` (Usulan) | **keras** | Perbaikan dilarang mempartisi tabel `orders` per bulan. |
| Target p95 `GET /api/admin/orders` turun minimal 70% dari baseline Lab 0 (median p95 Lab 0 = 218 ms, target p95 <= 65,4 ms) dengan data yang ditampilkan tidak berubah. | `labs/pk-201/LAB.md` (Yang diharapkan) | **keras** | Perbaikan harus terbukti menurunkan p95 hingga <= 65,4 ms pada skala M tanpa mengubah isi data. |
| Permintaan ekspor CSV, penyamaan warna label status, jadwal on-call, dan retensi log 30 hari. | `01-notulen-evaluasi-back-office.md` (Bagian 2), `02-thread-tim-frontend.md`, `03-notulen-arsitektur-2025.md` | **tidak relevan** | Diabaikan karena merupakan backlog front-end/desain atau operasional di luar cakupan performa endpoint ini. |

## 3. Triage sinyal

| Sinyal | Kategori | Alasan dan bukti |
| --- | --- | --- |
| Halaman daftar order di back-office butuh 1–2 detik setiap kali dibuka padahal isinya hanya 20 baris dan dibuka ratusan kali sehari (Sari, Operasional). | **gejala utama** | Keluhan inti yang sesuai dengan deskripsi dan target performa pada `labs/pk-201/LAB.md`. |
| Order sudah lebih dari sejuta; usulan agar tabel order dipartisi per bulan (Bayu, Product Manager). | **solusi titipan** / **dugaan keliru** | Partisi tabel sudah ditolak/ditunda pada `03-notulen-arsitektur-2025.md` hingga order > 50 juta; lambatnya pengambilan 20 baris order mengarah pada inefisiensi pola akses data (N+1 / count), bukan kebutuhan partisi fisik. |

## 4. Catatan pengukuran

- `<12.11>` WIB — Sesudah perbaikan `task reproduce LAB=pk-201` (3 run setelah 1 pemanasan, 2 req/detik, 3 menit/run):
  - Run 1: p50 = `46 ms`, p95 = `72 ms`, p99 = `128 ms`, error = `0.00%` (360 req).
  - Run 2: p50 = `45 ms`, p95 = `58 ms`, p99 = `73 ms`, error = `0.00%` (360 req).
  - Run 3: p50 = `39 ms`, p95 = `55 ms`, p99 = `105 ms`, error = `0.00%` (361 req).
  - Ringkasan median sesudah perbaikan: p50 = `45 ms`, p95 = `58 ms` (turun `73,4%` dari baseline Lab 0 `218 ms`, memenuhi target `<= 65,4 ms`), p99 = `105 ms`.
- `15.42` WIB — Analisis `pg_stat_statements` sesudah perbaikan pada Run 3 (361 request HTTP menghasilkan 1.083 query atau `3 query/request`, turun dari `42 query/request`):
  - `SELECT count(*) FROM orders`: `361` calls, total `9475 ms`, mean `26.25 ms`.
  - `select o1_0.id,c1_0.id,c1_0.name,o1_0.total,o1_0.status,o1_0.created_at from orders o1_0 join customer c1_0 ...`: `361` calls (`344` + `17`), total `480 ms`, mean `1.33 ms`.
  - `SELECT order_id, id FROM order_line WHERE order_id IN (...)`: `361` calls, total `90 ms`, mean `0.25 ms`.
- `15.42` WIB — Analisis `EXPLAIN (ANALYZE, BUFFERS) SELECT count(*) FROM orders`: berubah dari `Parallel Seq Scan` (`17680` buffers, `138.784 ms`) menjadi `Parallel Index Only Scan using idx_orders_status on orders` dengan `Heap Fetches: 0`, `Buffers: shared hit=805`, Execution Time `34.627 ms`.
- `15.43` WIB — Verifikasi kontrak JSON lewat `GET /api/admin/orders?page=0&size=2`: seluruh field (`content[].id`, `customer.name`, `status`, `total`, `createdAt`, `lines` sebagai array, `page.number`, `page.totalPages`) tetap sama persis.

## 5. Dugaan awal vs temuan (isi di akhir)

Dugaan awal terbukti **benar**: kelambatan `GET /api/admin/orders` bukan disebabkan oleh tabel `orders` yang belum dipartisi, melainkan kombinasi `Parallel Seq Scan` pada `SELECT count(id) FROM orders` (rata-rata `41,81 ms`, puncak `138,78 ms`) dan 40 query N+1 berulang ke `customer` serta `order_line` (yang ikut men-join `product` dan `seller`) di setiap permintaan halaman. Dengan proyeksi DTO tanpa N+1 (`JOIN customer` + *batch fetch* `order_line` `WHERE order_id IN (...)`) dan indeks komposit `(status, created_at DESC)`, jumlah query menyusut dari 42 menjadi 3 query per request dan median p95 turun menjadi `58 ms` (`-73,4%` dari baseline Lab 0) tanpa mengubah kontrak JSON maupun paginasi `totalPages`.

## Hasil Foto
![Trace Grafana Tempo GET /api/admin/orders](hasilGRAFANA_TEMPO.png)