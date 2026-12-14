# 🎬 Alur Memasukkan Gimmick ke Platform Kamus

Dokumen ini menjelaskan cara **menambahkan gimmick baru** ke platform. Gimmick didaftarkan secara
*hard code* di kode Java, jadi setiap penambahan perlu build ulang.

---

## 1. Cara kerja singkat

Gimmick muncul sebagai popup animasi ketika pengguna mencari kata tertentu. Alurnya:

```
Pengguna ketik kata  →  MainFrame.search()
                              │
                              ▼
                   repo.search(query)  ── tidak ditemukan ──►  tanpa gimmick
                              │ ditemukan
                              ▼
          GimmickRegistry.sceneFor(query, entry)
                              │
        cari potongan teks di RULES (Red Black Tree)
                              │
              ┌───────────────┴───────────────┐
         ada yang cocok                  tidak ada yang cocok
              │                                │
   factory.get() → GimmickScene             return null
              │                                │
   overlay.show(scene)                  hasil tampil biasa
   (popup tampil ±10 detik, lalu fade out)
              │
   (opsional) konstruktor scene memanggil
   SoundPlayer.playSound("file.wav") → suara ikut berbunyi
```

Hal penting dari alur di atas:

1. **Gimmick hanya dicek jika kata ditemukan di kamus.** Kata yang tidak ada di `kamus.json`
   tidak akan memicu gimmick, seberapa pun cocok kata kuncinya.
2. **Pencocokan memakai `contains` (substring)** terhadap gabungan teks berikut, semuanya sudah
   dinormalisasi (huruf kecil, spasi dirapikan):
   - kata yang diketik pengguna (`query`)
   - `indonesia` pada entri hasil
   - `inggris` pada entri hasil
   - `gimmick` (tag id) pada entri hasil
3. **Aturan pertama yang cocok yang menang.** Urutan di `RULES` menentukan prioritas.
4. **Scene dibuat baru setiap kali gimmick tampil**, baik saat pencarian maupun saat tombol
   **Ulangi efek** ditekan (`factory.get()` dipanggil lagi). Karena itu, apa pun yang ada di
   konstruktor scene (misalnya suara) ikut dijalankan ulang setiap kali.

---

## 2. Komponen yang terlibat

| File | Peran |
|---|---|
| `gimmick/GimmickScene.java` | Interface animasi: `label()`, `emoji()`, `reset()`, `tick()`, `draw()` |
| `gimmick/AbstractScene.java` | Kelas dasar (hitung `frame`, ukuran `w`/`h`, helper `rnd`, `alpha`, `background`) |
| `gimmick/scenes/*.java` | Satu kelas per gimmick |
| `gimmick/GimmickRegistry.java` | **Pintu masuk gimmick**: `RULES` berupa Red Black Tree (kata kunci/id → rule scene) |
| `SoundPlayer.java` | Memutar file suara dari `resources/sounds/` (dipakai scene yang punya efek suara) |
| `ui/GimmickOverlay.java` | Menampilkan popup, timer animasi, fade, dan warna latar (tint) |
| `resources/gimmick/*.png` | Aset gambar untuk gimmick bertipe gambar |
| `resources/sounds/*.wav` | Aset suara untuk gimmick yang punya audio |
| `resources/dataset/kamus.json` | Dataset kata, boleh diberi tag `"gimmick"` |

---

## 3. Langkah menambah gimmick baru

Contoh yang dipakai: gimmick **"Kopi"** dengan kata kunci `kopi` dan `coffee`.

### Langkah 1 — Pastikan kata ada di kamus

Buka `src/main/resources/dataset/kamus.json` dan cek apakah kata sudah ada di array `"kamus"`.
Kalau belum, tambahkan (ingat: tanpa entri, gimmick tidak akan pernah dicek):

```json
{"indonesia": "kopi", "inggris": "coffee", "jenis": "noun",
 "definisi": "Minuman dari biji kopi yang disangrai.", "contoh": "Ia minum kopi tiap pagi."}
```

### Langkah 2 — Siapkan aset (hanya untuk gimmick bergambar)

Taruh PNG di:

