package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q240 | LeetCode 1520 - Maximum Number of Non-Overlapping Substrings   [Hard]
 * Topics: Hash Table, String, Greedy, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1520 - Maximum Number of Non-Overlapping Substrings)
 *   https://leetcode.com/problems/maximum-number-of-non-overlapping-substrings/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s of lowercase letters, you need to find the maximum number of non-empty substrings of s that meet the
 *   following conditions:
 *
 *   - The substrings do not overlap, that is for any two substrings s[i..j] and s[x..y], either j < x or i > y is true.
 *   - A substring that contains a certain character c must also contain all occurrences of c.
 *
 *   Find the maximum number of substrings that meet the above conditions. If there are multiple solutions with the same
 *   number of substrings, return the one with minimum total length. It can be shown that there exists a unique solution of
 *   minimum total length.
 *
 *   Notice that you can return the substrings in any order.
 *
 *   Example 1:
 *
 *   Input: s = "adefaddaccc"
 *   Output: ["e","f","ccc"]
 *   Explanation: The following are all the possible substrings that meet the conditions:
 *   [
 *     "adefaddaccc"
 *     "adefadda",
 *     "ef",
 *     "e",
 *     "f",
 *     "ccc",
 *   ]
 *   If we choose the first string, we cannot choose anything else and we'd get only 1. If we choose "adefadda", we are
 *   left with "ccc" which is the only one that doesn't overlap, thus obtaining 2 substrings. Notice also, that it's not
 *   optimal to choose "ef" since it can be split into two. Therefore, the optimal way is to choose ["e","f","ccc"] which
 *   gives us 3 substrings. No other solution of the same number of substrings exist.
 *
 *   Example 2:
 *
 *   Input: s = "abbaccd"
 *   Output: ["d","bb","cc"]
 *   Explanation: Notice that while the set of substrings ["d","abba","cc"] also has length 3, it's considered incorrect
 *   since it has larger total length.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 10^5
 *   - s contains only lowercase English letters.
 *
 * PROBLEM
 *   s of lowercase letters. Choose the MAXIMUM number of NON-OVERLAPPING substrings such that every chosen substring contains
 *   ALL occurrences of every character it uses (if it contains 'c' it contains every 'c' in s). Among the maximum-count
 *   solutions pick the one with the MINIMUM total length (it is unique). Return the substrings in any order.
 *   "adefaddaccc" -> ["e","f","ccc"]      "abbaccd" -> ["bb","cc","d"]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- turn it into the classic INTERVAL SCHEDULING problem
 *   (1) For each character c compute first[c], last[c]. The smallest valid substring that uses c is [first[c], last[c]] EXPANDED
 *       to include every other character that appears inside it (their first/last may reach outside) - repeat until stable.
 *       If expansion pulls in a character whose FIRST occurrence is BEFORE the start, the candidate for c is dominated (it will
 *       be found as the candidate of that earlier character) - skip those, keep only candidates starting at their own `first`.
 *   (2) Now we have <= 26 candidate intervals. "Maximum number of non-overlapping intervals, minimum total length" = greedy:
 *       sort by END and take an interval whenever it starts after the previous chosen end (earliest-end-first maximises the
 *       count; ties resolved to the shortest by construction).
 *
 * STEP 2: EDGE CASES
 *   - a single repeated letter ("aaaa") -> ["aaaa"] ; all distinct letters -> every letter on its own
 *   - nested candidates (a long interval fully containing a short valid one): the greedy by end picks the SHORT one
 *   - candidates whose expansion starts before first[c] must be discarded (the expanded interval is owned by another letter)
 *   - substrings must be pairwise DISJOINT (not touching is not required - adjacent is allowed)
 */
public class Q240_LC1520_MaximumNumberOfNonOverlappingSubstrings {

    // APPROACH 1: Brute force - enumerate every valid substring, then search for the best disjoint set (max count, min length).
    // Time O(n^3 + 2^(valid))   Space O(n^2)   (n <= 14)
    static List<String> bruteForce(String s) {
        int n = s.length();
        int[] first = new int[26], last = new int[26];
        Arrays.fill(first, n);
        Arrays.fill(last, -1);
        for (int i = 0; i < n; i++) { first[s.charAt(i) - 'a'] = Math.min(first[s.charAt(i) - 'a'], i); last[s.charAt(i) - 'a'] = i; }
        List<int[]> valid = new ArrayList<>();
        for (int l = 0; l < n; l++)
            for (int r = l; r < n; r++) {
                boolean ok = true;
                for (int i = l; i <= r && ok; i++) { int c = s.charAt(i) - 'a'; if (first[c] < l || last[c] > r) ok = false; }
                if (ok) valid.add(new int[] {l, r});
            }
        int[] best = {0, 0};                                                    // {count, -totalLength}
        List<int[]> bestSet = new ArrayList<>();
        search(valid, 0, -1, new ArrayList<>(), best, bestSet);
        List<String> res = new ArrayList<>();
        for (int[] iv : bestSet) res.add(s.substring(iv[0], iv[1] + 1));
        return res;
    }

