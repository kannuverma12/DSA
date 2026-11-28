package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q149 | LeetCode 833 - Find And Replace in String   [Medium]
 * Topics: Array, Hash Table, String, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 833 - Find And Replace in String)
 *   https://leetcode.com/problems/find-and-replace-in-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 0-indexed string s that you must perform k replacement operations on. The replacement operations are
 *   given as three 0-indexed parallel arrays, indices, sources, and targets, all of length k.
 *
 *   To complete the i^th replacement operation:
 *
 *   - Check if the substring sources[i] occurs at index indices[i] in the original string s.
 *   - If it does not occur, do nothing.
 *   - Otherwise if it does occur, replace that substring with targets[i].
 *
 *   For example, if s = "abcd", indices[i] = 0, sources[i] = "ab", and targets[i] = "eee", then the result of this
 *   replacement will be "eeecd".
 *
 *   All replacement operations must occur simultaneously, meaning the replacement operations should not affect the
 *   indexing of each other. The testcases will be generated such that the replacements will not overlap.
 *
 *   - For example, a testcase with s = "abc", indices = [0, 1], and sources = ["ab","bc"] will not be generated because
 *     the "ab" and "bc" replacements overlap.
 *
 *   Return the resulting string after performing all replacement operations on s.
 *
 *   A substring is a contiguous sequence of characters in a string.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: s = "abcd", indices = [0, 2], sources = ["a", "cd"], targets = ["eee", "ffff"]
 *   Output: "eeebffff"
 *   Explanation:
 *   "a" occurs at index 0 in s, so we replace it with "eee".
 *   "cd" occurs at index 2 in s, so we replace it with "ffff".
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: s = "abcd", indices = [0, 2], sources = ["ab","ec"], targets = ["eee","ffff"]
 *   Output: "eeecd"
 *   Explanation:
 *   "ab" occurs at index 0 in s, so we replace it with "eee".
 *   "ec" does not occur at index 2 in s, so we do nothing.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 1000
 *   - k == indices.length == sources.length == targets.length
 *   - 1 <= k <= 100
 *   - 0 <= indexes[i] < s.length
 *   - 1 <= sources[i].length, targets[i].length <= 50
 *   - s consists of only lowercase English letters.
 *   - sources[i] and targets[i] consist of only lowercase English letters.
 *
 * PROBLEM
 *   Perform k replacement operations on s SIMULTANEOUSLY. Operation i = (indices[i], sources[i], targets[i]):
 *   if sources[i] occurs in the ORIGINAL s starting at indices[i], replace that occurrence with targets[i];
 *   otherwise do nothing. Replacements never overlap.
 *   s="abcd", indices=[0,2], sources=["a","cd"], targets=["eee","ffff"] -> "eeebffff"
 *   s="abcd", indices=[0,2], sources=["ab","ec"], targets=["eee","ffff"] -> "eeecd" ("ec" does not match)
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Simultaneous" means every match is tested against the ORIGINAL string, and applying one replacement must
 *   not shift the positions of the others. Two safe strategies:
 *     (a) process operations from the HIGHEST index to the LOWEST - earlier (lower) indices stay valid
 *     (b) build the answer LEFT TO RIGHT: map each start index -> its operation, walk the original string and
 *         either copy a character or emit the target and jump over the source - one pass, no shifting
 *   Matching each operation is `s.startsWith(source, index)`.
 *
 * STEP 2: EDGE CASES
 *   - the operations arrive in ARBITRARY order (indices not sorted)
 *   - no operation matches ; all operations match ; target longer / shorter than the source
 *   - replacements adjacent to each other ; operation at the last positions of the string
 *   - the source must fully fit inside s (startsWith handles it)
 */
public class Q149_LC0833_FindAndReplaceInString {

    // APPROACH 1: Apply operations from the highest index to the lowest on a StringBuilder (no index shifting).
    // Time O(k log k + n)   Space O(n)
    static String descendingReplace(String s, int[] indices, String[] sources, String[] targets) {
        Integer[] order = new Integer[indices.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> indices[b] - indices[a]);
        StringBuilder sb = new StringBuilder(s);
        for (int op : order)
            if (s.startsWith(sources[op], indices[op])) sb.replace(indices[op], indices[op] + sources[op].length(), targets[op]);
        return sb.toString();
    }

    // APPROACH 2 (OPTIMAL): index -> operation lookup array, one left-to-right pass over the ORIGINAL string.
    // Time O(n + k + total length of sources/targets)   Space O(n)
    static String linearPass(String s, int[] indices, String[] sources, String[] targets) {
        int n = s.length();
        int[] opAt = new int[n];
        Arrays.fill(opAt, -1);
        for (int i = 0; i < indices.length; i++) if (s.startsWith(sources[i], indices[i])) opAt[indices[i]] = i;   // only valid matches
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; ) {
            if (opAt[i] != -1) { sb.append(targets[opAt[i]]); i += sources[opAt[i]].length(); }
            else sb.append(s.charAt(i++));
        }
        return sb.toString();
    }

    // APPROACH 3: Sort operations by index, then stitch pieces: untouched gaps + replacements.
    // Time O(k log k + n)   Space O(n)
    static String sortAndStitch(String s, int[] indices, String[] sources, String[] targets) {
        Integer[] order = new Integer[indices.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> indices[a] - indices[b]);
        StringBuilder sb = new StringBuilder();
        int pos = 0;
        for (int op : order) {
            if (!s.startsWith(sources[op], indices[op])) continue;
            sb.append(s, pos, indices[op]).append(targets[op]);
            pos = indices[op] + sources[op].length();
        }
        return sb.append(s, pos, s.length()).toString();
    }

    /*
     * TIPS & TRICKS
     *  - "Simultaneous edits on the original string" => never mutate-and-reindex ascending. Either go from the
     *    END to the front, or build a NEW string from the original in one forward pass.
     *  - Store operations in an array indexed by position (opAt[idx]) to find the operation at the cursor in O(1).
     *  - startsWith(prefix, offset) is exactly the "source occurs at index" test.
     *  - Related: 2109 Adding Spaces to a String, 1417, 2000 Reverse Prefix, 616 Add Bold Tag, 758 Bold Words
     *    (interval merge), 2273, 3036.
     */

    public static void main(String[] args) {
        String[] s = {"abcd", "abcd", "vmokgggqzp", "abcd", "abc", "abcd"};
        int[][] idx = {{0, 2}, {0, 2}, {3, 5, 1}, {2, 0}, {1}, {3, 0}};
        String[][] src = {{"a", "cd"}, {"ab", "ec"}, {"kg", "ggq", "mo"}, {"cd", "ab"}, {"zz"}, {"d", "abc"}};
        String[][] tgt = {{"eee", "ffff"}, {"eee", "ffff"}, {"s", "so", "bfr"}, {"X", "YY"}, {"q"}, {"1", "23"}};
        String[] e = {"eeebffff", "eeecd", "vbfrssozp", "YYX", "abc", "231"};
        for (int i = 0; i < s.length; i++) {
            ck("descendingReplace", e[i], descendingReplace(s[i], idx[i], src[i], tgt[i]));
            ck("linearPass", e[i], linearPass(s[i], idx[i], src[i], tgt[i]));
            ck("sortAndStitch", e[i], sortAndStitch(s[i], idx[i], src[i], tgt[i]));
        }
        System.out.println("LC 833: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }
}