```
src/main/resources/gimmick/kopi.png
```

- Pakai PNG dengan **kanal alpha** bila ingin latar transparan.
- Gunakan nama file tanpa spasi (contoh lama `mobil listrik.png` memakai spasi dan masih jalan,
  tetapi lebih rawan salah ketik di path resource).
- Path di kode selalu diawali `/gimmick/...` (relatif ke folder `resources`).

Lewati langkah ini jika gimmick digambar murni lewat kode (bintang, partikel, dsb.).

**Jika gimmick punya suara**, taruh file audio di:

```
src/main/resources/sounds/kopi.wav
```

- Format yang didukung adalah yang dibaca `javax.sound.sampled`: **WAV** (paling aman), AU, AIFF.
  **MP3 dan OGG tidak didukung** tanpa library tambahan.
- Cukup nama file saja yang dikirim ke `SoundPlayer`; foldernya otomatis `/sounds/`.
- Suara dipotong otomatis setelah **10 detik** (sesuai lama popup), jadi file yang lebih panjang
  tidak akan terdengar sampai habis. Pakai file yang ukurannya wajar (contoh yang sudah ada
  `bus-honk-meme.wav` sekitar 4 MB).

### Langkah 3 — Buat kelas scene

Buat file `src/main/java/com/kamusgimmick/gimmick/scenes/KopiScene.java`.
Pilih salah satu template di bawah.

**Template A — gimmick gambar (overlay transparan)**, mengikuti `DosenScene` / `SusScene`:

```java
package com.kamusgimmick.gimmick.scenes;

import com.kamusgimmick.gimmick.AbstractScene;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/** Menampilkan aset gimmick kopi. */
public final class KopiScene extends AbstractScene {
    private static final String IMAGE_RESOURCE = "/gimmick/kopi.png";
    private static final BufferedImage IMAGE = loadImage();

    @Override public String label() { return "Kopi"; }
    @Override public String emoji() { return "☕"; }
    @Override public boolean transparentOverlay() { return true; }

    @Override
    public void draw(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        double scale = Math.min((width * 0.95) / IMAGE.getWidth(),
                (height * 0.95) / IMAGE.getHeight());
        int imageWidth = (int) (IMAGE.getWidth() * scale);
        int imageHeight = (int) (IMAGE.getHeight() * scale);
        g.drawImage(IMAGE, (width - imageWidth) / 2, (height - imageHeight) / 2,
                imageWidth, imageHeight, null);
    }

    private static BufferedImage loadImage() {
        try (InputStream input = KopiScene.class.getResourceAsStream(IMAGE_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("Aset gambar tidak ditemukan: " + IMAGE_RESOURCE);
            }
            BufferedImage image = ImageIO.read(input);
            if (image == null) {
                throw new IllegalStateException("Aset bukan gambar yang didukung: " + IMAGE_RESOURCE);
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca aset gambar: " + IMAGE_RESOURCE, e);
        }
    }
}
```

**Menambahkan suara ke Template A.** Panggil `SoundPlayer` di konstruktor scene
(seperti `MobilListrikScene`), lalu tambahkan import-nya:

```java
import com.kamusgimmick.SoundPlayer;

public final class KopiScene extends AbstractScene {
    // ... konstanta dan loadImage() seperti di atas ...

    public KopiScene() {
        SoundPlayer.playSound("kopi.wav");
    }

    // ... label(), emoji(), draw() seperti di atas ...
}
```

Perilaku suara yang perlu diketahui:

- Suara berbunyi **saat scene dibuat**, bukan saat `draw()` pertama. Jadi buat scene hanya ketika
  memang akan ditampilkan.
- Menekan **Ulangi efek** membuat scene baru, sehingga suara diputar lagi. Menutup popup dengan
  klik **tidak menghentikan suara**; suara berjalan sampai selesai atau sampai batas 10 detik.
- Jika file suara tidak ditemukan, aplikasi **tidak crash**. Hanya muncul pesan
  `File suara tidak ditemukan: ...` di konsol dan gimmick tetap tampil tanpa suara
  (berbeda dengan gambar: aset PNG yang hilang melempar error).

