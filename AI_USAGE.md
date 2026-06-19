# AI_USAGE.md

Isi file ini jika menggunakan AI secara signifikan selama pengerjaan.

## Tool AI yang Digunakan

- Gemini

## Bagian yang Dibantu AI

- Membantu menjelaskan konsep dan cara kerja Data Transfer Object (DTO) serta perbedaannya dengan entity dalam arsitektur Spring Boot.
- Membantu memahami alur kerja dan implementasi notasi seperti @Transactional untuk menjaga konsistensi data, terutama saat menangani kegagalan di tengah proses penyimpanan.
- Membantu melakukan troubleshooting saat terjadi 500 Internal Server Error pada saat order-service memanggil catalog-service melalui HTTP Client.
- Membantu mencari akar masalah koneksi database saat menjalankan aplikasi di dalam Docker (masalah autentikasi password PostgreSQL).
- Membantu menyusun struktur awal dokumen README agar konsep dan pemahaman arsitektur microservices tersampaikan dengan baik.

## Prompt Penting yang Digunakan

> **Prompt 1:**
halo gemini, tolong jelaskan apa bedanya pake DTO dibandingkan dengan langsung return entity ke response. setau saya best practice nya pake DTO ya, itu cara kerjanya gimana kalo di spring boot?
>
> **Prompt 2:**
> kalo misalnya pesanan udah kesimpen di order service tapi tiba tiba service catalog mati pada saat update stok, itu cara rollback nya gimana ya?
>
> **Prompt 3:**
> ini kenapa pas hit post ke api orders selalu dapet error 500 ya? padahal catalog servis udah nyala di port sebelah. apa ada yang salah dari codingannya? kalo ada coba kasih tau dimana dan kira kira apa penyebabnya dan cara penganganannya
>
> **Prompt 5:**
> tolong buatkan draft readme.md untuk project ini. jelasin flow microservices catalog sama order pake bahasa indonesia yang gampang dipahami buat reviewer dan bisa menjelaskan alur keseluruhan serta cara penggunaan.

## Modifikasi yang Dilakukan Sendiri

- Menyesuaikan seluruh penamaan package, variabel, dan struktur folder agar sesuai dengan preferensi pribadi.
- Menulis ulang dan menyesuaikan Business Rules (seperti validasi stok tidak boleh negatif dan harga harus lebih dari 0) secara manual di Service Layer.
- Mengadaptasi pemahaman tentang DTO dengan membuat class-class request dan response secara spesifik sesuai kebutuhan relasi antar-service.
- Menyesuaikan konfigurasi port mapping dan environment variables pada docker-compose.yml agar tidak bentrok dengan aplikasi lokal.
- Mengubah isi pesan error pada Global Exception Handler agar sesuai dengan standar kriteria acceptance.

## Bagian yang Sudah Dipahami

- Saya memahami konsep komunikasi antar microservice secara sinkron menggunakan HTTP Client (RestTemplate).
- Saya memahami pemisahan tanggung jawab pada arsitektur 4-layer (Controller, Service, Repository, Entity/DTO).
- Saya mengerti alur kerja Docker dan Docker Compose untuk menyatukan database dan aplikasi di dalam kontainer yang terisolasi.
- Saya memahami pentingnya menyimpan Snapshot Data (seperti nama dan harga saat pesanan dibuat) pada tabel Order agar riwayat pesanan tidak berubah meskipun data katalog di-update.

## Bagian yang Masih Membingungkan

- Saya masih sedikit bingung mengenai pendekatan alternatif selain @Transactional untuk menangani Distributed Transaction pada skala yang jauh lebih besar.