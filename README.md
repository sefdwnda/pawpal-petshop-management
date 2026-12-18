# PawPal PetShop Management System

Aplikasi desktop **Java Swing + SQLite** untuk proyek PBO. Dirancang agar mudah dipelajari dan dikembangkan melalui Apache NetBeans. Tema antarmuka menggunakan warna mint, hijau, krem, ilustrasi pet shop, ikon, kartu ringkasan, dan tabel data.

## Fitur aplikasi

1. **Daftar akun / Login** — buat akun staf baru, masuk menggunakan akun terdaftar. Akun demo awal: `admin` / `admin123`.
2. **Dashboard** — ringkasan jumlah produk, member, transaksi, omzet, dan peringatan stok minimum.
3. **Data Pemilik** — tambah, edit, hapus, dan lihat nama, nomor HP, email, serta alamat pemilik.
4. **Data Hewan** — tambah, edit, hapus data hewan, jenis, ras, usia, kelamin, catatan khusus, dan hubungan dengan pemilik.
5. **Produk & Stok** — kelola nama produk, kategori, harga, stok, batas minimum; tersedia contoh produk.
6. **Jadwal Reservasi** — buat reservasi layanan (grooming, mandi/pengeringan, potong kuku, pembersihan telinga, pemeriksaan dasar, perawatan kutu) dengan memilih hewan yang sudah terdaftar; nama pemilik diambil otomatis dari Data Pemilik. Status dapat ditandai selesai. Reservasi yang sudah dibayar di kasir otomatis hilang dari daftar ini dan tercatat di Riwayat Transaksi.
7. **Catatan Perawatan** — simpan tanggal perawatan, jadwal berikutnya, catatan, dan status perawatan.
8. **Transaksi / Kasir** — keranjang bisa berisi **produk dan layanan**. Tab "Reservasi & Layanan" menampilkan jadwal reservasi yang belum dibayar: tinggal klik dua kali (atau pilih beberapa lalu tekan tombol), lalu pilihan metode pembayaran langsung terbuka, dan member otomatis terisi jika pemilik hewan terdaftar sebagai member. Layanan tanpa reservasi cukup memilih jenis layanan dan biaya. Untuk pelanggan yang belum member, tombol **+ Member Baru** di kasir mendaftarkan member (data terisi otomatis dari pemilik hewan) sehingga transaksi itu langsung dapat poin; jika tidak, transaksi tetap bisa diproses sebagai "Tanpa member". Saat disimpan, otomatis: stok berkurang, poin member bertambah, reservasi ditandai lunas — semuanya dalam satu transaksi database.
9. **Pembayaran** — pilih metode Tunai, QRIS, Transfer Bank, atau Kartu Debit; lihat status dan tandai pembayaran lunas.
10. **Riwayat Transaksi** — melihat transaksi terdahulu dan poin yang diperoleh.
11. **Member & Poin** — kelola member. Sistem menambahkan 1 poin untuk setiap Rp10.000 transaksi member.
12. **Reward** — tukarkan poin member dengan hadiah yang tersedia; sistem memeriksa kecukupan poin dan stok, mengurangi poin/stok, dan menyimpan riwayat penukaran.

## Cara membuka di Apache NetBeans

1. Unduh ZIP ini lalu **ekstrak seluruh isi ZIP** ke folder yang mudah ditemukan, misalnya `Documents`.
2. Buka Apache NetBeans.
3. Pilih **File → Open Project**.
4. Pilih folder **`PetShop_Management_System`** hasil ekstrak (folder yang memiliki `pom.xml`).
5. Pastikan **JDK 17 atau lebih baru** terpasang dan koneksi internet tersedia saat Maven pertama kali mengunduh library SQLite.
6. Tunggu proses Maven selesai, kemudian klik kanan nama proyek → **Clean and Build**.
7. Klik **Run Project**. Aplikasi akan membuka halaman daftar/login.
8. Untuk mencoba, masuk dengan akun demo `admin` dan kata sandi `admin123`. Atau pilih daftar untuk membuat akun sendiri.

## Struktur folder

```text
PetShop_Management_System/
├── pom.xml
├── main.db
├── README.md
├── ANGGOTA_KELOMPOK.txt
└── src/main/
    ├── java/com/petshop/app/
    │   ├── Main.java          # inisialisasi database dan aplikasi
    │   ├── LoginFrame.java    # layar masuk dan daftar akun
    │   ├── MainFrame.java     # halaman dashboard dan modul manajemen
    │   ├── Database.java      # skema, data demo, query, dan transaksi
    │   ├── Theme.java         # warna, font, tombol, dan kartu
    │   └── ImageUtil.java     # pemuat gambar
    └── resources/images/      # banner dan ilustrasi kategori
```

## Catatan penting

- Database SQLite `main.db` berada di folder utama proyek. Jalankan proyek dari NetBeans dengan folder proyek sebagai working directory agar database yang digunakan konsisten.
- Data awal pemilik, hewan, produk, member, layanan, dan reward adalah **data demo** dan boleh diubah untuk presentasi.
- Untuk tugas kuliah, autentikasi ini masih versi demo: kata sandi disimpan sederhana di database. Jangan gunakan untuk akun atau data nyata tanpa menambahkan hashing kata sandi dan pengamanan lain.
- Pembayaran mencatat metode dan status pembayaran; ini bukan integrasi dengan bank atau payment gateway sungguhan.
- Sumber Java telah diperiksa dengan `javac --release 17`. Jalankan **Clean and Build** di NetBeans untuk memastikan dependensi Maven berhasil dimuat pada komputer Anda.
