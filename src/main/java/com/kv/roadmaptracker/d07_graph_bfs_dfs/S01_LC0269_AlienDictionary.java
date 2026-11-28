package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Stretch 1 of 1

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * Q117 | LeetCode 269 - Alien Dictionary   [Hard]   (premium problem)
 * Topics: Array, String, DFS, BFS, Graph, Topological Sort
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 269 - Alien Dictionary)
 *   https://leetcode.com/problems/alien-dictionary/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   `words` are sorted lexicographically by the rules of an unknown alphabet. Return a string of the unique
 *   letters in a valid order of that alphabet; return "" if the input is inconsistent (cycle, or a word
 *   followed by its own proper prefix). Any valid order is accepted.
 *   ["wrt","wrf","er","ett","rftt"] -> "wertf"      ["z","x","z"] -> ""      ["abc","ab"] -> ""
 *
 * STEP 1: RECOGNISE THE PATTERN  -- infer edges, then TOPOLOGICAL SORT
 *   (1) NODES = every letter that appears in any word (letters with no constraint must still be output).
 *   (2) EDGES: compare each ADJACENT pair of words; the first position where they differ gives ONE edge
 *       a -> b (a precedes b). Later positions say nothing. Non-adjacent pairs add no new information.
 *   (3) If the earlier word is longer and the later is its prefix ("abc" before "ab") the input is invalid.
 *   (4) Topologically sort the letters (Kahn BFS or DFS with colours); a cycle => "".
 *
 * STEP 2: EDGE CASES
 *   - a single word (any order of its letters) ; identical adjacent words (no edge)
 *   - duplicate edges (use a Set so indegree counts each edge once)
 *   - letters with no relation at all (still appear in the output)
 *   - the prefix trap and cycles ("z","x","z") -> ""
 */
public class S01_LC0269_AlienDictionary {

    // Builds nodes + edges; returns null if the input is invalid because of the prefix rule.
    private static Map<Character, Set<Character>> buildGraph(String[] words) {
        Map<Character, Set<Character>> g = new HashMap<>();
        for (String w : words) for (char c : w.toCharArray()) g.putIfAbsent(c, new HashSet<>());
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            if (a.length() > b.length() && a.startsWith(b)) return null;              // "abc" before "ab" is impossible
            for (int j = 0; j < Math.min(a.length(), b.length()); j++)
                if (a.charAt(j) != b.charAt(j)) { g.get(a.charAt(j)).add(b.charAt(j)); break; }
        }
        return g;
    }

    // APPROACH 1: Kahn's algorithm (BFS on indegrees).
    // Time O(C + total chars) (C = distinct letters)   Space O(C + edges)
    static String kahn(String[] words) {
        Map<Character, Set<Character>> g = buildGraph(words);
        if (g == null) return "";
        Map<Character, Integer> indeg = new HashMap<>();
        for (char c : g.keySet()) indeg.put(c, 0);
        for (Set<Character> outs : g.values()) for (char v : outs) indeg.merge(v, 1, Integer::sum);
        Deque<Character> q = new ArrayDeque<>();
        for (Map.Entry<Character, Integer> e : indeg.entrySet()) if (e.getValue() == 0) q.add(e.getKey());
        StringBuilder sb = new StringBuilder();
        while (!q.isEmpty()) {
            char u = q.poll();
            sb.append(u);
            for (char v : g.get(u)) if (indeg.merge(v, -1, Integer::sum) == 0) q.add(v);
        }
        return sb.length() == g.size() ? sb.toString() : "";                           // fewer outputs than letters => cycle
    }

    // APPROACH 2: DFS with 3 colours (0 white, 1 grey, 2 black); post-order reversed.
    // Time O(C + total chars)   Space O(C + edges)
    static String dfs(String[] words) {
        Map<Character, Set<Character>> g = buildGraph(words);
        if (g == null) return "";
        Map<Character, Integer> color = new HashMap<>();
        StringBuilder post = new StringBuilder();
        for (char c : g.keySet()) if (color.getOrDefault(c, 0) == 0 && !visit(c, g, color, post)) return "";
        return post.reverse().toString();
    }

    private static boolean visit(char u, Map<Character, Set<Character>> g, Map<Character, Integer> color, StringBuilder post) {
        color.put(u, 1);
        for (char v : g.get(u)) {
            int c = color.getOrDefault(v, 0);
            if (c == 1) return false;                                                  // back edge -> cycle
            if (c == 0 && !visit(v, g, color, post)) return false;
        }
        color.put(u, 2);
        post.append(u);
        return true;
    }

    /*
     * TIPS & TRICKS
     *  - "Sorted by an unknown order" => derive PRECEDENCE EDGES from adjacent items (first differing
     *    position only) and topologically sort.
     *  - Do not forget isolated letters, and the invalid-prefix rule (longer word before its prefix).
     *  - Cycle => "" (Kahn: output shorter than the number of letters).
     *  - Related: 207/210 Course Schedule, 310, 444 Sequence Reconstruction, 953 Verifying an Alien Dictionary
     *    (the easy "check" version), 1203, 2115.
     */

    // Validator: the order is a permutation of the letters AND every adjacent word pair is consistent with it.
    static boolean isConsistent(String[] words, String order) {
        Set<Character> letters = new HashSet<>();
        for (String w : words) for (char c : w.toCharArray()) letters.add(c);
        if (order.length() != letters.size()) return false;
        int[] rank = new int[128];
        java.util.Arrays.fill(rank, -1);
        for (int i = 0; i < order.length(); i++) { if (rank[order.charAt(i)] != -1) return false; rank[order.charAt(i)] = i; }
        for (char c : letters) if (rank[c] == -1) return false;
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            int j = 0;
            while (j < a.length() && j < b.length() && a.charAt(j) == b.charAt(j)) j++;
            if (j == a.length() || j == b.length()) { if (a.length() > b.length()) return false; continue; }
            if (rank[a.charAt(j)] > rank[b.charAt(j)]) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        String[][] valid = {{"wrt", "wrf", "er", "ett", "rftt"}, {"z", "x"}, {"abc"}, {"a", "b", "c"}, {"ab", "ac", "bc"}, {"x", "x"}, {"ba", "bc", "ac", "cab"}};
        for (String[] w : valid) {
            String a = kahn(w), b = dfs(w);
            if (!isConsistent(w, a)) throw new AssertionError("kahn inconsistent for " + java.util.Arrays.toString(w) + " -> " + a);
            if (!isConsistent(w, b)) throw new AssertionError("dfs inconsistent for " + java.util.Arrays.toString(w) + " -> " + b);
        }
        String[][] invalid = {{"z", "x", "z"}, {"abc", "ab"}, {"a", "b", "a"}, {"ab", "ba", "ab"}};
        for (String[] w : invalid) if (!kahn(w).isEmpty() || !dfs(w).isEmpty()) throw new AssertionError("should be invalid: " + java.util.Arrays.toString(w));
        System.out.println("LC 269: all approaches passed");
    }
}
