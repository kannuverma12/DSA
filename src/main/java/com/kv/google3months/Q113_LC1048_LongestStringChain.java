package com.kv.google3months;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q113 | LeetCode 1048 - Longest String Chain   [Medium]
 * Topics: Array, Hash Table, Two Pointers, String, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1048 - Longest String Chain)
 *   https://leetcode.com/problems/longest-string-chain/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of words where each word consists of lowercase English letters.
 *
 *   word_A is a predecessor of word_B if and only if we can insert exactly one letter anywhere in word_A without changing
 *   the order of the other characters to make it equal to word_B.
 *
 *   - For example, "abc" is a predecessor of "abac", while "cba" is not a predecessor of "bcad".
 *
 *   A word chain is a sequence of words [word_1, word_2, ..., word_k] with k >= 1, where word_1 is a predecessor of
 *   word_2, word_2 is a predecessor of word_3, and so on. A single word is trivially a word chain with k == 1.
 *
 *   Return the length of the longest possible word chain with words chosen from the given list of words.
 *
 *   Example 1:
 *
 *   Input: words = ["a","b","ba","bca","bda","bdca"]
 *   Output: 4
 *   Explanation: One of the longest word chains is ["a","ba","bda","bdca"].
 *
 *   Example 2:
 *
 *   Input: words = ["xbc","pcxbcf","xb","cxbc","pcxbc"]
 *   Output: 5
 *   Explanation: All the words can be put in a word chain ["xb", "xbc", "cxbc", "pcxbc", "pcxbcf"].
 *
 *   Example 3:
 *
 *   Input: words = ["abcd","dbqca"]
 *   Output: 1
 *   Explanation: The trivial word chain ["abcd"] is one of the longest word chains.
 *   ["abcd","dbqca"] is not a valid word chain because the ordering of the letters is changed.
 *
 *   Constraints:
 *
 *   - 1 <= words.length <= 1000
 *   - 1 <= words[i].length <= 16
 *   - words[i] only consists of lowercase English letters.
 *
 * PROBLEM
 *   wordA is a PREDECESSOR of wordB if inserting exactly one letter anywhere in wordA gives wordB.
 *   A chain is w1 -> w2 -> ... -> wk with each a predecessor of the next. Return the longest chain length
 *   using words from the list.   ["a","b","ba","bca","bda","bdca"] -> 4 (a, ba, bda, bdca)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- LIS on a DAG ordered by length
 *   Only words with length L can precede words with length L + 1. So process words by increasing LENGTH:
 *       dp[word] = 1 + max over every one-letter deletion `prev` that is in the list of dp[prev]
 *   Generating predecessors by DELETING each character (L candidates, each O(L) to build) beats comparing
 *   with every shorter word. It is the "Longest Increasing Subsequence" skeleton with a custom compatibility
 *   test (Q019 Russian Doll, 300 LIS).
 *
 * STEP 2: EDGE CASES
 *   - single word -> 1 ; no relationships -> 1 ; duplicates are irrelevant (set semantics via the map)
 *   - words of the same length are never connected
 *   - sort by length ASC so predecessors are computed first
 */
public class Q113_LC1048_LongestStringChain {

    // APPROACH 1: Sort by length + O(n^2) LIS where `isPredecessor` uses a two-pointer comparison.
    // Time O(n^2 * L)   Space O(n)
    static int quadraticDp(String[] words) {
        String[] w = words.clone();
        Arrays.sort(w, (a, b) -> a.length() - b.length());
        int[] dp = new int[w.length];
        int best = 1;
        for (int i = 0; i < w.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++)
                if (w[j].length() + 1 == w[i].length() && isPredecessor(w[j], w[i])) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    private static boolean isPredecessor(String shorter, String longer) {
        int i = 0, skipped = 0;
        for (int j = 0; j < longer.length(); j++) {
            if (i < shorter.length() && shorter.charAt(i) == longer.charAt(j)) i++;
            else if (++skipped > 1) return false;
        }
        return i == shorter.length();
    }

    // APPROACH 2 (OPTIMAL): Sort by length + HashMap, try every single-character deletion.
    // Time O(n * L^2) (L deletions, each O(L))   Space O(n * L)
    static int hashMapDeletion(String[] words) {
        String[] w = words.clone();
        Arrays.sort(w, (a, b) -> a.length() - b.length());
        Map<String, Integer> dp = new HashMap<>();
        int best = 1;
        for (String word : w) {
            int cur = 1;
            for (int i = 0; i < word.length(); i++) {
                String prev = word.substring(0, i) + word.substring(i + 1);
                Integer len = dp.get(prev);
                if (len != null) cur = Math.max(cur, len + 1);
            }
            dp.put(word, cur);
            best = Math.max(best, cur);
        }
        return best;
    }

    // APPROACH 3: Top-down memoised DFS - from each word walk to its predecessors present in the set.
    // Time O(n * L^2)   Space O(n * L)
    static int memoDfs(String[] words) {
        Map<String, Integer> memo = new HashMap<>();
        java.util.Set<String> set = new java.util.HashSet<>(Arrays.asList(words));
        int best = 1;
        for (String w : set) best = Math.max(best, longest(w, set, memo));
        return best;
    }

    private static int longest(String w, java.util.Set<String> set, Map<String, Integer> memo) {
        Integer cached = memo.get(w);
        if (cached != null) return cached;
        int best = 1;
        for (int i = 0; i < w.length(); i++) {
            String prev = w.substring(0, i) + w.substring(i + 1);
            if (set.contains(prev)) best = Math.max(best, 1 + longest(prev, set, memo));
        }
        memo.put(w, best);
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Chain / sequence where consecutive items are related" => sort so predecessors come first, then DP
     *    (LIS family). The relation here: one-letter insertion = reverse: one-letter DELETION.
     *  - Generating candidates with a HashMap lookup (deletions) instead of testing all pairs removes the n^2.
     *  - Sort key must be length only; same-length words cannot be linked.
     *  - Related: 300, 354, 646 Maximum Length of Pair Chain, 368 Largest Divisible Subset, 673, 72, 1055,
     *    127 Word Ladder (one-letter transformations as BFS).
     */

    public static void main(String[] args) {
        String[][] t = {{"a", "b", "ba", "bca", "bda", "bdca"}, {"xbc", "pcxbcf", "xb", "cxbc", "pcxbc"}, {"abcd", "dbqca"}, {"a"}, {"a", "ab", "abc", "abcd", "abcde"},
            {"abc", "abd", "abe"}, {"ba", "bca", "a", "b", "bdca", "bda", "a"}};
        int[] e = {4, 5, 1, 1, 5, 1, 4};
        for (int i = 0; i < t.length; i++) {
            ck("quadraticDp", e[i], quadraticDp(t[i]));
            ck("hashMapDeletion", e[i], hashMapDeletion(t[i]));
            ck("memoDfs", e[i], memoDfs(t[i]));
        }
        System.out.println("LC 1048: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
