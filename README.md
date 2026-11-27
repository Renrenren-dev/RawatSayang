# RawatSayang (Android · Jetpack Compose)

Aplikasi pemantauan kesehatan harian lansia untuk **Perawat Panti** dan **Keluarga Lansia**
(Proyek Akhir Praktikum PAPB TIF-A, Kelompok 06).

## Login
Alur: halaman awal (pilih **PERAWAT** / **KELUARGA LANSIA**) -> halaman username & password -> dashboard.

| Peran    | Username   | Password      | Lansia yang bisa dilihat |
|----------|------------|---------------|--------------------------|
| Perawat  | `perawat`  | `perawat123`  | semua                    |
| Keluarga | `keluarga` | `keluarga123` | Bu Siti Aminah, Pak Hartono |

Data demo (3 lansia, riwayat 7 hari, log aktivitas, jadwal) dibuat otomatis saat pertama kali dibuka.
Pak Hartono sengaja dibuat berstatus **Kritis** dan tren **MENURUN** untuk demo.

## Struktur (mengikuti proyek referensi)
```
com.rawatsayang.app
├── MainActivity.kt
├── data/
│   ├── local/        RawatSayangStore (JSON di SharedPreferences), SeedData
│   ├── model/        Models.kt (entitas + enum)
│   └── repository/   RawatSayangRepository (CRUD suspend, Dispatchers.IO)
├── domain/           4 fungsi inti (logika murni, bisa di-unit-test)
│   ├── VitalEvaluator              -> Fungsi Evaluasi Status Tanda Vital
│   ├── ActivityDeviationDetector   -> Fungsi Deteksi Deviasi Aktivitas Fisik
│   ├── WeeklyHealthCompiler        -> Fungsi Kompilasi Rata-Rata Kesehatan Mingguan
│   └── SafePortionAdvisor          -> Fungsi Penentu Porsi Aktivitas Harian Aman
├── util/             DateUtils
└── ui/
    ├── theme/        Color, Dimens, Shape, Type, Theme (teal & putih)
    ├── components/   RawatButton, RawatTextField, RawatNavigationBar, RawatCards,
    │                 LansiaDropdown, WeeklyTrendCard (grafik Canvas), RawatTone
    └── screens/
        ├── auth/       AuthFlow, AuthViewModel, LoginScreen
        ├── common/     DashboardViewModel, DashboardHeader (dropdown pilih lansia)
        ├── perawat/    PerawatMainScreen + VitalTab / ActivityTab / WeeklyTab / PortionTab (+ ViewModel)
        └── keluarga/   KeluargaMainScreen + KeluargaStatusTab / KeluargaGuideTab
```

## Asumsi yang perlu dicek
Laporan tidak menyebut nilai ambang numerik untuk beberapa aturan, jadi diisi asumsi umum
(ubah di konstanta `VitalEvaluator`):
- Sistolik normal 90–140 mmHg, gula darah 70–140 mg/dL, suhu 36,0–37,5 °C, tidur 5–10 jam.
- Setiap indikator di luar rentang = +1 poin; kenaikan sistolik ≥ 20 atau gula ≥ 50 = +1 poin.
- Status: 0 poin Normal, 1–2 Waspada, ≥ 3 Kritis (sesuai laporan).

## Menjalankan
Buka folder ini di Android Studio, tunggu Gradle sync, lalu Run `app`.
Unit test logika: `./gradlew test` (file `DomainLogicTest.kt`).
