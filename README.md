# Ocula Android App

[![Traspac Competition 2027](https://img.shields.io/badge/Traspac-Competition%202027-blue.svg)](https://github.com/kai-zenn/Ocula-App)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-green.svg)](https://developer.android.com/jetpack/compose)

Ocula adalah aplikasi pendidikan modern berbasis Android yang mengintegrasikan interaksi alternatif **Gaze-Based Tracking** (pelacakan arah pandangan mata) untuk membantu siswa berinteraksi dengan materi pembelajaran dan kuis secara aksesibel dan inovatif. 

- **Repository Android:** [GitHub - Ocula-App](https://github.com/kai-zenn/Ocula-App)
- **Repository Backend:** [GitHub - Ocula-Backend](https://github.com/kai-zenn/Ocula-Backend)
- **Backend Demo:** [https://ocula-backend-nwl4.onrender.com](https://ocula-backend-nwl4.onrender.com)
- **Demo APK Release Tag:** [`v1.0.0-demo`](https://github.com/kai-zenn/Ocula-App/releases/tag/v1.0.0-demo)
- **Video Demo:** `[Link Video Demo]`

---

## 1. Rubric Mapping

Berikut adalah pemetaan penilaian rubrik kompetisi terhadap implementasi teknis pada repository Android Ocula:

| Aspek Penilaian | Bobot | Bukti Implementasi Android |
|---|---:|---|
| **Logika Code** | 15 | [StudentQuizViewModel.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/feature/student/quizz/StudentQuizViewModel.kt), [StudentTopicsViewModel.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/feature/student/topics/StudentTopicsViewModel.kt) (StateFlow, reactive business logic, ViewModel, AppResult handling) |
| **User Interface** | 15 | [StudentQuizScreen.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/feature/student/quizz/StudentQuizScreen.kt), [MateriDetailScreen.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/feature/student/learning/MateriDetailScreen.kt) (Jetpack Compose, Material 3, Custom Rooms design system) |
| **Keamanan Aplikasi** | 10 | [TokenAuthenticator.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/core/network/TokenAuthenticator.kt), [EncryptedSessionStore.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/data/local/session/EncryptedSessionStore.kt) (Android Keystore, AES-256-GCM, Encrypted Preferences DataStore) |
| **Easy Development** | 10 | [AppContainer.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/di/AppContainer.kt), build scripts (Manual DI, build properties, mock gaze support via `-PGAZE_SOURCE=mock`) |
| **Kreativitas Ide** | 10 | [MaterialReaderRoute.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/feature/student/learning/MaterialReaderRoute.kt), [core/gaze/](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/core/gaze) (Gaze-based dwell interaction, PDF page navigation via gaze, calibration engine) |
| **Performa Sistem** | 10 | [StudentQuizRepositoryImpl.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/data/repository/StudentQuizRepositoryImpl.kt) (Coroutines, Dispatchers.IO, caching, lightweight memory state) |
| **Pengetahuan Dasar Code** | 10 | [OculaNavHost.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/core/navigation/OculaNavHost.kt), [OculaRoutes.kt](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/core/navigation/OculaRoutes.kt) (Typed navigation routes, separation of concerns, SOLID architecture) |
| **Penggunaan Database** | 10 | [data/local/](file:///C:/Users/Asus/kotlin_app_projects/OculaApp/app/src/main/java/com/example/ocula_app/data/local) (Encrypted DataStore for session & calibration; REST API for remote business data; PostgreSQL backend reference) |
| **Kerapihan Code** | 10 | Clean package structure, Kotlin conventions, KDoc annotations, immutable UiState models |

---

## 2. Core Features

### Student Flow
1. **Autentikasi & Sesi:** Login siswa menggunakan kredensial terenkripsi dengan pemulihan sesi otomatis.
2. **Gabung Ruang Belajar:** Bergabung ke ruang belajar pengajar.
3. **Mata Pelajaran & Topik:** Memilih subjek dan menjelajahi daftar topik beserta materi dan kuis.
4. **Materi & Pembaca PDF:** Membaca materi dan membuka dokumen PDF dengan navigasi halaman berbasis sentuh atau dwell gaze (Sebelumnya/Berikutnya).
5. **Pengerjaan Kuis:** Mengerjakan soal pilihan ganda dengan dukungan pemilihan opsi melalui dwell gaze. Judul kuis dan status pengerjaan serta skor terakhir ditarik secara dinamis dari riwayat *attempt*.
6. **Hasil Kuis:** Menampilkan skor dan nilai maksimal dari attempt yang baru dikumpulkan.

### Teacher Flow
1. **Manajemen Ruang Belajar:** Membuat dan mengelola ruang kelas, melihat kode gabungan (*join code*).
2. **Manajemen Konten & Kuis:** Menambah materi pembelajaran, lampiran, dan menyusun kuis beserta versi soal.
3. **Progres Siswa:** Memantau kemajuan belajar siswa dalam ruang kelas.

---

## 3. Android Architecture

Ocula menerapkan arsitektur **MVVM (Model-View-ViewModel)** dengan **Repository Pattern** dan **Unidirectional Data Flow (UDF)**.

```mermaid
graph TD
    UI[Compose UI / Screens] -->|Events| VM[ViewModel]
    VM -->|StateFlow| UI
    VM -->|Calls| DR[Domain Repository Interface]
    DR -->|Implements| RI[Repository Implementation]
    RI -->|REST API| API[Retrofit Service / Backend]
    RI -->|Local Storage| DS[DataStore / Encrypted Store]
```

### Jalur Integrasi Gaze Interaction
```mermaid
graph TD
    HW[Eyedid SDK / Mock Source] -->|Gaze Data| GS[GazeSource]
    GS -->|Position Flow| DD[DwellDetector]
    DD -->|Selection Trigger| GIH[GazeInteractionHost]
    GIH -->|Modifier| CT[Composable Target / Dwell Button]
```

---

## 4. Gaze Interaction & Calibration

Fitur interaksi pandangan mata (*gaze tracking*) diimplementasikan melalui modul `core/gaze`:
- **`GazeSource`**: Kontrak abstrak sumber data gaze.
- **`EyedidGazeSource`**: Implementasi produksi menggunakan Eyedid Gaze Tracking SDK ([Configured]).
- **`MockGazeSource`**: Sumber simulasi gaze untuk pengujian tanpa perangkat keras ([Implemented]).
- **`DwellDetector`**: Mendeteksi tatapan mata yang menetap (*dwell*) pada koordinat target dalam durasi tertentu.
- **`GazeInteractionHost` & `gazeTarget`**: Mengelola pendaftaran elemen UI interaktif dan rendering *overlay* kursor gaze.
- **`GazeCalibrator` & `GazeCalibrationViewModel`**: Proses kalibrasi titik layar untuk akurasi pelacakan, dengan status yang disimpan secara lokal melalui `DataStoreGazeCalibrationRepository`.

> **Catatan Kepatuhan Klaim:** Mode mock disediakan sebagai alternatif pengembangan. Kalibrasi didukung pada sumber yang menyediakan kalibrator (seperti Eyedid). Tidak ada klaim akurasi perangkat keras absolut atau metrik latensi spesifik yang dibuat tanpa verifikasi perangkat.

---

## 5. PDF Reader dan Page Navigation (`Gaze-Based Page Navigation`)

Ocula mengimplementasikan navigasi dokumen PDF berbasis halaman demi stabilitas dan aksesibilitas gaze yang optimal:
- **`PdfRenderer`**: Membaca dokumen PDF secara lokal dari lampiran cache perangkat.
- **Halaman Aktif**: Merender satu halaman per layar menjadi bitmap secara efisien.
- **Navigasi Halaman**: Tombol **Sebelumnya** dan **Berikutnya** di bagian bawah layar.
- **Dwell Selection**: Pengguna dapat menatap tombol navigasi halaman untuk memicu perpindahan halaman secara otomatis tanpa scrolling vertikal.
- **Touch Fallback**: Sentuhan langsung tetap didukung penuh sebagai alternatif.

---

## 6. Session dan Security

Keamanan data sesi disimpan secara aman di perangkat:
- **Android Keystore**: Menyimpan kunci enkripsi simetris AES-256 secara aman di hardware-backed keystore.
- **Encrypted Preferences DataStore**: Mengenkripsi token autentikasi dan status sesi menggunakan `AES/GCM/NoPadding`.
- **`TokenAuthenticator` & `AuthHeaderInterceptor`**: Mengelola penyisipan header `Authorization: Bearer` pada setiap request Retrofit dan penanganan pembaruan token otomatis saat kedaluwarsa (401 Unauthorized).
- **`SessionGate`**: Mengarahkan navigasi otomatis berdasarkan status autentikasi dan peran (Guru/Siswa).

---

## 7. API dan Data Management

- **Retrofit & OkHttp**: Komunikasi jaringan REST API dengan interceptor logging dan manajemen request ID.
- **DTO & Mapper**: Pemisahan tegas antara Response DTO (`*Dto`) dan Domain Model (`*Models`) dengan validasi parsing yang ketat.
- **DataStore**: Penyimpanan lokal untuk preferensi, sesi terenkripsi, dan data kalibrasi.
- **Backend Integration**: Endpoint REST terhubung ke backend Ocula (Node.js/Express dengan PostgreSQL, lihat [Ocula-Backend](https://github.com/kai-zenn/Ocula-Backend)).

---

## 8. Build dan Installation

### Prasyarat
- Android Studio Ladybug / Koala atau yang lebih baru.
- JDK 17.
- Android SDK Platform 34+.
- Perangkat Android fisik (disarankan untuk pengujian Eyedid SDK) atau Emulator dengan dukungan kamera.

### Konfigurasi `local.properties`
Tambahkan konfigurasi berikut pada file `local.properties` di root project:

```properties
sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
EYEDID_LICENSE_KEY=YOUR_LICENSE_KEY
```

### Menjalankan Build via Command Line
Anda dapat menjalankan build debug menggunakan gradle wrapper (`gradlew` atau `gradlew.bat` di Windows). 

Mode sumber gaze dapat dikonfigurasi melalui `-PGAZE_SOURCE`:
- `eyedid` (Default)
- `mock` (Untuk pengujian tanpa SDK fisik)

Contoh perintah build dengan mode mock:
- **Linux / macOS:**
  ```bash
  ./gradlew assembleDebug -PGAZE_SOURCE=mock
  ```
- **Windows (PowerShell / Command Prompt):**
  ```powershell
  .\gradlew.bat assembleDebug -PGAZE_SOURCE=mock
  ```

---

## 9. Testing dan Code Quality

- **Unit Testing**: Pengujian logika ViewModel, mapper, dan fungsi utilitas (`testDebugUnitTest`).
- **Instrumented Testing**: Pengujian UI dasar padaandroidTest.
- **Code Standards**: Mengikuti konvensi penulisan Kotlin idiomatik, penamaan bersih, dan dokumentasi KDoc pada modul utama.

---

## 10. Technical Notes

1. **Scope Gaze:** Interaksi gaze difokuskan pada navigasi tombol kuis, opsi jawaban, dan navigasi halaman PDF. Tidak ada fitur gaze scrolling vertikal PDF yang diimplementasikan.
2. **Hasil Kuis:** Layar hasil kuis menampilkan skor total dan nilai maksimal (`maxScore`) sesuai kontrak data backend yang tersedia.
3. **Dependensi Eyedid SDK:** Memerlukan lisensi valid dari vendor Eyedid yang dikonfigurasi melalui `local.properties`.

---

## 11. Repository dan License

- **Backend Repository:** [https://github.com/kai-zenn/Ocula-Backend](https://github.com/kai-zenn/Ocula-Backend)
- **License:** Hak Cipta dilindungi. Proyek kompetisi Traspac Competition 2027.
