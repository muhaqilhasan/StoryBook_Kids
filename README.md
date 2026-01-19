# 📚 StoryBook Kids

**StoryBook Kids** adalah aplikasi Android interaktif yang dirancang untuk memberikan pengalaman membaca cerita yang menyenangkan bagi anak-anak. Aplikasi ini berfokus pada cerita rakyat dan dongeng (seperti Kancil dan Timun Mas) yang dikemas dengan visual menarik dan audio latar yang menenangkan.

## 📱 Fitur Utama

* **Koleksi Cerita:** Menampilkan berbagai cerita rakyat dan fabel Indonesia.
* **Mode Baca (Reader):** Antarmuka membaca yang ramah anak dengan navigasi halaman yang mudah.
* **Audio Latar:** Dilengkapi dengan *background music* (BGM) yang sesuai dengan suasana cerita (Fabel & Legenda).
* **Data Lokal:** Menggunakan JSON untuk memuat data cerita secara offline, sehingga tidak memerlukan koneksi internet saat membaca.
* **UI Menarik:** Desain antarmuka yang cerah dan mudah digunakan oleh anak-anak.

## 📸 Screenshots

Berikut adalah tampilan antarmuka aplikasi StoryBook Kids.

| Halaman Utama (Home) | Perpustakaan (Library) | Tampilan Baca (Reader) |
| :---: | :---: | :---: |
| <img src="screenshots/home.jpeg" alt="Home Screen" width="200"/> | <img src="screenshots/library.jpeg" alt="Library Screen" width="200"/> | <img src="screenshots/reader.jpeg" alt="Reader Screen" width="200"/> |

## 🛠️ Teknologi yang Digunakan

* **Bahasa Pemrograman:** [Kotlin](https://kotlinlang.org/)
* **Minimum SDK:** Android 24+ (Sesuaikan dengan build.gradle Anda)
* **Format Data:** JSON (untuk konten cerita)
* **Arsitektur:** Native Android Development (Activity based)
* **IDE:** Android Studio

## 📂 Struktur Proyek

* `app/src/main/java/id/akaruuu/storybook_kids`: Berisi kode sumber Kotlin (Activity, Model).
* `app/src/main/assets`: Menyimpan file `stories.json`, gambar cerita, dan file audio (`.mp3`).
* `app/src/main/res/layout`: File XML untuk tampilan antarmuka pengguna.

## 🚀 Cara Menjalankan

1.  Clone repositori ini:
    ```bash
    git clone [https://github.com/username/StoryBook_Kids.git](https://github.com/username/StoryBook_Kids.git)
    ```
2.  Buka proyek di **Android Studio**.
3.  Biarkan Gradle melakukan sinkronisasi (*Sync Project*).
4.  Hubungkan perangkat Android atau gunakan Emulator.
5.  Klik tombol **Run** (▶️).

---
Dibuat oleh Muhammad Aqil Hasan
