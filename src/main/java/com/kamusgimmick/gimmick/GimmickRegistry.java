package com.kamusgimmick.gimmick;

import com.kamusgimmick.data.RedBlackTree;
import com.kamusgimmick.gimmick.scenes.DosenScene;
import com.kamusgimmick.gimmick.scenes.MobilListrikScene;
import com.kamusgimmick.gimmick.scenes.SusScene;
import com.kamusgimmick.gimmick.scenes.TeleponScene;
import com.kamusgimmick.model.KamusEntry;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Pengelolaan gimmick memakai Red Black Tree, bukan daftar linear.
 *
 * Setiap kata kunci gimmick menjadi key pada pohon. Value-nya adalah Rule
 * (factory scene), sedangkan kompartemen gimmick pada node menyimpan id
 * gimmick tersebut. Pencarian aturan menjadi O(log n) per potongan teks.
 *
 * Untuk menambah gimmick:
 *
 *   1. Buat kelas scene (lihat ContohGimmick.java) yang mengimplementasikan GimmickScene.
 *   2. Daftarkan id dan kata kuncinya:
 *
 *        register("contoh", ContohGimmick::new, "contoh", "demo");
 *
 *   3. (Opsional) beri tag "gimmick": "id" pada entri di dataset/kamus.json.
 *   4. Jalankan build.bat / build.sh lagi.
 */
public final class GimmickRegistry {
    private static final class Rule {
        final String id;
        final Supplier<GimmickScene> factory;
        final int priority;

        Rule(String id, Supplier<GimmickScene> factory, int priority) {
            this.id = id;
            this.factory = factory;
            this.priority = priority;
        }
    }

    /** Pohon aturan gimmick: key = kata kunci/id, value = rule, gimmick = id. */
    private static final RedBlackTree<Rule> RULES = new RedBlackTree<>();
    private static int jumlahRule;
    private static int panjangKunciTerpanjang = 1;

    static {
        register("mobil-listrik", MobilListrikScene::new,
                "mobil listrik", "electric car", "electric vehicle");
        register("dosen", DosenScene::new, "dosen", "pengajar", "lecturer", "teacher");
        register("telepon", TeleponScene::new, "telepon", "telephone");
        register("suspicious", SusScene::new, "suspicious");
    }

    private GimmickRegistry() { }

    /**
     * Mendaftarkan satu gimmick. Id ikut dimasukkan ke pohon supaya tag
     * "gimmick" pada dataset bisa langsung ditemukan tanpa memindai seluruh aturan.
     */
    private static void register(String id, Supplier<GimmickScene> factory, String... keywords) {
        Rule rule = new Rule(id, factory, jumlahRule++);
        for (String keyword : keywords) {
            masukkan(rule, keyword);
        }
        masukkan(rule, id);
    }

    private static void masukkan(Rule rule, String key) {
        String normalized = normalisasiKunci(key);
        if (normalized.isBlank()) {
            return;
        }
        RULES.put(normalized, rule, rule.id);
        panjangKunciTerpanjang = Math.max(panjangKunciTerpanjang, normalized.length());
    }

    /**
     * Normalisasi kunci tanpa membuang spasi di awal/akhir, supaya kata kunci
     * seperti " sus " tetap hanya cocok sebagai kata utuh.
     */
    private static String normalisasiKunci(String key) {
        if (key == null) {
            return "";
        }
        return key.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /** Mengecek apakah sebuah kata atau frasa memiliki gimmick berdasarkan pohon registry. */
    public static boolean isGimmickWord(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        return cariRule(text) != null;
    }

    /**
     * Mengembalikan scene yang cocok, atau null bila tidak ada gimmick terdaftar.
     * MainFrame hanya menampilkan popup bila hasilnya tidak null.
     */
    public static GimmickScene sceneFor(String query, KamusEntry entry) {
        if (entry == null) {
            return null;
        }
        String haystack = RedBlackTree.normalize(query) + " "
                + RedBlackTree.normalize(entry.indonesia()) + " "
                + RedBlackTree.normalize(entry.inggris()) + " "
                + RedBlackTree.normalize(entry.gimmick());
        Rule rule = cariRule(haystack);
        return rule == null ? null : rule.factory.get();
    }

    /**
     * Mencari rule berprioritas tertinggi dengan memeriksa setiap potongan teks
     * (substring) ke dalam pohon. Hasilnya tetap mempertahankan perilaku lama:
     * aturan yang didaftarkan lebih dulu menang.
     */
    private static Rule cariRule(String teks) {
        String text = " " + RedBlackTree.normalize(teks) + " ";
        Rule best = null;
        int maxLength = Math.min(panjangKunciTerpanjang, text.length());

        for (int start = 0; start < text.length(); start++) {
            int limit = Math.min(maxLength, text.length() - start);
            for (int length = 1; length <= limit; length++) {
                Rule candidate = RULES.get(text.substring(start, start + length));
                if (candidate != null && (best == null || candidate.priority < best.priority)) {
                    best = candidate;
                }
            }
        }
        return best;
    }
}
