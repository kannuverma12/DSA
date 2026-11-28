package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q133 | LeetCode 3863 - Minimum Operations to Sort a String   [Medium]
 * Topics: String, Greedy, Case analysis, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3863 - Minimum Operations to Sort a String)
 *   https://leetcode.com/problems/minimum-operations-to-sort-a-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a string s consisting of lowercase English letters.
 *
 *   In one operation, you can select any substring of s that is not the entire string and sort it in non-descending
 *   alphabetical order.
 *
 *   Return the minimum number of operations required to make s sorted in non-descending order. If it is not possible,
 *   return -1.
 *
 *   Example 1:
 *
 *   Input: s = "dog"
 *
 *   Output: 1
 *
 *   Explanation:​​​​​​​
 *
 *   - Sort substring "og" to "go".
 *   - Now, s = "dgo", which is sorted in ascending order. Thus, the answer is 1.
 *
 *   Example 2:
 *
 *   Input: s = "card"
 *
 *   Output: 2
 *
 *   Explanation:
 *
 *   - Sort substring "car" to "acr", so s = "acrd".
 *   - Sort substring "rd" to "dr", making s = "acdr", which is sorted in ascending order. Thus, the answer is 2.
 *
 *   Example 3:
 *
 *   Input: s = "gf"
 *
 *   Output: -1
 *
 *   Explanation:
 *
 *   - It is impossible to sort s under the given constraints. Thus, the answer is -1.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 10^5
 *   - s consists of only lowercase English letters.
 *
 * PROBLEM
 *   One operation: choose any substring that is NOT the whole string and sort it ascending. Return the minimum number of operations to
 *   make s sorted, or -1 if impossible.   "dog" -> 1    "card" -> 2    "gf" -> -1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the answer is tiny (0..3 or -1): classify instead of simulate
 *   Let lo = smallest letter, hi = largest letter of s.
 *     - already sorted                                  -> 0
 *     - s[0] == lo OR s[n-1] == hi  (so the "wrong" window is a PROPER substring: sort exactly that window)        -> 1
 *     - otherwise both ends are wrong. n == 2 ("gf") -> no proper substring changes anything -> -1.
 *     - 2 operations are enough iff the first op can fix one end: lo occurs somewhere in s[0..n-2] (sort the prefix s[0..n-2], lo
 *       lands at index 0) OR hi occurs somewhere in s[1..n-1] (sort the suffix, hi lands at the end); then the second op sorts the
 *       remaining proper window.
 *     - else every lo sits at the last index and every hi at index 0 (e.g. "cba") -> neither end can be fixed in one move, but one
 *       operation (sort s[0..n-2]) moves hi next to the end, after which the case "2" applies -> 3 operations in total (n >= 3).
 *   A BFS over all reachable strings for tiny n proves these thresholds.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 (sorted -> 0) ; n = 2 unsorted -> -1 ; n = 3 reverse "cba" -> 3 ; duplicates ("aab", "baa") change the "occurs in" tests
 *   - repeated min/max: "lo occurs in s[0..n-2]" must look at ALL occurrences, not only the first/last
 */
public class Q133_LC3863_MinimumOperationsToSortAString {

    // APPROACH 1: Brute force - BFS over strings, every operation = sort a proper substring.
    // Time exponential (small n only)   Space exponential
    static int bfs(String s) {
        char[] t = s.toCharArray();
        Arrays.sort(t);
        String target = new String(t);
        if (s.equals(target)) return 0;
        int n = s.length();
        Set<String> seen = new HashSet<>();
        Queue<String> q = new ArrayDeque<>();
        q.add(s);
        seen.add(s);
        for (int steps = 1; !q.isEmpty(); steps++) {
            for (int sz = q.size(); sz > 0; sz--) {
                String cur = q.poll();
                for (int l = 0; l < n; l++)
                    for (int r = l; r < n; r++) {
                        if (l == 0 && r == n - 1) continue;                                // the entire string is not allowed
                        char[] c = cur.toCharArray();
                        Arrays.sort(c, l, r + 1);
                        String nx = new String(c);
                        if (nx.equals(target)) return steps;
                        if (seen.add(nx)) q.add(nx);
                    }
            }
        }
        return -1;
    }

    // APPROACH 2 (OPTIMAL): Case analysis on the min and max letters.
    // Time O(n)   Space O(1)
    static int caseAnalysis(String s) {
        int n = s.length();
        char lo = 'z', hi = 'a';
        boolean sorted = true;
        for (int i = 0; i < n; i++) {
            lo = (char) Math.min(lo, s.charAt(i));
            hi = (char) Math.max(hi, s.charAt(i));
            if (i > 0 && s.charAt(i - 1) > s.charAt(i)) sorted = false;
        }
        if (sorted) return 0;
        if (s.charAt(0) == lo || s.charAt(n - 1) == hi) return 1;                          // the unsorted window is a proper substring
        if (n == 2) return -1;
        for (int i = 0; i < n - 1; i++) if (s.charAt(i) == lo) return 2;                   // lo can be brought to the front
        for (int i = 1; i < n; i++) if (s.charAt(i) == hi) return 2;                       // hi can be pushed to the back
        return 3;
    }

    /*
     * TIPS & TRICKS
     *  - "Minimum operations" with a very powerful operation usually has a TINY answer -> classify the cases, then prove each by a
     *    small BFS (the brute force here is exactly that safety net).
     *  - A sort of the window [first mismatch, last mismatch] against the sorted string fixes everything in one go; it is illegal only
     *    when that window is the whole string, i.e. s[0] != min AND s[n-1] != max.
     *  - To make the window shrink you must put the min at the front or the max at the back first.
     *  - Related: 2439 Minimize Maximum of Array, 1775 Equal Sum Arrays, pancake sorting 969.
     */

    public static void main(String[] args) {
        String[] in = {"dog", "card", "gf", "a", "abc", "cba", "ab", "ba", "baa", "aab", "bca", "cab"};
        for (String s : in) ck("case " + s, bfs(s), caseAnalysis(s));
        ck("dog", 1, caseAnalysis("dog"));
        ck("card", 2, caseAnalysis("card"));
        ck("gf", -1, caseAnalysis("gf"));
        ck("cba", 3, caseAnalysis("cba"));
        Random rnd = new Random(133);
        for (int it = 0; it < 6000; it++) {
            int n = 1 + rnd.nextInt(7), a = 2 + rnd.nextInt(4);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append((char) ('a' + rnd.nextInt(a)));
            ck("random " + sb, bfs(sb.toString()), caseAnalysis(sb.toString()));
        }
        System.out.println("LC 3863: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
