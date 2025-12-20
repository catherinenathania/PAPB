// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Versi di bawah ini mungkin beda sedikit di laptopmu (8.0.0, 8.1.0, dst), biarkan saja versi angkanya.
    id("com.android.application") version "8.1.1" apply false
    id("org.jetbrains.kotlin.android") version "1.8.10" apply false

    // --- INI YANG WAJIB DITAMBAHKAN UNTUK FIREBASE ---
    id("com.google.gms.google-services") version "4.4.0" apply false
}