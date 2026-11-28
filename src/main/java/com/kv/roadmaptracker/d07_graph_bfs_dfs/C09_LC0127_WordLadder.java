package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 9 of 9

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * Q146 | LeetCode 127 - Word Ladder   [Hard]
 * Topics: Hash Table, String, BFS, Bidirectional Search
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 127 - Word Ladder)
 *   https://leetcode.com/problems/word-ladder/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A transformation sequence from word beginWord to word endWord using a dictionary wordList is a sequence of words
 *   beginWord -> s_1 -> s_2 -> ... -> s_k such that:
 *
 *   - Every adjacent pair of words differs by a single letter.
 *   - Every s_i for 1 <= i <= k is in wordList. Note that beginWord does not need to be in wordList.
 *   - s_k == endWord
 *
 *   Given two words, beginWord and endWord, and a dictionary wordList, return the number of words in the shortest
 *   transformation sequence from beginWord to endWord, or 0 if no such sequence exists.
 *
 *   Example 1:
 *
 *   Input: beginWord = "hit", endWord = "cog", wordList = ["hot","dot","dog","lot","log","cog"]
 *   Output: 5
 *   Explanation: One shortest transformation sequence is "hit" -> "hot" -> "dot" -> "dog" -> cog", which is 5 words long.
 *
 *   Example 2:
 *
 *   Input: beginWord = "hit", endWord = "cog", wordList = ["hot","dot","dog","lot","log"]
 *   Output: 0
 *   Explanation: The endWord "cog" is not in wordList, therefore there is no valid transformation sequence.
 *
 *   Constraints:
 *
 *   - 1 <= beginWord.length <= 10
 *   - endWord.length == beginWord.length
 *   - 1 <= wordList.length <= 5000
 *   - wordList[i].length == beginWord.length
 *   - beginWord, endWord, and wordList[i] consist of lowercase English letters.
 *   - beginWord != endWord
 *   - All the words in wordList are unique.
 *
 * PROBLEM
 *   Transform beginWord into endWord changing ONE letter at a time, every intermediate word must be in
 *   wordList. Return the number of WORDS in the shortest sequence (including begin and end), or 0 if none.
 *   hit -> cog with [hot,dot,dog,lot,log,cog] -> 5 (hit, hot, dot, dog, cog)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- implicit graph + BFS (unweighted shortest path)
 *   Nodes = words; edge between two words that differ in exactly one position. Shortest path in an
 *   unweighted graph = BFS. The only design question is how to find a word's neighbours efficiently:
 *     (a) compare with EVERY other word:                        O(N * L) per word -> O(N^2 * L) total
 *     (b) try all 26 letters in each of the L positions (set lookup):   O(26 * L * L) per word
 *     (c) WILDCARD buckets: "h*t", "*ot", "ho*" -> list of words; words sharing a bucket are neighbours
 *         O(N * L * L) preprocessing, then neighbour lookup is O(L) bucket lookups.
 *   BIDIRECTIONAL BFS (expand the smaller frontier from both ends) cuts the explored states dramatically.
 *
 * STEP 2: EDGE CASES
 *   - endWord not in wordList -> 0 immediately ; beginWord need not be in the list
 *   - begin == end is not allowed by constraints ; words of length 1
 *   - answer counts WORDS (path length in edges + 1)
 *   - remove/mark words as visited when enqueued so they are processed once
 */
public class C09_LC0127_WordLadder {

    // APPROACH 1: BFS comparing the current word with every unvisited word of the list.
    // Time O(N^2 * L)   Space O(N)
    static int bfsPairwise(String begin, String end, List<String> list) {
        if (!list.contains(end)) return 0;
        Set<String> unvisited = new HashSet<>(list);
        Deque<String> q = new ArrayDeque<>();
        q.add(begin);
        int steps = 1;
        while (!q.isEmpty()) {
            for (int size = q.size(); size > 0; size--) {
                String cur = q.poll();
                if (cur.equals(end)) return steps;
                for (java.util.Iterator<String> it = unvisited.iterator(); it.hasNext(); ) {
                    String w = it.next();
                    if (differByOne(cur, w)) { it.remove(); q.add(w); }
                }
            }
            steps++;
        }
        return 0;
    }

