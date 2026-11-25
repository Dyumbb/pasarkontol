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

- `<12.11>` WIB — Baseline `task reproduce LAB=pk-201` (3 run setelah 1 pemanasan, 2 req/detik, 3 menit/run):
  - Run 1: p50 = `132 ms`, p95 = `154 ms`, p99 = `172 ms`, error = `0.00%` (360 req).
  - Run 2: p50 = `128 ms`, p95 = `149 ms`, p99 = `160 ms`, error = `0.00%` (361 req).
  - Run 3: p50 = `128 ms`, p95 = `147 ms`, p99 = `164 ms`, error = `0.00%` (361 req).
  - Ringkasan median: p50 = `128 ms`, p95 = `149 ms`, p99 = `164 ms` (bukti: `labs/pk-201/out/baseline-table.md`).
- `<HH.MM>` WIB — Analisis `pg_stat_statements` pada Run 3 (361 request HTTP menghasilkan 15.162 query atau 42 query/request):
  - `select count(o1_0.id) from orders o1_0`: `361` calls, total `15095 ms`, mean `41.81 ms`.
  - `select l1_0.order_id ... from order_line ... join product ... join seller`: `7220` calls (N+1), total `780 ms`, mean `0.11 ms`.
  - `select c1_0.id ... from customer`: `7220` calls (N+1), total `371 ms`, mean `0.05 ms`.
  - `select o1_0.id ... from orders order by created_at desc limit 20`: `361` calls, total `234 ms`, mean `0.65 ms`.
- `<HH.MM>` WIB — Analisis `EXPLAIN (ANALYZE, BUFFERS)`:
  - `SELECT count(id) FROM orders`: `Parallel Seq Scan on orders`, `Buffers: shared hit=15727 read=1953`, Execution Time `138.784 ms`.
  - `SELECT ... FROM orders ORDER BY created_at DESC LIMIT 20 OFFSET 0`: `Index Scan Backward using idx_orders_created`, `Buffers: shared hit=23`, Execution Time `0.236 ms`.
- `<12.46>` WIB — Trace Grafana Tempo pada span `http get /api/admin/orders`: terlihat 1 query `orders`, diikuti 20 span query `customer`, 20 span query `order_line`, dan 1 span `count(id)` per request.

## 5. Dugaan awal vs temuan (isi di akhir)

## 4. Catatan pengukuran

> Urut waktu. Tiap baris: jam (WIB), apa yang diukur, hasil (angka dan satuan), lokasi bukti.

-

## 5. Dugaan awal vs temuan (isi di akhir)

> Dugaan awal benar, sebagian, atau salah? Apa yang mengubahnya? Satu sampai tiga kalimat.