**Template B — gimmick animasi kode (di dalam kartu)**, mengikuti `ContohGimmick`:

```java
public final class KopiScene extends AbstractScene {
    @Override public String label() { return "Kopi"; }
    @Override public String emoji() { return "☕"; }

    @Override
    public void draw(Graphics2D g, int width, int height) {
        background(g, new Color(0xFEF3C7), new Color(0xFDE68A));
        // gambar apa saja di sini; pakai variabel `frame` untuk animasi
    }
}
```

Catatan membuat scene:

- `transparentOverlay()` bernilai `true` → gambar tampil langsung di atas halaman, tanpa kartu putih.
  Bernilai `false` (default) → gambar tampil di dalam kartu berheader "efek khusus".
- `draw(g, width, height)` menerima ukuran area gambar yang sudah benar. Gambar relatif ke
  ukuran itu supaya tetap rapi saat jendela diubah ukurannya.
- Jika perlu bergerak, ubah state di `onTick()` (dipanggil ±30 kali per detik). Atur `fps()` hanya
  bila perlu.
- Siapkan state awal di `onReset()`; method ini dipanggil tiap gimmick ditampilkan atau diulang.

### Langkah 4 — Daftarkan di `GimmickRegistry`

Buka `gimmick/GimmickRegistry.java`:

1. Tambahkan import:

   ```java
   import com.kamusgimmick.gimmick.scenes.KopiScene;
   ```

2. Tambahkan satu baris di blok `static { ... }`:

   ```java
   static {
       register("mobil-listrik", MobilListrikScene::new,
               "mobil listrik", "electric car", "electric vehicle");
       register("dosen", DosenScene::new, "dosen", "pengajar", "lecturer", "teacher");
       register("telepon", TeleponScene::new, "telepon", "telephone");
       register("suspicious", SusScene::new, "suspicious");
       register("kopi", KopiScene::new, "kopi", "coffee");   // ← baris baru
   }
   ```

Argumen pertama adalah **id gimmick** (dipakai untuk tag `"gimmick"` di JSON), argumen
kedua adalah *factory* (`NamaScene::new`), sisanya adalah kata kunci. Setiap kata kunci
dan id dimasukkan sebagai key ke Red Black Tree `RULES`; kompartemen `gimmick` pada node
menyimpan id tersebut. Urutan `register(...)` tetap menentukan prioritas.

**Aturan penulisan kata kunci:**

- Tulis dengan **huruf kecil semua** (teks pembanding sudah di-lowercase).
- Karena pencocokan adalah *substring*, kata pendek bisa nyasar. `"sus"` akan ikut memicu
  `business`, `census`, dst. Untuk mencocokkan kata utuh, beri spasi di kedua sisi:
  `" sus "` (teks pembanding sudah dibungkus spasi di awal dan akhir).
- Tambahkan padanan Indonesia **dan** Inggris karena pencarian berjalan dua arah.
- Jika dua gimmick berbagi kata yang mirip, taruh yang **lebih spesifik di atas**
  (contoh: `"mobil listrik"` harus lebih dulu daripada gimmick umum yang memakai `"mobil"`).

### Langkah 5 — (Opsional) Beri tag pada entri kamus

Tag `"gimmick"` pada entri ikut masuk ke teks pembanding dan menjadi label badge di kartu hasil.
Berguna bila kata kunci tidak muncul di kata Indonesia/Inggrisnya sendiri:

```json
{"indonesia": "espresso", "inggris": "espresso", "jenis": "noun",
 "definisi": "...", "contoh": "...", "gimmick": "kopi"}
```

Dengan tag di atas dan kata kunci `"kopi"` di `RULES`, mengetik `espresso` ikut memicu gimmick kopi.

### Langkah 6 — (Opsional) Warna latar untuk scene bertipe kartu

Hanya berlaku untuk `transparentOverlay() == false`. Di `ui/GimmickOverlay.java`, method
`tintFor(...)`, tambahkan satu baris:

```java
if (name.equals("KopiScene")) return new Color(0x92400E);
```

