# Tugas Kelompok APAP

Backend service untuk sistem manajemen penerbangan dan pembayaran tagihan terpusat. Aplikasi ini dibangun menggunakan Java Spring Boot.

### Teknologi yang Digunakan
* Java: 17+
* Framework: Spring Boot 3.x
* Database: PostgreSQL
* ORM: Spring Data JPA / Hibernate
* Security: Spring Security + JWT (OAuth2 Resource Server)
* API Communication: RestTemplate
* Utility: Lombok, JavaFaker (untuk dummy data)

### Prasyarat Instalasi
1.  Java JDK 17 atau lebih baru.
2.  PostgreSQL terinstall dan berjalan.
3.  Gradle (atau gunakan `./gradlew`).

### Konfigurasi Environment (.env)
Aplikasi ini membutuhkan environment variables. Buat file `.env` atau atur di IDE Anda:

```
DATABASE_URL_DEV=jdbc:postgresql://localhost:35001/flight-dev
DATABASE_URL_PROD=jdbc:postgresql://localhost:35001/flight-prod
DEV_USERNAME=flight-dev
DEV_PASSWORD=CLI-825.2025X

PUBLIC_KEY_URL={url ke public key}
JWT_SECRET_KEY={jwt secret key}
CORS_ALLOWED_ORIGINS=http://localhost:5173

EXTERNAL_FLIGHT_SERVICE_URL=http://localhost:8080
EXTERNAL_BILL_SERVICE_URL=http://localhost:8080
EXTERNAL_ACCOMMODATION_SERVICE_URL=http://2306245560-be.hafizmuh.site
EXTERNAL_INSURANCE_SERVICE_URL=http://2306165572-be.hafizmuh.site
EXTERNAL_VEHICLE_SERVICE_URL=http://2306203690-be.hafizmuh.site
EXTERNAL_TOUR_SERVICE_URL=http://2306217071-be.hafizmuh.site

API_KEY={api key untuk create dan update bill}
COUPON_API_KEY={api key untuk use coupon}
```

### Flight Backend

**Fitur Utama:**

* Manajemen Maskapai (Airline) & Pesawat (Airplane): CRUD data maskapai dan armada pesawat.
* Penjadwalan Penerbangan (Flight): Membuat jadwal penerbangan dengan validasi rute, waktu, dan ketersediaan pesawat.
* Sistem Kelas & Kursi: Mendukung kelas Economy, Business, First dengan auto-generation kode kursi.
* Pemesanan (Booking): Booking tiket, validasi ketersediaan kursi, dan manajemen penumpang.
* Statistik: Melihat performa penjualan tiket bulanan.

**Hak Akses (Role)**

* SUPERADMIN: Akses penuh ke semua fitur.
* FLIGHT_AIRLINE: Manajemen penerbangan, pesawat, dan melihat statistik.
* CUSTOMER: Mencari penerbangan, membuat booking, melihat riwayat booking.

### Bill Backend

**Fitur Utama**

* Pembuatan Tagihan (Create Bill): Membuat tagihan otomatis saat booking terjadi (Flight, Hotel, dll).
* Integrasi Saldo: Memotong saldo customer dari layanan eksternal (Tour/Profile Service).
* Kupon Diskon: Menggunakan kupon dari layanan eksternal (Vehicle/Loyalty Service) untuk memotong jumlah tagihan.
* Payment Callback: Memberitahu layanan terkait (misal: Flight Service) bahwa pembayaran sukses.

**Integrasi Eksternal**

Service ini bertindak sebagai Orchestrator pembayaran yang berkomunikasi dengan:

* Auth Service: Mengambil data user dan role.
* Tour Service: Mengambil saldo customer (GET /api/profile/customers/{id}) dan memotong saldo (POST .../balance).
* Vehicle Service: Validasi kupon (GET /api/loyalty/coupons/use).
* Flight/Accommodation/Insurance: Mengirim callback status pembayaran.

### Dokumentasi API

Dokumentasi API bisa diakses di [sini](https://drive.google.com/file/d/1KfOb3xuXrg5siGmJuOsSbXf9eosciFg_/view?usp=sharing) atau melalui link berikut: 

https://drive.google.com/file/d/1KfOb3xuXrg5siGmJuOsSbXf9eosciFg_/view?usp=sharing

### Load Testing

Dilakukan load testing untuk model airplane dengan 4 test dengan number of thread 1000 users dengan ramp up period 100 seconds ke endpoint:
- Create airplane (http://2306165660-be.hafizmuh.site/api/airplanes/create)
- Get airplanes (http://2306165660-be.hafizmuh.site/api/airplanes/all?)
- Get airplane by id (http://2306165660-be.hafizmuh.site/api/airplanes/all?keyword=${airplaneId})
- Delete airplane (http://2306165660-be.hafizmuh.site/api/airplanes/${airplaneId}/delete)

**1. View Results Tree**
    ![Result tree](image.png)

**2. Summary Report**
    ![Summary Report](image-1.png)

    Secara keseluruhan, backend TravelAPAP_Flight menunjukkan performa yang sangat stabil dan reliabel karena mampu menangani total 4.000 request tanpa kegagalan sama sekali (Error 0.00%). Dari sisi latensi, Average response time total sebesar 321 ms masih tergolong cepat, di mana operasi yang bersifat write (Create airplane) secara wajar memakan waktu lebih lama (517 ms) dibandingkan operasi read atau delete (~254-258 ms), namun variasi waktunya sangat minim (dilihat dari Std. Dev. yang rendah di kisaran 12-28 ms), menandakan server merespons dengan konsisten alias tidak jittery. Perlu dicatat secara kritis bahwa angka Throughput yang sangat rapi di 10.0/sec per endpoint mengindikasikan test plan ini kemungkinan besar menggunakan Constant Throughput Timer, sehingga hasil ini baru membuktikan server kuat menahan beban terkendali tersebut, namun belum menunjukkan max capacity atau titik breaking point server yang sebenarnya.

**3. Assertion Results**
    ![Assertion Results](image-2.png)

**4. Graph Result**
    ![Graph result](image-3.png)

    Graph Result ini memvisualisasikan transisi server dari fase initial spike menuju steady state, terlihat jelas dari garis Average (biru) yang turun drastis di awal lalu mendatar, mengindikasikan bahwa setelah overhead inisialisasi selesai, performa menjadi sangat konsisten. Kestabilan ini divalidasi oleh garis Throughput (hijau) yang menanjak secara logaritmik lalu plateau (rata) di angka maksimal tanpa fluktuasi tajam, serta garis Deviation (merah) yang tetap rendah dan datar sejajar dengan Median (ungu), membuktikan bahwa server mampu menangani beban secara predictable dengan variasi response time yang sangat minim antar-request.