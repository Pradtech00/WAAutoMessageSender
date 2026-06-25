# WA Auto Message Sender

Aplikasi Android untuk mengirimkan pesan WhatsApp secara berulang ke satu nomor target secara otomatis menggunakan **Accessibility Service** di Android. Aplikasi ini dikembangkan menggunakan **Kotlin** dan **Material Design UI**.

## Fitur Utama

- **Otomatisasi Pengiriman Pesan:** Mengirim pesan berulang sesuai dengan jumlah yang ditentukan pengguna.
- **Input Nomor WA yang Fleksibel:** Mendukung berbagai format input nomor telepon (misalnya: `0812xxx`, `62812xxx`, `+62812xxx`), yang otomatis diformat ke format internasional (`62812xxx`).
- **Pengaturan Kustom:**
  - Jumlah pengiriman pesan.
  - Jeda waktu (delay) antar pesan dalam satuan detik.
- **Kontrol Penuh:** Tombol **START** untuk memulai pengiriman otomatis dan tombol **STOP** untuk menghentikan proses kapan saja.
- **Status & Progress Real-Time:** Menampilkan status pengiriman (misalnya: `Mengirim 3/10`) beserta progress bar yang interaktif.
- **Penyimpanan Pengaturan Terakhir:** Menyimpan input nomor, pesan, jumlah pengiriman, dan jeda secara otomatis menggunakan `SharedPreferences`.
- **Indikator Aksesibilitas:** Deteksi status *Accessibility Service* secara real-time dengan akses cepat ke menu pengaturan sistem.

---

## Prasyarat & Teknologi

- **Android Studio** (Koala / Jellyfish / Ladybug atau versi terbaru)
- **Kotlin Gradle DSL**
- **Kotlin Version:** `2.0.0`
- **Gradle Version:** `8.5`
- **Minimum SDK:** `24` (Android 7.0 Nougat)
- **Target SDK:** `34` (Android 14)
- **Dependency Utama:**
  - AndroidX Core KTX
  - Material Design Components (v1.11.0)
  - ConstraintLayout

---

## Struktur Proyek

```text
WAAutoMessageSender/
├── build.gradle                 # Project-level Gradle build file
├── settings.gradle              # Konfigurasi repositori dan modul proyek
├── gradle.properties            # JVM & AndroidX settings
└── app/
    ├── build.gradle             # App-level build file (Dependency & SDK Config)
    ├── proguard-rules.pro       # Aturan obfuscation ProGuard
    └── src/main/
        ├── AndroidManifest.xml  # Deklarasi izin & Accessibility Service
        ├── java/com/waautosender/app/
        │   ├── MainActivity.kt              # Logika UI & Validasi Input
        │   ├── SettingsManager.kt           # Penyimpanan data lokal (SharedPreferences)
        │   └── WAAccessibilityService.kt    # Engine otomatisasi kirim pesan WA
        └── res/
            ├── layout/activity_main.xml     # Desain UI Material XML
            ├── values/
            │   ├── colors.xml               # Palet warna tema WhatsApp
            │   ├── strings.xml              # Teks lokalisasi
            │   └── themes.xml               # Gaya dan tema aplikasi
            ├── xml/
            │   └── accessibility_service_config.xml # Konfigurasi target paket WhatsApp
            └── drawable/
                └── ic_launcher_legacy.xml   # Ikon aplikasi
```

---

## Cara Build & Install

### Langkah 1: Clone Repository
Clone proyek ini ke direktori lokal Anda:
```bash
git clone https://github.com/username/WAAutoMessageSender.git
```

### Langkah 2: Buka di Android Studio
1. Jalankan **Android Studio**.
2. Pilih **Open** dan arahkan ke folder proyek `WAAutoMessageSender`.
3. Tunggu Gradle Sync selesai secara otomatis.

### Langkah 3: Build APK
1. Di menu Android Studio, pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
2. Setelah selesai, klik tombol **Locate** pada notifikasi popup untuk membuka folder APK yang dihasilkan.
3. Path output: `app/build/outputs/apk/debug/app-debug.apk`.

---

## Cara Penggunaan

1. **Aktifkan Layanan Aksesibilitas:**
   - Buka aplikasi.
   - Ketuk tombol **Aktifkan** pada kartu *Accessibility Service* di bagian bawah.
   - Anda akan diarahkan ke Pengaturan Sistem Android. Temukan **WA Auto Message Sender** di daftar Layanan Terunduh / Terpasang, lalu aktifkan layanannya.
2. **Konfigurasi Target & Pesan:**
   - Masukkan nomor tujuan WhatsApp target (misal: `08123456789`).
   - Tulis pesan yang ingin dikirimkan secara otomatis.
   - Tentukan **Jumlah Pengiriman** (misal: 10 kali) dan **Jeda Antar Pesan** (misal: 3 detik).
3. **Mulai Pengiriman:**
   - Tekan tombol **START**.
   - Sistem akan mengarahkan Anda ke aplikasi WhatsApp secara otomatis dan membuka ruang obrolan nomor tujuan.
   - Layanan Aksesibilitas akan mulai mengetik dan mengirim pesan secara berulang sesuai dengan konfigurasi yang dimasukkan.
4. **Menghentikan Proses:**
   - Untuk membatalkan atau menghentikan pengiriman sebelum selesai, kembali ke aplikasi **WA Auto Message Sender** lalu tekan tombol **STOP**.

---

## Catatan Keamanan & Batasan
- Aplikasi ini murni memanfaatkan **Accessibility Service API** untuk mengotomatisasi interaksi ketukan dan pengisian teks di atas UI resmi WhatsApp. Aplikasi tidak memerlukan akses ROOT atau API tidak resmi.
- Penggunaan pengiriman pesan spam dengan frekuensi terlalu cepat atau jumlah terlalu banyak dapat melanggar Ketentuan Layanan WhatsApp dan berisiko menyebabkan nomor Anda diblokir sementara/permanen oleh pihak WhatsApp. Gunakan secara bijak untuk kebutuhan pengujian personal.

## Lisensi
Proyek ini dilisensikan di bawah **MIT License**.
