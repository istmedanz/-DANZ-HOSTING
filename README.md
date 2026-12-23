# DANZ HOSTING — Android starter

Project Android Java dengan tema Dark Premium dan workflow GitHub Actions untuk membangun APK debug.

## Build
1. Buat repository GitHub baru bernama `DANZ-HOSTING`.
2. Upload seluruh isi folder ini ke branch `main`.
3. Buka tab **Actions** dan jalankan **Build DANZ HOSTING APK**.
4. Unduh artifact `DANZ-HOSTING-debug`.

## Batasan penting versi starter
Ini adalah kerangka UI Android dan pipeline build, **belum merupakan hosting bot yang berfungsi**. Pemilih ZIP saat ini hanya memilih file; belum mengekstrak atau menjalankan JavaScript. `BotService` hanya menyediakan contoh foreground service, bukan runtime Node.js.

Untuk memenuhi hosting Discord.js dan Baileys langsung dari APK, tahap berikutnya harus memasukkan runtime Node.js Android yang kompatibel (misalnya nodejs-mobile), mengelola proses per bot, ekstraksi ZIP yang aman, log stdout/stderr, serta izin folder melalui Storage Access Framework. WhatsApp Web automation juga tunduk pada kebijakan WhatsApp dan dapat terputus; jangan simpan atau bagikan kredensial sesi.