    private static boolean differByOne(String a, String b) {
        int diff = 0;
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i) && ++diff > 1) return false;
        return diff == 1;
    }

    // APPROACH 2: BFS generating neighbours by trying all 26 letters per position (HashSet lookups).
    // Time O(N * L * 26 * L)   Space O(N * L)
    static int bfsLetters(String begin, String end, List<String> list) {
        Set<String> dict = new HashSet<>(list);
        if (!dict.contains(end)) return 0;
        Deque<String> q = new ArrayDeque<>();
        q.add(begin);
        dict.remove(begin);
        int steps = 1;
        while (!q.isEmpty()) {
            for (int size = q.size(); size > 0; size--) {
                String cur = q.poll();
                if (cur.equals(end)) return steps;
                char[] c = cur.toCharArray();
                for (int i = 0; i < c.length; i++) {
                    char orig = c[i];
                    for (char ch = 'a'; ch <= 'z'; ch++) {
                        if (ch == orig) continue;
                        c[i] = ch;
                        String next = new String(c);
                        if (dict.remove(next)) q.add(next);                          // remove = mark visited
                    }
                    c[i] = orig;
                }
            }
            steps++;
        }
        return 0;
    }

    // APPROACH 3: BFS over wildcard buckets ("h*t" -> [hot, hit, ...]).
    // Time O(N * L^2)   Space O(N * L^2)
    static int bfsWildcards(String begin, String end, List<String> list) {
        if (!list.contains(end)) return 0;
        Map<String, List<String>> buckets = new HashMap<>();
        for (String w : list) for (int i = 0; i < w.length(); i++) buckets.computeIfAbsent(w.substring(0, i) + "*" + w.substring(i + 1), k -> new ArrayList<>()).add(w);
        Deque<String> q = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        q.add(begin);
        seen.add(begin);
        int steps = 1;
        while (!q.isEmpty()) {
            for (int size = q.size(); size > 0; size--) {
                String cur = q.poll();
                if (cur.equals(end)) return steps;
                for (int i = 0; i < cur.length(); i++) {
                    List<String> same = buckets.getOrDefault(cur.substring(0, i) + "*" + cur.substring(i + 1), new ArrayList<>());
                    for (String w : same) if (seen.add(w)) q.add(w);
                }
            }
            steps++;
        }
        return 0;
    }

    // APPROACH 4 (OPTIMAL in practice): Bidirectional BFS, always expanding the SMALLER frontier.
    // Time O(N * L * 26 * L) worst, usually far less   Space O(N * L)
    static int bidirectionalBfs(String begin, String end, List<String> list) {
        Set<String> dict = new HashSet<>(list);
        if (!dict.contains(end)) return 0;
        Set<String> front = new HashSet<>(Arrays.asList(begin)), back = new HashSet<>(Arrays.asList(end));
        dict.remove(begin);
        dict.remove(end);
        int steps = 1;
        while (!front.isEmpty() && !back.isEmpty()) {
            if (front.size() > back.size()) { Set<String> t = front; front = back; back = t; }       // expand the smaller side
            Set<String> next = new HashSet<>();
            for (String cur : front) {
                char[] c = cur.toCharArray();
                for (int i = 0; i < c.length; i++) {
                    char orig = c[i];
                    for (char ch = 'a'; ch <= 'z'; ch++) {
                        if (ch == orig) continue;
                        c[i] = ch;
                        String w = new String(c);
                        if (back.contains(w)) return steps + 1;                                      // the frontiers meet
                        if (dict.remove(w)) next.add(w);
                    }
                    c[i] = orig;
                }
            }
            front = next;
            steps++;
        }
        return 0;
    }

    /*
     * TIPS & TRICKS
     *  - "Minimum number of single-step transformations" => BFS on an implicit graph; the work is generating
     *    neighbours cheaply: wildcard buckets or 26*L mutations + HashSet.
     *  - Bidirectional BFS: expand the SMALLER frontier each round, stop when a neighbour is in the opposite
     *    frontier - answer = steps + 1.
     *  - Count WORDS (nodes), not edges. Mark visited when you enqueue.
     *  - Related: 126 Word Ladder II (all shortest paths: BFS levels + backtracking), 433 Minimum Genetic
     *    Mutation, 752 Open the Lock, 1091, 773 Sliding Puzzle, 1129, 818 Race Car.
     */

    public static void main(String[] args) {
        List<String> a = Arrays.asList("hot", "dot", "dog", "lot", "log", "cog");
        List<String> b = Arrays.asList("hot", "dot", "dog", "lot", "log");
        List<String> c = Arrays.asList("a", "b", "c");
        List<String> d = Arrays.asList("hot", "dog");
        List<String> e2 = Arrays.asList("hot", "dot", "dog", "lot", "log", "cog", "hit", "hig");
        String[][] q = {{"hit", "cog"}, {"hit", "cog"}, {"a", "c"}, {"hot", "dog"}, {"hit", "cog"}, {"hig", "cog"}};
        List<List<String>> lists = Arrays.asList(a, b, c, d, e2, e2);
        int[] e = {5, 0, 2, 0, 5, 6};
        for (int i = 0; i < q.length; i++) {
            ck("bfsPairwise", e[i], bfsPairwise(q[i][0], q[i][1], lists.get(i)));
            ck("bfsLetters", e[i], bfsLetters(q[i][0], q[i][1], lists.get(i)));
            ck("bfsWildcards", e[i], bfsWildcards(q[i][0], q[i][1], lists.get(i)));
            ck("bidirectionalBfs", e[i], bidirectionalBfs(q[i][0], q[i][1], lists.get(i)));
        }
        System.out.println("LC 127: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