Tanpa baris ini, pewarnaan latar memakai biru default (`0x2563EB`). Scene transparan tidak memakai tint.

### Langkah 7 — (Opsional) Tambahkan chip di halaman awal

Di `ui/MainFrame.java`, ubah array kata pada bagian "Coba kata yang punya gimmick":

```java
for (String word : new String[]{"mobil listrik", "dosen", "telepon", "mencurigakan", "kopi"}) {
```

### Langkah 8 — Build dan uji

```bash
# Linux / Mac
./build.sh && ./run.sh

# Windows
build.bat
run.bat
```

---

> **Catatan tampilan.** Halaman utama sekarang memakai latar gradasi gelap (biru tua → ungu).
> Scene bertipe kartu tetap tampil di kartu putih, dan scene transparan tampil langsung di atas
> latar gelap. Jika PNG kamu berwarna gelap atau memakai teks hitam, cek keterbacaannya di latar
> gelap.

## 4. Checklist sebelum commit

- [ ] Kata ada di `kamus.json` (kalau tidak, gimmick tidak akan pernah muncul).
- [ ] Aset PNG ada di `src/main/resources/gimmick/` dan path di kode sama persis (huruf besar/kecil berpengaruh).
- [ ] (Jika bersuara) file WAV ada di `src/main/resources/sounds/` dan nama di `playSound(...)` sama persis.
- [ ] Kelas scene dibuat di `gimmick/scenes/`.
- [ ] `import` dan `register(...)` sudah ada di `GimmickRegistry`.
- [ ] Kata kunci huruf kecil, ada padanan Indonesia dan Inggris, dan tidak terlalu pendek.
- [ ] Urutan di `RULES` sudah benar (spesifik di atas, umum di bawah).
- [ ] Sudah build ulang dan dicoba dengan mengetik kata Indonesia **dan** Inggrisnya.
- [ ] Tombol **Ulangi efek** berfungsi, popup hilang sendiri atau saat diklik.
- [ ] (Jika bersuara) suara terdengar saat pencarian dan saat **Ulangi efek**, dan tidak terlalu keras atau panjang.
- [ ] Mengetik kata biasa (tanpa gimmick) tidak memunculkan popup.

---

## 5. Masalah umum

| Gejala | Penyebab yang umum |
|---|---|
| Gimmick tidak muncul sama sekali | Kata belum ada di `kamus.json`, atau kata kunci tidak huruf kecil, atau lupa `register(...)` |
| Gimmick yang salah yang muncul | Ada aturan lain di atasnya yang kata kuncinya ikut cocok (substring). Pindahkan urutan atau perketat kata kunci |
| Gimmick muncul di kata yang tidak terkait | Kata kunci terlalu pendek. Gunakan spasi pembatas, mis. `" sus "` |
| Error `Aset gambar tidak ditemukan` | Nama/path PNG salah, atau lupa build ulang (build menyalin `resources` ke `out/`) |
| Gambar baru tidak berubah | PNG lama masih ada di `out/`. Jalankan `build.sh` / `build.bat` lagi |
| Gimmick tampil tetapi tidak ada suara | Nama file di `playSound(...)` salah, file bukan WAV/AU/AIFF, atau belum build ulang. Cek konsol untuk pesan `File suara tidak ditemukan` |
| Suara masih bunyi setelah popup ditutup | Memang begitu: `SoundPlayer` tidak dihentikan saat `dismiss()`; berhenti sendiri setelah selesai atau 10 detik |
| Suara bunyi dua kali / bertumpuk | Pencarian atau **Ulangi efek** dipicu berulang; tiap scene baru memutar suara sendiri |
| Popup tampil tetapi kosong | `draw()` memakai ukuran tetap, bukan `width`/`height` yang diberikan |
| Warna latar selalu biru | Belum menambah baris di `tintFor(...)` (Langkah 6), atau scene bertipe transparan |

---

## 6. Ringkasan satu baris

> Pastikan kata ada di `kamus.json` → buat `XxxScene` di `gimmick/scenes/` → daftarkan
> `register("id", XxxScene::new, "kata", "word")` di `GimmickRegistry` → build ulang.
