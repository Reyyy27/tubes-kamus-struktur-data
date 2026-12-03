package com.kamusgimmick.gimmick;

import com.kamusgimmick.data.RedBlackTree;
import com.kamusgimmick.gimmick.scenes.DosenScene;
import com.kamusgimmick.gimmick.scenes.MobilListrikScene;
import com.kamusgimmick.gimmick.scenes.SusScene;
import com.kamusgimmick.gimmick.scenes.TeleponScene;
import com.kamusgimmick.model.KamusEntry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/**
 * Daftar aturan gimmick yang aktif.
 * Untuk menambah gimmick, ikuti langkah di README.md atau contoh di bawah:
 *
 *   1. Buat kelas scene (lihat ContohGimmick.java) yang mengimplementasikan GimmickScene.
 *   2. Daftarkan kata kuncinya di RULES:
 *
 *        static {
 *            RULES.add(new Rule(ContohGimmick::new, "contoh", "demo"));
 *        }
 *
 *   3. (Opsional) beri tag "gimmick": "id" pada entri di dataset/kamus.json.
 *   4. Jalankan build.bat / build.sh lagi.
 */
public final class GimmickRegistry {
    private static final class Rule {
        final List<String> keywords;
        final Supplier<GimmickScene> factory;

        Rule(Supplier<GimmickScene> factory, String... keywords) {
            this.factory = factory;
            this.keywords = Arrays.asList(keywords);
        }

        boolean matches(String haystack) {
            for (String keyword : keywords) {
                if (haystack.contains(keyword)) {
                    return true;
                }
            }
            return false;
        }
    }

    /** Daftar aturan gimmick yang aktif. */
    private static final List<Rule> RULES = new ArrayList<>();

    static {
        RULES.add(new Rule(MobilListrikScene::new, "mobil listrik", "electric car", "electric vehicle"));
        RULES.add(new Rule(DosenScene::new, "dosen", "pengajar", "lecturer", "teacher"));
        RULES.add(new Rule(TeleponScene::new, "telepon", "telephone"));
        RULES.add(new Rule(SusScene::new, "suspicious"));
    }

    private GimmickRegistry() { }

    /** Mengecek apakah sebuah kata atau frasa memiliki gimmick berdasarkan kata kunci registry. */
    public static boolean isGimmickWord(String text) {
        if (text == null || text.isBlank() || RULES.isEmpty()) {
            return false;
        }
        String haystack = " " + RedBlackTree.normalize(text) + " ";
        for (Rule rule : RULES) {
            if (rule.matches(haystack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mengembalikan scene yang cocok, atau null bila tidak ada gimmick terdaftar.
     * MainFrame hanya menampilkan popup bila hasilnya tidak null.
     */
    public static GimmickScene sceneFor(String query, KamusEntry entry) {
        if (entry == null || RULES.isEmpty()) {
            return null;
        }
        String haystack = " " + RedBlackTree.normalize(query) + " "
                + RedBlackTree.normalize(entry.indonesia()) + " "
                + RedBlackTree.normalize(entry.inggris()) + " "
                + RedBlackTree.normalize(entry.gimmick()) + " ";
        for (Rule rule : RULES) {
            if (rule.matches(haystack)) {
                return rule.factory.get();
            }
        }
        return null;
    }
}