    private static void search(List<int[]> valid, int idx, int lastEnd, List<int[]> cur, int[] best, List<int[]> bestSet) {
        if (idx == valid.size()) {
            int len = 0;
            for (int[] iv : cur) len += iv[1] - iv[0] + 1;
            if (cur.size() > best[0] || (cur.size() == best[0] && cur.size() > 0 && -len > best[1])) { best[0] = cur.size(); best[1] = -len; bestSet.clear(); bestSet.addAll(cur); }
            return;
        }
        search(valid, idx + 1, lastEnd, cur, best, bestSet);                     // skip
        int[] iv = valid.get(idx);
        if (iv[0] > lastEnd) { cur.add(iv); search(valid, idx + 1, iv[1], cur, best, bestSet); cur.remove(cur.size() - 1); }   // take
    }

    // APPROACH 2 (OPTIMAL): Build one candidate interval per letter, then greedy interval scheduling by end.
    // Time O(26 * n)   Space O(26)
    static List<String> greedy(String s) {
        int n = s.length();
        int[] first = new int[26], last = new int[26];
        Arrays.fill(first, n);
        Arrays.fill(last, -1);
        for (int i = 0; i < n; i++) { first[s.charAt(i) - 'a'] = Math.min(first[s.charAt(i) - 'a'], i); last[s.charAt(i) - 'a'] = i; }
        List<int[]> candidates = new ArrayList<>();
        for (int c = 0; c < 26; c++) {
            if (last[c] == -1) continue;
            int l = first[c], r = last[c];
            boolean ok = true;
            for (int i = l; i <= r && ok; i++) {                                  // expand while characters inside reach outside
                int d = s.charAt(i) - 'a';
                if (first[d] < l) ok = false;                                     // starts before this letter's own first occurrence: dominated
                else if (last[d] > r) r = last[d];
            }
            if (ok) candidates.add(new int[] {l, r});
        }
        candidates.sort((a, b) -> a[1] != b[1] ? a[1] - b[1] : b[0] - a[0]);       // earliest end first (shorter first on equal ends)
        List<String> res = new ArrayList<>();
        int lastEnd = -1;
        for (int[] iv : candidates)
            if (iv[0] > lastEnd) { res.add(s.substring(iv[0], iv[1] + 1)); lastEnd = iv[1]; }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Substrings that must contain ALL occurrences of their letters" => per-letter [first, last] intervals, EXPANDED to a
     *    closure; then the problem is interval scheduling.
     *  - Max number of non-overlapping intervals => sort by END and pick greedily (earliest finishing first). This also yields
     *    the shortest total length when candidate intervals are minimal.
     *  - The expansion loop mutates `r` while scanning - the `for` bound must re-read `r`.
     *  - Related: Q024 56, Q126 1353, 435 Non-overlapping Intervals, 452, 763 Partition Labels (the easier cousin), 2477,
     *    Q226 3414.
     */

    private static List<String> sorted(List<String> l) { List<String> c = new ArrayList<>(l); java.util.Collections.sort(c); return c; }

    public static void main(String[] args) {
        String[] in = {"adefaddaccc", "abbaccd", "aaaa", "abc", "abab", "abcabc", "aabbcc", "cabcccbaa", "bbcacbaabc"};
        for (String s : in) {
            if (s.length() <= 14) {
                List<String> b = bruteForce(s), g = greedy(s);
                if (b.size() != g.size() || !sorted(b).equals(sorted(g))) throw new AssertionError("greedy " + g + " vs brute " + b + " for " + s);
            }
        }
        if (!sorted(greedy("adefaddaccc")).equals(Arrays.asList("ccc", "e", "f"))) throw new AssertionError("example 1");
        if (!sorted(greedy("abbaccd")).equals(Arrays.asList("bb", "cc", "d"))) throw new AssertionError("example 2");
        System.out.println("LC 1520: all approaches passed");
    }
}
