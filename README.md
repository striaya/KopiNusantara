# ☕ Kopi Nusantara — Android App
**LKS IT Software Solution for Business**

Aplikasi pemesanan kopi berbasis Android menggunakan **Kotlin**, **Material Design 3**, dan **REST API**.

---

## 📁 Struktur Proyek

```
app/src/main/
├── java/com/lks/kopinusantara/
│   ├── KopiNusantaraApp.kt              ← Application class
│   ├── data/
│   │   └── local/
│   │       └── CartDatabase.kt          ← CartEntity + CartDao + AppDatabase (Room)
│   ├── model/
│   │   └── Models.kt                    ← Semua data class (Request & Response)
│   ├── network/
│   │   ├── ApiClient.kt                 ← Retrofit singleton
│   │   └── ApiService.kt                ← Semua endpoint API
│   ├── ui/
│   │   ├── auth/
│   │   │   ├── LoginActivity.kt
│   │   │   └── RegisterActivity.kt
│   │   ├── main/
│   │   │   └── MainActivity.kt
│   │   ├── home/
│   │   │   └── HomeFragment.kt          ← + CategoryAdapter + ProductAdapter
│   │   ├── cart/
│   │   │   └── CartFragment.kt          ← + CartAdapter
│   │   ├── history/
│   │   │   └── HistoryFragment.kt       ← + HistoryAdapter + CSV Export
│   │   └── profile/
│   │       └── ProfileFragment.kt
│   └── utils/
│       └── SessionManager.kt            ← SharedPreferences wrapper
│
└── res/
    ├── layout/
    │   ├── activity_login.xml
    │   ├── activity_register.xml
    │   ├── activity_main.xml
    │   ├── fragment_home.xml
    │   ├── fragment_cart.xml
    │   ├── fragment_history.xml
    │   ├── fragment_profile.xml
    │   ├── item_product.xml
    │   ├── item_cart.xml
    │   ├── item_history.xml
    │   └── list_item_dropdown.xml
    ├── menu/
    │   └── bottom_nav_menu.xml
    ├── navigation/
    │   └── nav_graph.xml
    └── values/
        ├── colors.xml                   ← Brand color (Kopi Brown palette)
        ├── strings.xml
        └── themes.xml
```

---

## 🎨 Brand Color (Material Design 3)

| Token              | Hex       | Deskripsi            |
|--------------------|-----------|----------------------|
| `md_theme_primary` | `#6B3A2A` | Kopi Gelap (utama)   |
| `md_theme_secondary` | `#A1887F` | Kopi Susu          |
| `md_theme_tertiary`  | `#C8963E` | Karamel             |
| `md_theme_background`| `#FFF8F5` | Latar warm white    |
| `md_theme_error`     | `#BA1A1A` | Merah (logout/error)|

---

## ⚙️ Dependensi Utama

```kotlin
// Navigation Component
implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
implementation("androidx.navigation:navigation-ui-ktx:2.7.7")

// Retrofit2 + Gson
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Glide
implementation("com.github.bumptech.glide:glide:4.16.0")
kapt("com.github.bumptech.glide:compiler:4.16.0")

// Room
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")
```

---

## 🔌 API Endpoints

| Method | Endpoint              | Deskripsi           |
|--------|-----------------------|---------------------|
| POST   | `/login`              | Login user          |
| POST   | `/register`           | Registrasi user     |
| GET    | `/categories`         | List kategori kopi  |
| GET    | `/products`           | List semua produk   |
| POST   | `/checkout`           | Submit pesanan      |
| GET    | `/history?userId={id}`| Riwayat pesanan     |

**Base URL:** `http://10.0.2.2/api/` (Android Emulator → localhost)

---

## 📦 Payload Contoh

### POST /login
```json
{ "email": "user@email.com", "password": "password123" }
```

### POST /register
```json
{ "full_name": "Budi Santoso", "email": "budi@email.com", "password": "pass123" }
```

### POST /checkout
```json
{
  "user_id": 1,
  "payment_method": "QRIS",
  "items": [
    { "product_id": 3, "quantity": 2, "price": 25000.0 }
  ]
}
```

---

## 📋 Aset yang Perlu Dibuat

Buat drawable vector icons berikut (bisa dari Android Studio → New Vector Asset):

| File                    | Icon Material    |
|-------------------------|------------------|
| `ic_coffee_logo.xml`    | `local_cafe`     |
| `ic_home.xml`           | `home`           |
| `ic_cart.xml`           | `shopping_cart`  |
| `ic_history.xml`        | `history`        |
| `ic_person.xml`         | `person`         |
| `ic_email.xml`          | `email`          |
| `ic_lock.xml`           | `lock`           |
| `ic_arrow_back.xml`     | `arrow_back`     |
| `ic_logout.xml`         | `logout`         |
| `ic_download.xml`       | `download`       |
| `ic_minus.xml`          | `remove`         |
| `ic_plus.xml`           | `add`            |
| `gradient_bottom.xml`   | Gradient shape   |
| `bg_quantity_selector.xml` | Rounded bg    |

### gradient_bottom.xml (drawable)
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="270"
        android:startColor="#00000000"
        android:endColor="#66000000" />
</shape>
```

### bg_quantity_selector.xml (drawable)
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <stroke android:width="1dp" android:color="@color/md_theme_outlineVariant" />
    <corners android:radius="20dp" />
</shape>
```

---

## 🗛 Fonts (Poppins)

Download dari [Google Fonts](https://fonts.google.com/specimen/Poppins) dan tambahkan ke `res/font/`:
- `poppins_regular.ttf`
- `poppins_semibold.ttf`
- `poppins_bold.ttf`

Buat `res/font/poppins_regular.xml`, `poppins_semibold.xml`, `poppins_bold.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<font-family xmlns:android="http://schemas.android.com/apk/res/android">
    <font android:font="@font/poppins_bold" android:fontWeight="700" />
</font-family>
```

---

## 🔐 Permissions (AndroidManifest.xml)

- `INTERNET` — koneksi API
- `WRITE_EXTERNAL_STORAGE` (maxSdk 28) — export CSV Android < 10
- `usesCleartextTraffic="true"` — izinkan HTTP ke `10.0.2.2`

---

## ✅ Fitur Summary

| Fitur                    | Implementasi                          |
|--------------------------|---------------------------------------|
| Login / Register         | Retrofit POST + SharedPreferences     |
| Session Management       | SessionManager (SharedPreferences)    |
| Bottom Navigation        | Navigation Component + NavGraph       |
| Katalog Produk           | Retrofit GET + RecyclerView Grid      |
| Filter Kategori          | Chip dinamis + filter list            |
| Keranjang Lokal          | Room Database (Flow/LiveData)         |
| Update Quantity          | CartDao insert/update/delete          |
| Checkout                 | Retrofit POST + clear Room            |
| Riwayat Pesanan          | Retrofit GET + status chip warna      |
| Export CSV               | MediaStore API / FileWriter           |
| Profil & Logout          | SessionManager.clearSession()         |
