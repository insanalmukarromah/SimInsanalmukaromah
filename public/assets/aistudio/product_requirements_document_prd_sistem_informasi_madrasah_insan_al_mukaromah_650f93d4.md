# PRODUCT REQUIREMENTS DOCUMENT (PRD)
## Sistem Informasi Akademik & Monitoring Perkembangan Santri (SIM-IAM)
**Madrasah Insan Al Mukaromah**

---

### 1. Informasi Dokumen
* **Nama Produk:** Sistem Informasi Madrasah Insan Al Mukaromah (SIM-IAM)
* **Versi Dokumen:** 1.0 (Draft)
* **Tanggal:** 10 Desember 2026
* **Platform:** Web Application (Responsive) & Mobile App (PWA / Android & iOS)
* **Konsep Utama:** *Paperless*, *User-Friendly*, *Real-Time Parent Engagement*

---

### 2. Latar Belakang & Tujuan Produk
#### 2.1 Latar Belakang
Madrasah Insan Al Mukaromah membutuhkan sistem digital terpadu untuk menggantikan pencatatan manual berbasis kertas (*paperless*). Pencatatan perkembangan belajar anak—khususnya kemampuan baca tulis Al-Qur'an/Iqro (*hanca*), hafalan, ibadah harian (*yaumiyah*), hingga rapor akhir tahun—perlu terdokumentasi dengan rapi dan dapat dipantau secara langsung oleh orang tua untuk menciptakan sinergi pendidikan antara madrasah dan rumah.

