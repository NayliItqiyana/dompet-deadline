Nama: Nayli Itqiyana  
NPM: 250810701100025  
---

# Dompet Deadline

**Dompet Deadline** adalah aplikasi desktop berbasis Java yang dirancang untuk membantu pengguna mengelola keuangan pribadi sekaligus mengatur tugas dan deadline dalam satu aplikasi.

Aplikasi ini menyediakan fitur pencatatan pemasukan dan pengeluaran, pengelolaan kategori, tugas dan deadline, anggaran bulanan, statistik keuangan, serta dukungan tema Light dan Dark.

---

## Tampilan Dashboard

Dashboard menampilkan ringkasan kondisi keuangan dan informasi penting pengguna dalam satu halaman.

![Dashboard Dompet Deadline](docs/Dashboard.png)

---

## Fitur Utama

### 1. Dashboard
Menampilkan ringkasan informasi keuangan dan aktivitas pengguna sehingga kondisi keuangan dapat dipantau dengan lebih mudah.

### 2. Keuangan
Pengguna dapat mencatat dan mengelola transaksi pemasukan dan pengeluaran.

![Keuangan](docs/Keuangan.png)

### 3. Kategori
Pengguna dapat mengelola kategori transaksi untuk membantu mengelompokkan pemasukan dan pengeluaran.

![Kategori](docs/Kategori.png)

### 4. Tugas dan Deadline
Pengguna dapat membuat dan mengelola tugas beserta deadline untuk membantu mengatur pekerjaan dan aktivitas.

![Tugas](docs/Tugas.png)

### 5. Anggaran Bulanan
Pengguna dapat menentukan anggaran bulanan dan memantau penggunaan anggaran agar pengeluaran tetap terkontrol.

![Anggaran Bulanan](docs/Anggaran%20Bulanan.png)

### 6. Statistik
Aplikasi menyediakan tampilan grafik untuk membantu pengguna melihat kondisi dan perkembangan keuangan.

![Grafik Keuangan](docs/Grafik.png)

### 7. Light Mode dan Dark Mode
Aplikasi menyediakan pilihan tema Light dan Dark yang dapat disesuaikan dengan preferensi pengguna.

![Dark Mode](docs/Dark%20Mode.png)

---

## Fitur Bonus

Sebagai fitur bonus, aplikasi Dompet Deadline dilengkapi dengan **anggaran bulanan**, **statistik keuangan**, serta **dukungan tema Light dan Dark**.

Fitur anggaran bulanan membantu pengguna menetapkan dan memantau batas pengeluaran setiap bulan. Fitur statistik memberikan gambaran mengenai kondisi keuangan melalui grafik, sedangkan tema Light dan Dark memberikan pilihan tampilan yang dapat disesuaikan dengan preferensi pengguna.

---

## Struktur Project

```text
dompet-deadline/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── dompetdeadline/
│   │   │           ├── model/
│   │   │           ├── repository/
│   │   │           ├── service/
│   │   │           ├── util/
│   │   │           └── view/
│   │   └── resources/
│   └── test/
│       └── java/
│           └── com/
│               └── dompetdeadline/
├── docs/
│   ├── Dashboard.png
│   ├── Keuangan.png
│   ├── Kategori.png
│   ├── Tugas.png
│   ├── Anggaran Bulanan.png
│   ├── Grafik.png
│   ├── Dark Mode.png
│   └── transaksi-dompet-deadline.csv
├── pom.xml
├── LICENSE
├── README.md
└── .gitignore
```

---

## Teknologi yang Digunakan

- **Java**
- **Java Swing**
- **Maven**
- **SQLite**
- **FlatLaf**
- **JUnit**

---

## Cara Menjalankan Program

### Menjalankan dari Source Code

Pastikan Java dan Maven sudah terpasang pada komputer.

Masuk ke folder project:

```bash
cd dompet-deadline
```

Kemudian lakukan compile:

```bash
mvn clean compile
```

Untuk membuat file JAR:

```bash
mvn clean package
```

File JAR akan berada di folder:

```text
target/
```

### Menjalankan File JAR

Download file `dompet-deadline-1.0.0.jar` dari halaman **GitHub Releases**.

Kemudian buka terminal atau PowerShell pada folder tempat file JAR berada dan jalankan:

```bash
java -jar dompet-deadline-1.0.0.jar
```

Aplikasi Dompet Deadline kemudian akan terbuka dan siap digunakan.

---

## GitHub Release

Versi aplikasi yang siap digunakan tersedia pada GitHub Releases.

**Dompet Deadline v1.0.0**

File utama:

```text
dompet-deadline-1.0.0.jar
```

---

## Tentang Project

Dompet Deadline dibuat sebagai aplikasi desktop untuk menggabungkan pengelolaan keuangan dan tugas dalam satu sistem. Dengan adanya pencatatan transaksi, kategori, anggaran, statistik, serta pengelolaan deadline, pengguna dapat mengatur aktivitas dan keuangan secara lebih terorganisir.
