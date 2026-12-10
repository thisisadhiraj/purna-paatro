# पूर्ण पात्रो (Purna Paatro) — Native Android Nepali Calendar

A lightweight, offline-first Native Android Nepali Calendar built with **Kotlin + Jetpack Compose (Material 3)**.

## Highlights
- **APK Size < 8 MB**: Zero bloated external icon, image, or JSON libraries. R8 + resource shrinking keeps release APKs around ~2–3 MB.
- **1000-Year Offline Surya Siddhanta Engine (`PanchangaEngine.kt`)**: Computes Bikram Sambat (BS 2000–3000) ↔ Gregorian (AD), Tithi + end-time, Paksha, Nakshatra + end-time, Yoga, Karana, Lagna, Chandra Rashi, Sunrise/Sunset (Kathmandu 27.7172° N, 85.3240° E), Rahu Kaal, and Day/Night Choghadiya dynamically.
- **Vedic Kundali & Saved History (`JyotishScreen.kt`)**: Computes North-Indian Lagna Kundali, Vimshottari Mahadasha/Antardasha, Dosha balance, Gemstone guide, and PDF export, with automatic local saving so multiple Kundalis can be kept and revisited.
- **Market & News (`MarketRepository.kt`, `MarketNewsScreen.kt`)**: Integrates official Nepal Rastra Bank (NRB) Forex rates, Nepali Gold & Silver (Bullion) prices, and parallel Nepali News RSS feeds with full `SharedPreferences` offline caching and an in-app article reader.
- **Sacred Crimson & Bronze Theme (`Theme.kt`)**: Full-screen crimson-to-bronze vertical gradient (`#660F24` -> `#702D09` -> `#241705`), translucent bronze cards, gold borders, and color-coded Choghadiya indicators.

## Building the APK
1. **Android Studio**: Open this folder in Android Studio Ladybug+ and click **Run** or **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
2. **GitHub Actions**: Push this folder to a GitHub repository. `.github/workflows/buildapk.yml` automatically builds `app-debug.apk` on JDK 17 (`./gradlew assembleDebug`) and uploads it as a downloadable artifact (and `android-apk.yml` is also included for release builds).
