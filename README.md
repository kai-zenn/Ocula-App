# Ocula Android App

[![Traspac Competition 2027](https://img.shields.io/badge/Traspac-Competition%202027-blue.svg)](https://github.com/kai-zenn/Ocula-App)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-green.svg)](https://developer.android.com/jetpack/compose)

Ocula adalah aplikasi pendidikan Android yang mengintegrasikan pelacakan arah pandangan mata (*gaze tracking*) sebagai metode interaksi alternatif untuk materi pembelajaran dan kuis.

- **Repository Android:** [kai-zenn/Ocula-App](https://github.com/kai-zenn/Ocula-App)
- **Repository Backend:** [kai-zenn/Ocula-Backend](https://github.com/kai-zenn/Ocula-Backend)
- **Backend Demo:** [ocula-backend-nwl4.onrender.com](https://ocula-backend-nwl4.onrender.com)
- **Demo APK Release Tag:** [`v1.0.0-demo`](https://github.com/kai-zenn/Ocula-App/releases/tag/v1.0.0-demo)

---

## 1. Rubric Mapping

Pemetaan penilaian rubrik kompetisi terhadap implementasi teknis pada repository Android Ocula:

| Aspek Penilaian | Bobot | Bukti Implementasi Android |
|---|---:|---|
| **Logika Code** | 15 | [`StudentQuizViewModel.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/feature/student/quizz/StudentQuizViewModel.kt), [`StudentTopicsViewModel.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/feature/student/topics/StudentTopicsViewModel.kt) (StateFlow, reactive business logic, ViewModel, AppResult handling) |
| **User Interface** | 15 | [`StudentQuizScreen.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/feature/student/quizz/StudentQuizScreen.kt), [`MateriDetailScreen.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/feature/student/learning/MateriDetailScreen.kt) (Jetpack Compose, Material 3, Custom Rooms design system) |
| **Keamanan Aplikasi** | 10 | [`TokenAuthenticator.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/core/network/TokenAuthenticator.kt), [`EncryptedSessionStore.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/data/local/session/EncryptedSessionStore.kt) (Android Keystore, AES/GCM/NoPadding, Encrypted Preferences DataStore) |
| **Easy Development** | 10 | [`AppContainer.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/di/AppContainer.kt), build scripts (Manual DI, build properties, mock gaze support via `-PGAZE_SOURCE=mock`) |
| **Kreativitas Ide** | 10 | [`MaterialReaderRoute.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/feature/student/learning/MaterialReaderRoute.kt), [`core/gaze/`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/core/gaze) (Gaze dwell selection, PDF page navigation via gaze, calibration engine) |
| **Performa Sistem** | 10 | [`StudentQuizRepositoryImpl.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/data/repository/StudentQuizRepositoryImpl.kt) (Coroutines, Dispatchers.IO, lightweight memory state) |
| **Pengetahuan Dasar Code** | 10 | [`OculaNavHost.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/core/navigation/OculaNavHost.kt), [`OculaRoutes.kt`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/core/navigation/OculaRoutes.kt) (Type-safe navigation routes, separation of concerns) |
| **Penggunaan Database** | 10 | [`data/local/`](https://github.com/kai-zenn/Ocula-App/blob/main/app/src/main/java/com/example/ocula_app/data/local) (Encrypted DataStore for session & calibration; REST API client; Go/PostgreSQL backend) |
| **Kerapihan Code** | 10 | Clean package structure, Kotlin conventions, KDoc documentation, immutable UiState models |

---

## 2. Core Features

### Student Flow
1. **Autentikasi & Sesi:** Login siswa dengan token terenkripsi dan pemulihan sesi otomatis.
2. **Ruang Belajar:** Bergabung ke ruang kelas menggunakan kode akses.
3. **Mata Pelajaran & Topik:** Menjelajahi subjek, topik, materi, dan kuis.
4. **Pembaca PDF:** Membaca dokumen PDF satu halaman per layar dengan navigasi tombol Sebelumnya/Berikutnya menggunakan sentuhan atau dwell gaze.
5. **Kuis & Attempt:** Mengerjakan soal pilihan ganda, mengirim jawaban, serta melihat status dan skor attempt terakhir secara dinamis.

### Teacher Flow
1. **Ruang Kelas:** Membuat dan mengelola ruang kelas, serta melihat kode gabungan.
2. **Konten & Kuis:** Menambah materi pembelajaran, lampiran, dan menyusun kuis beserta versi soal.
3. **Progres:** Memantau kemajuan belajar siswa dalam kelas.

---

## 3. Android Architecture

Ocula menggunakan arsitektur **MVVM (Model-View-ViewModel)**, **Repository Pattern**, dan **Unidirectional Data Flow (UDF)**.

```mermaid
graph TD
    UI[Compose UI / Screens] -->|Events| VM[ViewModel]
    VM -->|StateFlow| UI
    VM -->|Calls| DR[Domain Repository Interface]
    DR -->|Implements| RI[Repository Implementation]
    RI -->|REST API| API[Retrofit Service / Go Backend]
    RI -->|Local Storage| DS[Encrypted DataStore]
```

### Jalur Integrasi Gaze
```mermaid
graph TD
    HW[Eyedid SDK / Mock Source] -->|Gaze Data| GS[GazeSource]
    GS -->|Position Flow| DD[DwellDetector]
    DD -->|Selection Trigger| GIH[GazeInteractionHost]
    GIH -->|Modifier| CT[Composable Target / Dwell Button]
```

---

## 4. Gaze Interaction & Calibration

Fitur pelacakan pandangan mata diimplementasikan melalui modul `core/gaze`:
- **`GazeSource`**: Kontrak sumber data gaze.
- **`EyedidGazeSource`**: Integrasi SDK Eyedid Gaze Tracker.
- **`MockGazeSource`**: Sumber simulasi gaze untuk pengujian tanpa perangkat keras.
- **`DwellDetector`**: Mendeteksi tatapan mata yang menetap (*dwell*) pada target dalam durasi tertentu.
- **`GazeInteractionHost` & `gazeTarget`**: Mendaftarkan elemen UI interaktif dan rendering overlay.
- **`GazeCalibrator`**: Kalibrasi titik layar dengan status yang disimpan melalui `DataStoreGazeCalibrationRepository`.

---

## 5. PDF Reader dan Page Navigation

- **`PdfRenderer`**: Membaca dokumen PDF secara lokal dari cache perangkat.
- **Rendering Halaman**: Menampilkan satu halaman per layar sebagai bitmap.
- **Navigasi Halaman**: Tombol **Sebelumnya** dan **Berikutnya** di bagian bawah layar.
- **Dwell Selection**: Pengguna menatap tombol navigasi halaman untuk berpindah halaman secara otomatis.
- **Touch Fallback**: Navigasi sentuh didukung penuh sebagai alternatif.

---

## 6. Session dan Security

Keamanan penyimpanan lokal dan komunikasi jaringan:
- **Android Keystore & `AndroidKeystoreSessionCrypto`**: Penggunaan enkripsi simetris dengan algoritma `AES/GCM/NoPadding` untuk mengamankan data sesi.
- **Encrypted Preferences DataStore**: Menyimpan token dan status sesi secara terenkripsi di perangkat.
- **`TokenAuthenticator` & `AuthHeaderInterceptor`**: Menyisipkan header `Authorization: Bearer` dan menangani pembaruan token otomatis saat respons HTTP 401 diterima.
- **`SessionGate`**: Mengatur navigasi berdasarkan status login dan peran pengguna (Guru/Siswa).

---

## 7. API dan Data Management

- **Retrofit & OkHttp**: Klien HTTP untuk komunikasi REST API.
- **DTO & Mapper**: Pemisahan model DTO dari backend dan domain model dengan validasi parsing.
- **Backend (Go + Gin + PostgreSQL)**: Layanan backend menyediakan endpoint REST untuk autentikasi, manajemen ruang belajar, materi, kuis, dan attempt ([Ocula-Backend](https://github.com/kai-zenn/Ocula-Backend)).

---

## 8. Build dan Installation

### Prasyarat
- Android Studio dengan dukungan versi AGP 9.4.1.
- **JDK 17** (Gradle 9.6 memerlukan runtime JDK 17).
- **Compile/Target SDK:** 37
- **Min SDK:** 30
- **Kotlin:** 2.2.10
- **AGP:** 9.4.1
- **Gradle:** 9.6.0

### Konfigurasi `local.properties`
Tambahkan konfigurasi berikut pada file `local.properties` di root project:

```properties
sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
EYEDID_LICENSE_KEY=YOUR_LICENSE_KEY
```

### Perintah Build
Mode sumber gaze dapat dikonfigurasi menggunakan flag `-PGAZE_SOURCE`:
- `eyedid` (Default)
- `mock` (Pengujian tanpa perangkat keras)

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

- **Unit Testing:** Pengujian unit logika ViewModel, fungsi mapper, dan domain (`testDebugUnitTest`).
- **Standar Kode:** Mengikuti konvensi Kotlin idiomatik dan dokumentasi KDoc.

---

## 10. Technical Notes

1. **Scope Gaze:** Interaksi gaze difokuskan pada navigasi tombol kuis, opsi jawaban, dan navigasi halaman PDF.
2. **Hasil Kuis:** Layar hasil kuis menampilkan skor total dan nilai maksimal (`maxScore`).
3. **Eyedid SDK:** Memerlukan lisensi valid dari vendor Eyedid yang dikonfigurasi melalui `local.properties`.

---

## 11. Repository dan License

- **Android Repository:** [kai-zenn/Ocula-App](https://github.com/kai-zenn/Ocula-App)
- **Backend Repository:** [kai-zenn/Ocula-Backend](https://github.com/kai-zenn/Ocula-Backend)
- **License:** Hak cipta dilindungi. Proyek Traspac Competition 2027.
