# Android 1: Atom CDS Inspector (peringkat 1)

Hanya merakam struktur teks skrin POS ke memori untuk dianalisis. Tiada data dihantar. Nombor 8 digit atau lebih ditutup automatik.

## Bina APK (GitHub Actions)
1. Muat naik semua fail projek ke repo (termasuk folder `android1` dan `.github/workflows`).
2. Tab **Actions** > **Bina APK Android 1** > **Run workflow**.
3. Bila siap (hijau), buka run tu, muat turun artifak **atom-cds-inspector-apk** (zip, di dalamnya `app-debug.apk`).
4. Kalau merah, hantar salinan log ralat kepada Aira. Kod ini belum pernah dikompil, jadi ralat awal mungkin berlaku.

## Pasang di Android 1
1. Salin `app-debug.apk` ke telefon dan buka. Benarkan "install unknown apps" untuk aplikasi fail yang digunakan.
2. Buka **Atom CDS Inspector** > butang 1 > aktifkan perkhidmatan dalam Accessibility.
3. Android 13 ke atas: kalau pilihan kelabu, pergi Tetapan > Apps > Atom CDS Inspector > menu tiga titik > **Allow restricted settings**, kemudian ulang langkah ini.
4. Butang 2 (Mula rakam 40 saat), tekan Home, buka POS, tambah 2-3 item ujian (satu dengan kuantiti 2, satu dengan diskaun), kekalkan skrin troli.
5. Kembali ke app, butang 3 untuk semak, butang 4 untuk kongsi rakaman kepada Aira.

Hanya guna troli ujian. Jangan rakam skrin yang ada nama atau nombor telefon pelanggan.
