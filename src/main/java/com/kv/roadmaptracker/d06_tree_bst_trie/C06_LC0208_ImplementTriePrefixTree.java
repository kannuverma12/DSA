package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Core 6 of 7

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * LeetCode 208 - Implement Trie (Prefix Tree)   [Medium]
 * Topics: Hash Table, String, Design, Trie
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/implement-trie-prefix-tree/)
 *   Implement a Trie with:
 *     insert(word)        - add a word
 *     search(word)        - true if the exact word was inserted
 *     startsWith(prefix)  - true if any inserted word starts with prefix
 *   Words and prefixes are lowercase English letters, length 1..2000; up to 3*10^4 calls.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "many words, questions about PREFIXES" = TRIE
 *   A trie is a tree where each edge is one letter. All words sharing a prefix share the path
 *   for it. Each operation walks at most L nodes (L = word length), independent of how many
 *   words are stored. A boolean 'end' marks nodes where a whole word stops.
 *
 * EDGE CASES
 *   - search("app") after insert("apple") -> false (path exists, but no end marker)
 *   - startsWith("app") -> true
 *   - inserting the same word twice is harmless
 *
 * TIPS
 *   - Node[26] arrays are fastest for lowercase letters; use HashMap<Character,Node> for big alphabets.
 *   - Trie powers: Word Search II (LC 212), autocomplete, Replace Words (LC 648),
 *     and max XOR of two numbers (LC 421) with a BINARY trie.
 */
public class C06_LC0208_ImplementTriePrefixTree {

    /** Approach 1 - hash sets of words and of all prefixes. insert O(L^2), queries O(L). */
    static class SetTrie {
        Set<String> words = new HashSet<>(), prefixes = new HashSet<>();
        void insert(String w) { words.add(w); for (int i = 1; i <= w.length(); i++) prefixes.add(w.substring(0, i)); }
        boolean search(String w) { return words.contains(w); }
        boolean startsWith(String p) { return prefixes.contains(p); }
    }

    /** Approach 2 - real trie with child arrays (optimal). Every operation O(L). */
    static class Trie {
        static class Node { 
            Node[] next = new Node[26]; 
            boolean end; 
        }
        private final Node root = new Node();

        void insert(String w) {
            Node c = root;
            for (int i = 0; i < w.length(); i++) {
                int k = w.charAt(i) - 'a';
                if (c.next[k] == null) 
                    c.next[k] = new Node();
                c = c.next[k];
            }
            c.end = true;
        }

        private Node walk(String s) {
            Node c = root;
            for (int i = 0; i < s.length() && c != null; i++) 
                c = c.next[s.charAt(i) - 'a'];
            return c;
        }

        boolean search(String w) { 
            Node n = walk(w); 
            return n != null && n.end; 
        }
        
        boolean startsWith(String p) { return walk(p) != null; }
    }

    public static void main(String[] args) {
        Trie t = new Trie();
        t.insert("apple");
        if (!t.search("apple") || t.search("app") || !t.startsWith("app")) throw new AssertionError("example");
        t.insert("app");
        if (!t.search("app")) throw new AssertionError("example 2");

        Random rnd = new Random(8);
        for (int round = 0; round < 200; round++) {
            Trie a = new Trie(); SetTrie b = new SetTrie();
            for (int op = 0; op < 60; op++) {
                String s = word(rnd);
                switch (rnd.nextInt(3)) {
                    case 0: a.insert(s); b.insert(s); break;
                    case 1: if (a.search(s) != b.search(s)) throw new AssertionError("search " + s); break;
                    default: if (a.startsWith(s) != b.startsWith(s)) throw new AssertionError("prefix " + s);
                }
            }
        }
        System.out.println("LC 208: all approaches passed");
    }

    static String word(Random rnd) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1 + rnd.nextInt(4); i > 0; i--) sb.append((char) ('a' + rnd.nextInt(3)));
        return sb.toString();
    }
}
