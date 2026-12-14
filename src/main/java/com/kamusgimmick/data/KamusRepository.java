package com.kamusgimmick.data;

import com.kamusgimmick.model.KamusEntry;
import com.kamusgimmick.model.SearchResult;
import com.kamusgimmick.util.Json;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Memuat dataset JSON dan menyediakan operasi pencarian kamus.
 * Struktur data utama: Red Black Tree (kunci = kata yang dinormalisasi).
 */
public final class KamusRepository {
    private static final String DATASET = "dataset/kamus.json";

    private final RedBlackTree<KamusEntry> byWord = new RedBlackTree<>();
    private final List<KamusEntry> entries = new ArrayList<>();
    private final Map<String, Map<String, Object>> gimmickInfo = new LinkedHashMap<>();
    private final Random random = new Random();
    private String judul = "Kamus Indonesia - Inggris";
    private String versi = "1.0";

    public KamusRepository() throws IOException {
        muat();
    }

    private void muat() throws IOException {
        String teks = bacaDataset();
        Map<String, Object> root = Json.object(Json.parse(teks));

        Map<String, Object> metadata = Json.object(root.get("metadata"));
        judul = Json.string(metadata.get("judul"), judul);
        versi = Json.string(metadata.get("versi"), versi);

        for (Object item : Json.array(root.get("kamus"))) {
            Map<String, Object> object = Json.object(item);
            KamusEntry entry = new KamusEntry(
                    Json.string(object.get("indonesia")),
                    Json.string(object.get("inggris")),
                    Json.string(object.get("jenis"), "kata"),
                    Json.string(object.get("definisi")),
                    Json.string(object.get("contoh")),
                    Json.string(object.get("gimmick"))
            );
            if (entry.indonesia().isEmpty() || entry.inggris().isEmpty()) {
                continue;
            }
            entries.add(entry);
            // Kompartemen gimmick ikut diisi di setiap node (Indonesia & Inggris).
            byWord.put(RedBlackTree.normalize(entry.indonesia()), entry, entry.gimmick());
            byWord.put(RedBlackTree.normalize(entry.inggris()), entry, entry.gimmick());
        }

        // Info gimmick sengaja kosong. Tempat ini dipakai jika nanti ingin
        // menyimpan metadata gimmick (lihat contoh di README.md / kamus.json).
        for (Map.Entry<String, Object> item : Json.object(root.get("gimmick")).entrySet()) {
            gimmickInfo.put(item.getKey(), Json.object(item.getValue()));
        }
    }

    private String bacaDataset() throws IOException {
        InputStream stream = KamusRepository.class.getResourceAsStream("/" + DATASET);
        if (stream != null) {
            try (InputStream in = stream) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        Path[] kandidat = {
                Paths.get("src", "main", "resources", DATASET),
                Paths.get("resources", DATASET),
                Paths.get(DATASET)
        };
        for (Path path : kandidat) {
            if (Files.exists(path)) {
                return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            }
        }
        throw new IOException("Dataset " + DATASET + " tidak ditemukan. "
                + "Pastikan folder resources sudah disalin saat build.");
    }

    public SearchResult search(String query) {
        String key = RedBlackTree.normalize(query);
        if (key.isEmpty()) {
            return SearchResult.notFound(new ArrayList<>());
        }

        // 1. Pencarian tepat pada Red Black Tree: O(log n)
        KamusEntry exact = byWord.get(key);
        if (exact != null) {
            return new SearchResult(true, exact, new ArrayList<>(),
                    new ArrayList<>(), direction(exact, key));
        }

        // 2. Pencarian sebagian / kata kunci (fallback)
        String[] tokens = key.split(" ");
        List<Scored> scored = new ArrayList<>();
        for (KamusEntry entry : byWord.values()) {
            String id = RedBlackTree.normalize(entry.indonesia());
            String en = RedBlackTree.normalize(entry.inggris());
            int score = 0;
            if (id.contains(key) || en.contains(key)) {
                score += 10;
            }
            for (String token : tokens) {
                if (id.contains(token) || en.contains(token)) {
                    score++;
                }
            }
            if (score > 0) {
                scored.add(new Scored(entry, score));
            }
        }
        scored.sort(Comparator
                .comparingInt(Scored::score).reversed()
                .thenComparingInt(s -> s.entry.indonesia().length() + s.entry.inggris().length()));

        List<String> suggestions = suggest(key, 8);
        if (suggestions.isEmpty() && tokens.length > 1) {
            suggestions = suggest(tokens[tokens.length - 1], 8);
        }

        if (scored.isEmpty()) {
            return SearchResult.notFound(suggestions);
        }

        KamusEntry primary = scored.get(0).entry;
        List<KamusEntry> alternatives = new ArrayList<>();
        for (int i = 1; i < scored.size() && alternatives.size() < 6; i++) {
            alternatives.add(scored.get(i).entry);
        }
        return new SearchResult(true, primary, alternatives, suggestions, direction(primary, key));
    }

    private String direction(KamusEntry entry, String key) {
        String id = RedBlackTree.normalize(entry.indonesia());
        String en = RedBlackTree.normalize(entry.inggris());
        if (id.contains(key) || (!en.contains(key) && id.startsWith(key.split(" ")[0]))) {
            return "Indonesia  →  Inggris";
        }
        return "Inggris  →  Indonesia";
    }

    /** Autocomplete dari Red Black Tree (tanpa Trie). */
    public List<String> suggest(String prefix, int limit) {
        List<String> keys = byWord.keysWithPrefix(RedBlackTree.normalize(prefix), limit * 2);
        List<String> result = new ArrayList<>();
        for (String key : keys) {
            KamusEntry entry = byWord.get(key);
            if (entry == null) {
                continue;
            }
            String display = RedBlackTree.normalize(entry.indonesia()).equals(key)
                    ? entry.indonesia() : entry.inggris();
            if (!result.contains(display)) {
                result.add(display);
            }
            if (result.size() >= limit) {
                break;
            }
        }
        return result;
    }

    public KamusEntry randomEntry() {
        return entries.isEmpty() ? null : entries.get(random.nextInt(entries.size()));
    }

    public Map<String, Object> gimmickInfo(String id) {
        return gimmickInfo.getOrDefault(id, new LinkedHashMap<>());
    }

    public String judul() { return judul; }
    public String versi() { return versi; }
    public int jumlahEnt() { return entries.size(); }
    public int tinggiPohon() { return byWord.height(); }
    public int jumlahNode() { return byWord.size(); }

    private static final class Scored {
        final KamusEntry entry;
        final int score;

        Scored(KamusEntry entry, int score) {
            this.entry = entry;
            this.score = score;
        }

        int score() { return score; }
    }
}
