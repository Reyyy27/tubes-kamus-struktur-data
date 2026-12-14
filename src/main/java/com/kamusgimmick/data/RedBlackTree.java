package com.kamusgimmick.data;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/**
 * Red Black Tree (BST berwarna) generik untuk kamus dan pengelolaan gimmick.
 *
 * Node mengikuti materi "Hashmap" dengan enam kompartemen:
 * parent, isRed, key, value, left, right.
 * Ditambah satu kompartemen baru: gimmick.
 *
 * - Pencarian tepat: O(log n)
 * - Pencarian prefiks (autocomplete): O(log n + k) dengan traversal in-order
 *
 * Properti yang dijaga:
 * 1. Setiap node berwarna merah atau hitam.
 * 2. Root selalu hitam.
 * 3. Daun null dianggap hitam.
 * 4. Anak dari node merah pasti hitam (tidak ada dua merah berurutan).
 * 5. Jumlah node hitam dari root ke setiap daun sama.
 */
public final class RedBlackTree<V> {
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    /**
     * Satu node pohon dengan tujuh kompartemen:
     * parent, isRed, key, value, left, right, dan gimmick.
     */
    private static final class Node<V> {
        Node<V> parent;    // kompartemen 1: parent
        boolean isRed;     // kompartemen 2: isRed
        final String key;  // kompartemen 3: key
        V value;           // kompartemen 4: value
        Node<V> left;      // kompartemen 5: left
        Node<V> right;     // kompartemen 6: right
        String gimmick;    // kompartemen 7: gimmick (tambahan)

        Node(String key, V value, String gimmick) {
            this.key = key;
            this.value = value;
            this.gimmick = gimmick;
            this.isRed = RED;
        }
    }

    private Node<V> root;
    private int size;

    public void put(String key, V value) {
        put(key, value, null);
    }

    public void put(String key, V value, String gimmick) {
        if (key == null || value == null) {
            return;
        }
        root = insert(root, key, value, gimmick);
        root.parent = null;
        root.isRed = BLACK;
    }

    private Node<V> insert(Node<V> node, String key, V value, String gimmick) {
        if (node == null) {
            size++;
            return new Node<>(key, value, gimmick);
        }

        int compare = key.compareTo(node.key);
        if (compare < 0) {
            node.left = insert(node.left, key, value, gimmick);
            node.left.parent = node;
        } else if (compare > 0) {
            node.right = insert(node.right, key, value, gimmick);
            node.right.parent = node;
        } else {
            node.value = value; // kunci sama -> timpa nilai dan gimmick-nya
            node.gimmick = gimmick;
            return node;
        }

        // Perbaikan warna dan rotasi setelah penyisipan.
        if (isRed(node.right) && !isRed(node.left)) {
            node = rotateLeft(node);
        }
        if (isRed(node.left) && isRed(node.left.left)) {
            node = rotateRight(node);
        }
        if (isRed(node.left) && isRed(node.right)) {
            flipColors(node);
        }
        return node;
    }

    public V get(String key) {
        Node<V> node = find(key);
        return node == null ? null : node.value;
    }

    /** Mengambil nilai kompartemen gimmick pada node dengan kunci tertentu. */
    public String gimmickOf(String key) {
        Node<V> node = find(key);
        return node == null ? null : node.gimmick;
    }

    public boolean contains(String key) {
        return find(key) != null;
    }

    private Node<V> find(String key) {
        if (key == null) {
            return null;
        }
        Node<V> current = root;
        while (current != null) {
            int compare = key.compareTo(current.key);
            if (compare < 0) {
                current = current.left;
            } else if (compare > 0) {
                current = current.right;
            } else {
                return current;
            }
        }
        return null;
    }

    public int size() {
        return size;
    }

    /** Semua nilai dalam urutan kunci terurut (in-order). */
    public Collection<V> values() {
        List<V> result = new ArrayList<>(size);
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node<V> node, List<V> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.add(node.value);
        inOrder(node.right, result);
    }

    /**
     * Mengembalikan kunci pertama (maksimal 'limit') yang diawali 'prefix',
     * dalam urutan terurut. Dipakai untuk autocomplete tanpa Trie.
     */
    public List<String> keysWithPrefix(String prefix, int limit) {
        List<String> result = new ArrayList<>();
        if (prefix == null || limit <= 0) {
            return result;
        }

        Deque<Node<V>> stack = new ArrayDeque<>();
        Node<V> current = root;
        while (current != null) {
            if (current.key.compareTo(prefix) >= 0) {
                stack.push(current);
                current = current.left;
            } else {
                current = current.right;
            }
        }

        while (!stack.isEmpty() && result.size() < limit) {
            Node<V> node = stack.pop();
            if (!node.key.startsWith(prefix)) {
                break;
            }
            result.add(node.key);

            current = node.right;
            while (current != null) {
                stack.push(current);
                current = current.left;
            }
        }
        return result;
    }

    public int height() {
        return height(root);
    }

    private int height(Node<V> node) {
        return node == null ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }

    private boolean isRed(Node<V> node) {
        return node != null && node.isRed == RED;
    }

    private Node<V> rotateLeft(Node<V> node) {
        Node<V> x = node.right;
        node.right = x.left;
        if (x.left != null) {
            x.left.parent = node;
        }
        x.parent = node.parent;
        x.left = node;
        node.parent = x;
        x.isRed = node.isRed;
        node.isRed = RED;
        return x;
    }

    private Node<V> rotateRight(Node<V> node) {
        Node<V> x = node.left;
        node.left = x.right;
        if (x.right != null) {
            x.right.parent = node;
        }
        x.parent = node.parent;
        x.right = node;
        node.parent = x;
        x.isRed = node.isRed;
        node.isRed = RED;
        return x;
    }

    private void flipColors(Node<V> node) {
        node.isRed = !node.isRed;
        if (node.left != null) {
            node.left.isRed = !node.left.isRed;
        }
        if (node.right != null) {
            node.right.isRed = !node.right.isRed;
        }
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
