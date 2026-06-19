# Cloud AI Marketplace - Microservices Backend

**Identitas Developer:**

* **Nama:** Muhammad Raditya Pradana Ilhami
* **NIM:** 231511086
* **Kelas:** 3C

---

Proyek ini adalah implementasi sistem *backend* berbasis **Microservices Architecture** untuk platform *marketplace* komputasi *cloud*. Sistem ini memisahkan tanggung jawab pengelolaan produk dan pemrosesan pesanan ke dalam dua layanan mandiri yang saling berkomunikasi.

## 🏗️ Arsitektur Sistem

Aplikasi ini terdiri dari dua *microservices* utama:

1. **Catalog Service (Port 8081):** Bertanggung jawab penuh untuk mengelola master data produk (katalog). Memiliki *database* sendiri dan mengatur validasi ketersediaan stok.
2. **Order Service (Port 8082):** Bertanggung jawab untuk memproses transaksi pesanan. Layanan ini berkomunikasi dengan `catalog-service` secara sinkron (menggunakan HTTP Client) untuk mengecek dan memotong stok sebelum menyimpan pesanan ke *database*-nya sendiri.

### Tech Stack

* **Bahasa & Framework:** Java 17, Spring Boot 3.x
* **Database:** PostgreSQL (2 instance terpisah)
* **Infrastruktur & Deployment:** Docker, Docker Compose
* **Komunikasi Antar-Layanan:** Synchronous REST API (RestTemplate)

---

## 🚀 Cara Menjalankan Aplikasi (How to Run)

Proyek ini sudah dikonfigurasi penuh menggunakan **Docker Compose**, sehingga Anda tidak perlu menginstal Java, Maven, atau PostgreSQL secara manual di komputer lokal Anda.

### Prasyarat

* [Docker Desktop](https://www.docker.com/products/docker-desktop/) sudah terinstal dan berjalan (*Engine Running*).

### Langkah-langkah Eksekusi

1. **Buka terminal** dan arahkan ke direktori utama (*root*) proyek ini (folder tempat file `docker-compose.yml` berada).
2. Jalankan perintah berikut untuk mem-*build* dan menyalakan seluruh infrastruktur:

```bash
docker-compose up -d --build
```

Tunggu hingga proses download dan build selesai. Docker akan otomatis menyalakan 4 kontainer:

* `db-catalog` (PostgreSQL)
* `db-order` (PostgreSQL)
* `app-catalog` (Spring Boot)
* `app-order` (Spring Boot)

Untuk mematikan aplikasi, jalankan perintah:

```bash
docker-compose down
```

## 🔗 Daftar API Endpoint Utama

Setelah kontainer berjalan, Anda dapat melakukan pengujian menggunakan Postman pada endpoint berikut:

### 1. Catalog Service (`http://localhost:8081`)

| Method | Endpoint             | Deskripsi                                    |
| ------ | -------------------- | -------------------------------------------- |
| POST   | `/api/products`      | Menambahkan produk baru ke katalog.          |
| GET    | `/api/products`      | Mengambil semua daftar produk.               |
| GET    | `/api/products/{id}` | Mengambil detail satu produk berdasarkan ID. |
| PATCH    | `/api/products/{id}/stock` | Mengedit suatu stok produk berdasarkan ID. |
| PATCH    | `/api/products/{id}/status` | Mengubah status produk menjadi ACTIVE/INACTIVE berdasarkan ID. |

### 2. Order Service (`http://localhost:8082`)

| Method | Endpoint      | Deskripsi                                                    |
| ------ | ------------- | ------------------------------------------------------------ |
| POST   | `/api/orders` | Membuat pesanan baru (Otomatis memotong stok di Catalog).    |
| GET    | `/api/orders` | Mengambil seluruh riwayat pesanan beserta data snapshot-nya. |
| GET    | `/api/orders/{id}` | Mengambil detail pesanan berdasarkan ID. |
| PATCH  | `/api/orders/{id}/pay` | Mengubah status pesanan menjadi sudah dibayar. |
| PATCH  | `/api/orders/{id}/cancel` | Membatalkan pesanan berdasarkan ID. |

## 📝 Contoh Request Body

Beberapa endpoint berikut membutuhkan request body dalam format JSON:

### 1. Create Product

`POST /api/products`

```json
{
    "sku": "CLOUD-VM-001",
    "name": "Virtual Machine Basic",
    "region": "ap-southeast-1",
    "computePower": "2 vCPU, 4 GB RAM",
    "price": 250000,
    "stock": 10,
    "status": "ACTIVE"
}
```

### 2. Update Product Stock

`PATCH /api/products/{id}/stock`

```json
{
    "stock": 15
}
```

### 3. Update Product Status

`PATCH /api/products/{id}/status`

```json
{
    "status": "INACTIVE"
}
```

### 4. Create Order

`POST /api/orders`

```json
{
    "customerEmail": "customer@example.com",
    "items": [
        {
            "productId": 1,
            "quantity": 2
        },
        {
            "productId": 3,
            "quantity": 1
        }
    ]
}
```

## 🗄️ Akses Database Internal (Opsional)

Jika ingin melihat data secara visual menggunakan GUI (seperti DBeaver atau pgAdmin), gunakan konfigurasi koneksi berikut:

### Database Catalog

* **Host:** `localhost`
* **Port:** `5432`
* **Database Name:** `db_catalog`
* **Username:** `postgres`
* **Password:** `password`

### Database Order

* **Host:** `localhost`
* **Port:** `5433` (Port ini di-mapping khusus agar tidak bentrok)
* **Database Name:** `db_order`
* **Username:** `postgres`
* **Password:** `password`

## 🛡️ Penanganan Error (Error Handling)

Sistem ini mengimplementasikan `@RestControllerAdvice` sebagai penjaga keamanan global untuk memastikan respons API tetap seragam dan tidak membocorkan stack trace sistem. Jika terjadi validasi bisnis yang gagal (contoh: stok habis atau produk tidak ditemukan), sistem akan mengembalikan format JSON yang rapi:

```json
{
    "error": "Bad Request",
    "message": "Stok tidak mencukupi untuk memproses pesanan.",
    "timestamp": "2026-06-13T15:24:00.123"
}
```
