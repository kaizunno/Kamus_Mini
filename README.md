```text
Naysha Nabila Arrofik Putri - 297
Muhammad Dimas Lazuardi -299
```

# Kamus Mini Inggris-Indonesia

Kamus Mini Inggris-Indonesia adalah aplikasi sederhana yang menerapkan hashmap untuk menerjemahkan kosakata, dengan kata inputan yang ingin diterjemahkan sebagai "key" dan kata terjemahan nya sebagai "value" yang akan menjadi output nya.
dengan tampilan ui yang terinspirasi dari livery helm pembalap formula 1 bernama "george russell" sebagai referensi (pengembangan ui dibantu oleh AI)



## Tujuan

* Menerapkan `java.util.HashMap<String, String>` untuk pencarian kata cepat (rata-rata O(1)).
* Melatih pembuatan *custom exception* dan penanganannya.
* Membangun GUI dengan Java Swing.


## Penerapan HashMap

Aplikasi menggunakan dua buah HashMap. Pada arah Inggris ke Indonesia, key berisi kata bahasa Inggris dan value berisi artinya dalam bahasa Indonesia. Pada arah Indonesia ke Inggris, key berisi kata bahasa Indonesia dan value berisi padanannya dalam bahasa Inggris. Dengan dua map terpisah, pencarian di kedua arah sama-sama cepat tanpa perlu menelusuri seluruh data.

Data kosakata disimpan sebagai daftar pasangan kata di kelas KamusData, berisi 155 pasangan yang beragam, mulai dari alam, hewan, anggota keluarga, kata kerja, kata sifat, warna, makanan, hingga benda sehari-hari. Dari daftar itulah kedua HashMap dibentuk, dan setiap kata dipastikan unik agar tidak ada entri yang tertimpa. Saat objek KamusMini dibuat, jumlah entri diperiksa dan harus minimal 100. Jika tidak terpenuhi, program akan menghentikan proses dengan pesan kesalahan.


## Struktur Proyek
``` text
KamusMini/
├── src
│   ├── KosaKataTidakDitemukanException.java  # custom exception
│   ├── KamusData.java                        # data kosakata \\\\\\\\\\\\\\\& pembuat HashMap
│   ├── KamusMini.java                        # logika terjemahan
│   └── KamusGUI.java                         # antarmuka Swing + main()
├── screenshots/                              # tangkapan layar
└── README.md
```


## Fitur Utama

* Pilihan arah terjemahan (`JComboBox`) di baris bawah.
* Kolom input dengan dukungan tombol **Enter**.
* Tombol **Terjemahkan** di samping pilihan arah.
* Area hasil non-editable yang menampilkan terjemahan atau pesan kesalahan.


## Screenshots

inggris -> Indonesia:

[Screenshot output (Inggris -> Indonesia)](screenshots/eng-ind.png)

Indonesia -> inggris:

[Screenshot output (Indonesia -> inggris)](screenshots/ind-eng.png)

data tidak ditemukan (exception):

[Screenshot output tidak ditemukan (exception)](screenshots/notFound.png)