#### 2.2 Tujuan Utama
1. **Digitalisasi Operasional (*Paperless*):** Menghilangkan buku penghubung fisik, lembar absensi kertas, dan rekap rapor manual.
2. **Transparansi & Sinergi Orang Tua:** Memberikan laporan deskriptif yang hangat, persuasif, dan memotivasi orang tua dalam mendampingi ibadah dan belajar anak di rumah.
3. **Standarisasi Evaluasi:** Memastikan pencatatan *hanca* (Iqro/Al-Qur'an), hafalan, dan ibadah *yaumiyah* memiliki parameter penilaian yang seragam antar guru kelas.
4. **Kemudahan Akses (*Easy to Use*):** Antarmuka yang sederhana, elegan, dan dapat diakses dengan mudah melalui ponsel pintar maupun komputer.

---

### 3. Desain Sistem & Panduan UI/UX (*Design System*)
#### 3.1 Prinsip Desain UI/UX
* **Simple & Clean:** Tata letak tidak padat, menggunakan sistem *card-based* untuk menampilkan informasi utama.
* **Thumb-Friendly (Mobile):** Tombol aksi utama (seperti ceklis sholat atau input absensi) diletakkan di area yang mudah dijangkau ibu jari pada layar ponsel.
* **Informative & Warm:** Menggunakan bahasa antarmuka yang santun, edukatif, dan bernuansa Islami.

#### 3.2 Corporate Color Palette *(Disesuaikan dengan Identitas Madrasah)*
*(Catatan: Palet warna berikut disusun sebagai standar estetika Islami yang elegan. Kode warna HEX dapat disesuaikan agar presisi dengan file logo Madrasah Insan Al Mukaromah).*
* **Primary Color (Emerald Green - `#1B5E20`):** Melambangkan pertumbuhan, ketenangan, dan identitas Islami. Digunakan untuk *Header*, tombol utama (*Primary CTA*), dan navigasi aktif.
* **Secondary Color (Warm Gold / Amber - `#D4AF37`):** Melambangkan kemuliaan ilmu dan prestasi. Digunakan untuk *badge* pencapaian, ikon sorotan (*highlight*), dan aksen garis.
* **Background Color (Soft Ivory / Off-White - `#F9FBF9`):** Memberikan kenyamanan visual saat membaca laporan panjang dan menjaga kesan bersih.
* **Surface / Card Color (Pure White - `#FFFFFF`):** Untuk kontainer data dengan bayangan halus (*subtle shadow*).
* **Semantic / Status Colors:**
  * *Lancar / Lengkap (Success):* `#2E7D32` (Hijau Cerah)
  * *Belum Lancar (Warning):* `#F57C00` (Oranye Lembut)
  * *Diulangi / Perlu Bimbingan (Alert):* `#C62828` (Merah Marun Lembut)

---

### 4. Hak Akses Pengguna (*Role-Based Access Control* / RBAC)

| Modul / Fitur | Admin | Kepala Madrasah | Guru Kelas | Orang Tua Santri |
| :--- | :---: | :---: | :---: | :---: |
| **Data Master (Santri, Guru, Sekolah, Sarpras)** | CRUD | Read Only | Read Only (Santri Kelasnya) | Read Only (Anaknya) |
| **Kalender Kegiatan (Hijriyah & Masehi)** | CRUD | Read Only | Read Only | Read Only |
| **Silabus & Materi Ajar Keagamaan** | CRUD | Read Only | Read & Update Progres | Read Only (Highlight) |
| **Absensi Kehadiran Guru** | CRUD | CRUD / Monitoring | Read Only (Dirinya) | - |
| **Absensi Kehadiran Santri** | CRUD | CRUD *(Mode Pengganti)* | CRUD (Kelasnya) | Read Only (Anaknya) |
| **Evaluasi Hanca (Iqro/Al-Qur'an)** | CRUD | CRUD *(Mode Pengganti)* | CRUD (Kelasnya) | Read Only (Anaknya) |
| **Ceklis Ibadah Yaumiyah (Sholat & Shaum)**| CRUD | Read Only | CRUD (Kelasnya) | Read / Input & Monitoring |
| **Evaluasi Harian & Rapor Tahunan** | CRUD | Read & Approve | CRUD (Kelasnya) | Read Only & Download PDF |

*Keterangan: CRUD = Create, Read, Update, Delete.*

---

### 5. Spesifikasi Kebutuhan Fungsional (*Functional Requirements*)

#### 5.1 Modul Admin (Super User)
* **Manajemen Data Master:** Input, edit, dan hapus profil Sekolah, Data Guru (penugasan ID Guru & wali kelas), Data Santri (penugasan ID Santri, relasi akun orang tua, penempatan kelas), serta inventaris Sarana/Prasarana.
* **Manajemen Kurikulum:** Input Silabus dan Materi Ajar per tingkatan kelas (Fiqh Ibadah, Sejarah Islam, Hafalan Qur'an, Hafalan Do'a).
* **Kalender Akademik Dual-Date:** Mengelola kalender kegiatan madrasah selama satu tahun ajaran yang secara otomatis menampilkan konversi tanggal **Masehi dan Hijriyah** (termasuk penandaan otomatis bulan Ramadhan dan hari besar Islam).

#### 5.2 Modul Kepala Sekolah / Kepala Madrasah
* **Dashboard Eksekutif:** Ringkasan persentase kehadiran guru, kehadiran santri harian, dan progres capaian bacaan Al-Qur'an secara keseluruhan.
* **Monitoring Guru & Kelas:** Mengakses informasi ID Guru, rekap absensi guru, dan memantau kesesuaian materi ajar guru di tiap kelas.
* **Fitur Substitusi (*Guru Pengganti*):** Kepala Madrasah memiliki hak akses khusus untuk masuk ke mode **"Gantikan Guru Kelas"** apabila guru kelas berhalangan hadir. Dalam mode ini, Kepala Madrasah dapat menginput absensi santri, nilai *hanca*, dan catatan harian atas nama kelas tersebut.
* **Validasi Rapor:** Memeriksa dan memberikan pengesahan digital pada rapor tahunan santri.

#### 5.3 Modul Guru Kelas
* **Absensi Santri Harian:** Pencatatan status kehadiran santri (Hadir, Sakit, Izin, Alpa) secara cepat dalam satu layar (*one-tap attendance*).
* **Pencatatan Hanca (Iqro / Al-Qur'an):**
  * Input jilid/halaman Iqro atau nama Surat/Ayat Al-Qur'an.
  * Pemilihan status putusan evaluasi wajib menggunakan 4 kategori baku:
    1. **Lancar**
    2. **Belum Lancar**
    3. **Diulangi**
    4. **Perlu Bimbingan**
* **Update Materi Ajar & Hafalan:** Mencatat progres materi keagamaan (Fiqh Ibadah, Sejarah, Hafalan Qur'an, Hafalan Do'a) yang sedang dipelajari atau dihafalkan santri.
* **Ceklis Ibadah Yaumiyah:** Memantau dan memvalidasi ceklis Sholat 5 Waktu (Subuh, Dzuhur, Ashar, Maghrib, Isya) serta ceklis Shaum Ramadhan (aktif otomatis saat kalender Hijriyah memasuki bulan Ramadhan).
* **Pengisian Rapor Tahunan:** Menginput nilai akhir dan catatan perkembangan karakter santri untuk diterbitkan menjadi e-Rapor.

#### 5.4 Modul Orang Tua Santri
* **Isolasi Data (*Strict Privacy*):** Akun orang tua hanya terhubung dengan ID Santri anak kandungnya yang terdaftar (mendukung *multi-child* jika memiliki lebih dari satu anak di madrasah yang sama). Tidak dapat melihat data santri lain.
* **Dashboard Highlight & Narasi Otomatis (*Dynamic Templating*):**
  Sistem secara otomatis men-*generate* kalimat laporan yang hangat dan personal berdasarkan input guru. *(Contoh menggunakan variabel `[Nama_Santri]` = Raihan, `[Hanca]` = Iqro/Surat/Ayat)*:

  1. **Logika Narasi Hanca Iqro / Al-Qur'an:**
     * **Jika Status = Lancar:**
       > *"Alhamdulillah ananda bernama **[Nama_Santri]** membaca Iqro/Al-Qur’an **[Halaman/Surat/Ayat]** dengan baik dan lancar. Lanjutkan latihan bersama Ayah/Bunda di rumah ya."*
     * **Jika Status = Belum Lancar:**
       > *"Ananda bernama **[Nama_Santri]** membaca Iqro/Al-Qur’an **[Halaman/Surat/Ayat]** belum lancar. Tingkatkan latihan bersama Ayah/Bunda di rumah ya."*
     * **Jika Status = Diulangi:**
       > *"Ananda bernama **[Nama_Santri]** membaca Iqro/Al-Qur’an **[Halaman/Surat/Ayat]** harus diulangi. Tingkatkan latihan intensif bersama Ayah/Bunda di rumah ya."*
     * **Jika Status = Perlu Bimbingan:**
       > *"Ananda bernama **[Nama_Santri]** membaca Iqro/Al-Qur’an **[Halaman/Surat/Ayat]** harus diulangi. Harus mendapatkan bimbingan secara intensif bersama Ayah/Bunda di rumah ya."*

  2. **Logika Narasi Materi Keagamaan & Hafalan:**
     * Menampilkan progres Fiqh Ibadah, Sejarah, dan hafalan dengan pesan:
       > *"Ananda bernama **[Nama_Santri]** sedang menghafal **[Nama Do’a / Surat & Ayat]**, mohon dampingi prosesnya ya Ayah Bunda."*

  3. **Logika Narasi Ceklis Ibadah Yaumiyah (Sholat 5 Waktu & Shaum Ramadhan):**
     * **Jika Ceklis Terisi Penuh (100%):**
       > *"Alhamdulillah Ayah Bunda sudah mendampingi ibadah ananda **[Nama_Santri]** dengan baik."*
     * **Jika Ceklis Terdapat Kekosongan (Bolong-bolong):**
       > *"Ayah/Bunda tetap semangat untuk terus mengingatkan dan mendampingi ibadah ananda **[Nama_Santri]** ya..!"*

  4. **Pesan Penutup Baku (*Footer Card* pada Laporan Harian/Pekanan Orang Tua):**
     Setiap tampilan laporan perkembangan santri di layar orang tua wajib ditutup dengan kotak pesan khusus (*highlight box*) bertuliskan:
     > *"Terima kasih Ayah/Bunda, semoga segala upaya kita dalam mendidik anak-anak kita menjadi jariyah dan memperingan hisab kita di akhirat nanti. Semoga anak kita, Allah jadikan anak yang Soleh/Solehah."*

* **Akses Kalender & e-Rapor:** Melihat jadwal kegiatan madrasah dan mengunduh Rapor Tahunan santri dalam format PDF siap cetak.

---

### 6. Kebutuhan Non-Fungsional (*Non-Functional Requirements*)
1. **Responsivitas & Performa:** Aplikasi berbasis *Progressive Web App* (PWA) sehingga ringan dibuka di browser ponsel tanpa memakan memori besar, namun memiliki ikon di layar utama layaknya aplikasi native. Waktu muat halaman maksimal 3 detik pada jaringan 4G standar.
2. **Keamanan & Privasi Data:** Autentikasi berbasis *Role* dengan enkripsi kata sandi. Pencegahan kebocoran data lintas akun orang tua melalui validasi token ID Santri pada setiap permintaan API (*API Endpoint Authorization*).
3. **Ketersediaan & Pencadangan (*Backup*):** Pencadangan database otomatis setiap hari untuk menjamin keamanan data historis hafalan, absensi, dan rapor santri.
4. **Akurasi Penanggalan:** Integrasi sistem kalender menggunakan algoritma *Umm al-Qura* atau metode *Hisab* standar Kementerian Agama RI dengan opsi penyesuaian manual (+1/-1 hari) oleh Admin saat penetapan awal Ramadhan dan Syawal.

---

### 7. Alur Kerja Pengguna Utama (*User Flow* Singkat)
1. **Guru Kelas** membuka aplikasi di HP $\rightarrow$ Memilih Kelas $\rightarrow$ Melakukan Absensi Santri $\rightarrow$ Menginput *Hanca* & memilih putusan (misal: *Lancar*) $\rightarrow$ Mengisi progres hafalan & ceklis ibadah $\rightarrow$ Klik **Simpan & Kirim Laporan**.
2. **Sistem** memproses status inputan $\rightarrow$ Menyusun kalimat narasi otomatis sesuai aturan logika $\rightarrow$ Mengirim notifikasi ke akun **Orang Tua Santri**.
3. **Orang Tua Santri** membuka aplikasi $\rightarrow$ Melihat *Card* Ringkasan Hari Ini (Kalender Hijriyah/Masehi, Status Kehadiran, Narasi Bacaan Qur'an, Narasi Hafalan, Status Ceklis Sholat/Shaum, dan Doa Penutup).

---

### 8. Rencana Pengembangan Bertahap (*Roadmap* MVP)
* **Fase 1 (MVP - Bulan 1-2):** Manajemen Data Master (Admin), Login Multi-Role, Absensi Santri & Guru, Pencatatan Hanca & Narasi Otomatis Orang Tua, serta Ceklis Ibadah Yaumiyah.
* **Fase 2 (Bulan 3):** Modul Kalender Dual-Date (Hijriyah/Masehi), Fitur Guru Pengganti untuk Kepala Madrasah, serta Manajemen Silabus & Materi Ajar.
* **Fase 3 (Bulan 4):** Modul Generator e-Rapor Tahunan (PDF Export), Manajemen Sarana/Prasarana, dan optimalisasi *dashboard* analitik Kepala Madrasah.