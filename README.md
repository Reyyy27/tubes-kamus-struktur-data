# 📘 KamusGimmick — AplikasiGUI Kamus Indonesia ⇄ Inggris (Java)

Kamus desktop berbasis **Java Swing** dengan penyimpanan data sederhana memakai **JSON**.
Tampilan awalnya bersih ala **halaman utama Google**: hanya judul dan kolom pencarian di tengah.
Saat kata dicari, halaman berubah menjadi tampilan hasil dan **efek gimmick muncul sebagai popup**
(dengan pewarnaan latar mengikuti tema), lalu hilang sendiri. Kata tertentu punya animasi khusus,
misalnya `kebakaran hutan` menampilkan api, asap, dan pohon terbakar.

Efek bisa ditutup dengan klik di mana saja, atau diputar lagi lewat tombol **Ulangi efek** di header hasil.

## ✨ Fitur

- Pencarian **dua arah**: Indonesia → Inggris **dan** Inggris → Indonesia (deteksi otomatis).
- Dataset JSON berisi 100+ entri: kata, terjemahan, jenis kata, definisi, dan contoh kalimat.
- **Autocomplete**: saran kata muncul saat mengetik (klik untuk langsung mencari).
- **Kata Acak** untuk eksplorasi dataset.
- Setiap pencarian sukses memicu popup animasi **konfeti**; kata istimewa memicu animasi tematik.
- Popup muncul beberapa detik lalu hilang sendiri, bisa ditutup dengan klik, atau diputar ulang.
- Pencarian gagal tetap ada gimmick: kaca pembesar goyah + saran kata terdekat.
- Pencarian toleran: kata kunci multi-kata dan pencocokan sebagian (contoh: `kebakaran` tetap
  menemukan `kebakaran hutan`).
- **Tanpa Maven / tanpa library eksternal** — cukup JDK.

## 🎬 Daftar gimmick

| Kata kunci | Animasi |
|---|---|
| `kebakaran hutan`, `api`, `bakar`, `asap`, `hutan`, `forest fire` | 🔥 Api menjalar, asap, pohon terbakar |
| `hujan`, `gerimis`, `badai`, `rain` | 🌧️ Awan, tetesan hujan, kilat |
| `gempa`, `gempa bumi`, `earthquake` | 🏚️ Bangunan berguncang, retakan, debu |
| `salju`, `es`, `dingin`, `snow` | ❄️ Kepingan salju jatuh |
| `matahari`, `cerah`, `panas`, `sun` | ☀️ Sinar matahari berputar + wajah tersenyum |
| `kucing`, `cat` | 🐱 Kucing memantul dan berkedip |
| `jantung`, `cinta`, `bahagia`, `heart` | ❤️ Jantung berdetak + hati melayang |
| `kopi`, `coffee` | ☕ Uap kopi mengepul |
| `bintang`, `bulan`, `malam`, `star` | ⭐ Langit malam + bintang jatuh |
| `telepon`, `telephone` | 📱 Layar panggilan masuk dalam rasio portrait ponsel |
| `sus`, `suspicious` | 🕵️ Menampilkan aset PNG `gimmick/sus.png` dengan latar transparan |
| kata lain yang ditemukan | 🎉 Konfeti "KATA DITEMUKAN!" |
| kata tidak ditemukan | 🔍 Kaca pembesar goyah + saran |

Scene telepon dan sus menampilkan aset PNG dari `src/main/resources/gimmick/telepon.png`
dan `src/main/resources/gimmick/sus.png`. Ganti PNG tersebut dengan gambar sendiri
(pertahankan nama dan lokasi), lalu jalankan `build.bat` / `build.sh` agar aset baru tersalin.
Overlay keduanya tidak memakai kartu putih; PNG dengan kanal alpha transparan membuat halaman
di belakangnya tetap terlihat.

## 📁 Struktur proyek

```
src/
└── main/
    ├── java/com/kamusgimmick/
    │   ├── Main.java                     # Entry point
    │   ├── data/
    │   │   ├── Json.java                 # Parser JSON minimal (no dependency)
    │   │   ├── RedBlackTree.java         # Red Black Tree generik (7 kompartemen node)
    │   │   └── KamusRepository.java      # Loader dataset + logika pencarian
    │   ├── gimmick/
    │   │   ├── GimmickScene.java         # Interface animasi
    │   │   ├── AbstractScene.java        # Helper animasi
    │   │   ├── GimmickRegistry.java      # Pemetaan kata kunci -> animasi
    │   │   └── scenes/*.java             # 10 scene animasi
    │   ├── model/
    │   │   ├── KamusEntry.java
    │   │   └── SearchResult.java
    │   └── ui/
    │       ├── MainFrame.java            # Jendela utama (mode home / hasil)
    │       ├── GimmickOverlay.java       # Popup animasi + pewarnaan latar
    │       └── ResultCard.java           # Kartu hasil terjemahan
    └── resources/dataset/kamus.json      # Dataset kamus + metadata gimmick
build.bat / run.bat                       # Build & jalankan di Windows
build.sh  / run.sh                        # Build & jalankan di Linux/Mac
```

### Struktur data yang dipakai

- **Red Black Tree** (`RedBlackTree`) untuk kamus dan pengelolaan gimmick. Setiap node
  memiliki tujuh kompartemen: `parent`, `isRed`, `key`, `value`, `left`, `right`, dan
  `gimmick` (kompartemen tambahan). Pencarian exact O(log n), autocomplete memakai
  traversal prefiks O(log n + k).
- **Pohon gimmick**: `GimmickRegistry` menyimpan aturan di `RedBlackTree<Rule>` dengan
  key berupa kata kunci/id gimmick dan kompartemen `gimmick` berisi id gimmick.
- **JSON** diparse oleh `Json.java` sendiri (object, array, string, number, boolean, null).

## ▶️ Cara menjalankan

Butuh **JDK 17 atau lebih baru** (sudah diuji di JDK 25). Tidak perlu Maven/Gradle.

### Windows
```bat
build.bat
run.bat
```

### Linux / Mac
```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

Atau manual:
```bash
mkdir -p out
find src/main/java -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
cp -r src/main/resources/* out/
java -cp out com.kamusgimmick.Main
```

## ➕ Menambah kata / gimmick

1. Tambah objek di array `"kamus"` pada `src/main/resources/dataset/kamus.json`:
   ```json
   {"indonesia": "pelangi", "inggris": "rainbow", "jenis": "noun",
    "definisi": "...,", "contoh": "...", "gimmick": "bintang"}
   ```
2. `gimmick` opsional. Isi dengan id gimmick yang ada di objek `"gimmick"`, atau kosongkan
   untuk animasi konfeti default.
3. Untuk gimmick benar-benar baru, buat kelas scene di `gimmick/scenes/` lalu daftarkan
   id dan kata kuncinya dengan `register("id", NamaScene::new, "kata", "word")` di
   `GimmickRegistry`.
4. Jalankan `build.bat` / `build.sh` lagi.

## 🛠 Troubleshooting

- **Teks tampak seperti tanda tanya / kotak:** pastikan file JSON disimpan UTF-8 dan compile
  memakai `-encoding UTF-8`.
- **`ClassNotFoundException`:** jalankan dari folder proyek agar `run.bat` menemukan folder `out`.
- **Java terlalu lama:** gunakan JDK 17+.
