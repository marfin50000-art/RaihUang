# RaihUang — prototipe Android

## Isi
Proyek Android Studio berbasis Kotlin + Jetpack Compose. Menyediakan layar demo:
- Login/daftar lokal
- Beranda saldo simulasi
- Tugas harian dan reward simulasi
- Form pengajuan penarikan (tidak mengirim uang)
- Riwayat transaksi lokal
- Kode referral contoh
- Tampilan dashboard admin contoh

## Membuat APK
1. Instal Android Studio versi yang mendukung Android Gradle Plugin 8.6.1.
2. Buka folder `RaihUang` melalui Android Studio.
3. Izinkan Gradle mengunduh dependensi dan tunggu proses Sync selesai.
4. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK debug biasanya berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Penting sebelum dipakai publik
Ini prototipe UI dan logika lokal, bukan layanan penghasilan sungguhan. Data dapat hilang saat aplikasi ditutup dan tidak ada server, keamanan akun, verifikasi tugas, ataupun pembayaran nyata.
Untuk produksi dibutuhkan backend/API, database, autentikasi aman, panel admin dengan role server-side, anti-fraud, syarat reward yang jelas, kebijakan privasi, serta integrasi penyedia pembayaran yang sah. Jangan menjanjikan penghasilan atau menerima deposit pengguna untuk membuka reward.
