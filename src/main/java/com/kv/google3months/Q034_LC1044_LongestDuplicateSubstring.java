package com.kv.google3months;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * Q034 | LeetCode 1044 - Longest Duplicate Substring   [Hard]
 * Topics: String, Binary Search, Sliding Window, Rolling Hash (Rabin-Karp), Suffix Array
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1044 - Longest Duplicate Substring)
 *   https://leetcode.com/problems/longest-duplicate-substring/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s, consider all duplicated substrings: (contiguous) substrings of s that occur 2 or more times. The
 *   occurrences may overlap.
 *
 *   Return any duplicated substring that has the longest possible length. If s does not have a duplicated substring, the
 *   answer is "".
 *
 *   Example 1:
 *
 *   Input: s = "banana"
 *   Output: "ana"
 *
 *   Example 2:
 *
 *   Input: s = "abcd"
 *   Output: ""
 *
 *   Constraints:
 *
 *   - 2 <= s.length <= 3 * 10^4
 *   - s consists of lowercase English letters.
 *
 * PROBLEM
 *   Return any longest substring of s that occurs at least twice (occurrences may overlap).
 *   "banana" -> "ana"      "abcd" -> ""
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Monotonic property: if a duplicate of length L exists, a duplicate of length L-1 exists too
 *   (drop one char). So "longest L such that a duplicate of length L exists" => BINARY SEARCH ON L.
 *   check(L): does any length-L substring appear twice? Use a ROLLING HASH (Rabin-Karp) so each
 *   window hash is computed in O(1) from the previous one:
 *       hash = (hash * B - out * B^L + in) mod M
 *   Total O(n log n) expected. Verify matches by comparing strings to defend against collisions.
 *
 * STEP 2: EDGE CASES
 *   - no duplicate ("abcd") -> "" ; all same chars ("aaaaa" -> "aaaa")
 *   - overlapping duplicates are legal ("aaa" -> "aa")
 *   - hash collisions: verify or use a double hash / 64-bit mod
 *   - negative modulo after subtracting: add M back
 *   - binary search range is [1, n-1]
 */
public class Q034_LC1044_LongestDuplicateSubstring {

    // APPROACH 1: Brute force - for every length descending, put all substrings in a HashSet.
    // Time O(n^3)   Space O(n^2)  (only for tiny strings)
    static String bruteForce(String s) {
        for (int len = s.length() - 1; len >= 1; len--) {
            Set<String> seen = new HashSet<>();
            for (int i = 0; i + len <= s.length(); i++)
                if (!seen.add(s.substring(i, i + len))) return s.substring(i, i + len);
        }
        return "";
    }

    // APPROACH 2: Binary search on length + HashSet of substrings (no rolling hash).
    // Time O(n^2 log n)   Space O(n^2)
    static String binarySearchSubstrings(String s) {
        int lo = 1, hi = s.length() - 1;
        String best = "";
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            String dup = findDuplicateNaive(s, mid);
            if (dup != null) { best = dup; lo = mid + 1; } else hi = mid - 1;
        }
        return best;
    }

    private static String findDuplicateNaive(String s, int len) {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i + len <= s.length(); i++) {
            String sub = s.substring(i, i + len);
            if (!seen.add(sub)) return sub;
        }
        return null;
    }

    // APPROACH 3 (OPTIMAL): Binary search on length + Rabin-Karp rolling hash.
    // Time O(n log n) expected   Space O(n)
    static String rabinKarp(String s) {
        int lo = 1, hi = s.length() - 1, bestStart = -1, bestLen = 0;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            int start = rollingCheck(s, mid);
            if (start != -1) { 
                bestStart = start; 
                bestLen = mid; 
                lo = mid + 1; 
            } else hi = mid - 1;
        }
        return bestStart == -1 ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    // Two moduli / bases = a DOUBLE hash. One hash can collide (two different substrings, same number); two independent hashes
    // colliding at the same time is astronomically unlikely. We still verify every match with regionMatches, so the answer is always exact.
    private static final long M1 = 1_000_000_007L, M2 = 998_244_353L, B1 = 131, B2 = 137;

    /*
     * rollingCheck(s, len): is there ANY substring of length `len` that occurs at least twice in s?
     * Returns the START index of the second occurrence, or -1 if all substrings of that length are distinct.
     *
     * THE IDEA - ROLLING HASH (Rabin-Karp)
     *   Treat a substring c0 c1 ... c(len-1) as a number in base B:  hash = c0*B^(len-1) + c1*B^(len-2) + ... + c(len-1), taken mod M.
     *   Equal substrings always have equal hashes, so we only have to compare hashes instead of whole strings.
     *   Moving the window ONE step right does not need a recomputation (that would be O(len)); we update the old hash in O(1):
     *        new = old * B            -> shifts every character one position up (c0 now carries B^len)
     *              - outgoing * B^len -> removes the character that just left the window
     *              + incoming         -> appends the character that just entered
     *   Total work for one length: O(n) instead of O(n * len) with substring + HashSet.
     *
     * EXAMPLE  s = "banana", len = 3:   windows "ban", "ana", "nan", "ana"  -> "ana" repeats -> returns the start of the 2nd "ana" (3)
     */
    private static int rollingCheck(String s, int len) {
        int n = s.length();

        // STEP 1: pow = B^len (mod M). It is the weight of the OUTGOING character when the window slides (see the update below).
        long pow1 = 1, pow2 = 1;
        for (int i = 0; i < len; i++) {
            pow1 = pow1 * B1 % M1; pow2 = pow2 * B2 % M2;
        }   // B^len

        // STEP 2: hash of the FIRST window s[0..len-1], using Horner's rule:  h = h * B + nextChar  (mod M)
        long h1 = 0, h2 = 0;
        for (int i = 0; i < len; i++) {
             h1 = (h1 * B1 + s.charAt(i)) % M1;
             h2 = (h2 * B2 + s.charAt(i)) % M2;
        }

        // STEP 3: remember every window seen so far:  hash -> list of start indices.
        // The two hashes are packed into ONE long key (h1 * M2 + h2) - unique per (h1, h2) pair because h2 < M2.
        // A LIST (not a single index) because different substrings can share a key if a collision ever happens.
        Map<Long, List<Integer>> seen = new HashMap<>();      // double hash packed into one long key
        seen.computeIfAbsent(h1 * M2 + h2, k -> new ArrayList<>()).add(0);

        // STEP 4: slide the window from start index 1 to n - len (the last window must still fit: i + len <= n).
        for (int i = 1; i + len <= n; i++) {
            // Rolling update. s.charAt(i - 1) is the character LEAVING the window, s.charAt(i + len - 1) is the one ENTERING.
            // "+ M ... % M" at the end: the subtraction can make the value negative in Java, and % keeps the sign, so add M back.
            h1 = ((h1 * B1 + s.charAt(i + len - 1) - s.charAt(i - 1) * pow1 % M1) % M1 + M1) % M1;
            h2 = ((h2 * B2 + s.charAt(i + len - 1) - s.charAt(i - 1) * pow2 % M2) % M2 + M2) % M2;
            long key = h1 * M2 + h2;

            // STEP 5: has any earlier window produced the same key?
            List<Integer> bucket = seen.get(key);
            if (bucket != null) {
                // Same hash does NOT yet prove same text. Compare the real characters (O(len)) to rule out a collision.
                // regionMatches(prev, s, i, len) = does s[prev..prev+len) equal s[i..i+len) ?
                for (int prev : bucket) if (s.regionMatches(prev, s, i, len)) return i;   // verify, kill collisions
            }
            // Not a duplicate (yet): store this window so later windows can match it.
            seen.computeIfAbsent(key, k -> new ArrayList<>()).add(i);
        }
        return -1;   // every window of this length was distinct
    }

    /*
     * TIPS & TRICKS
     *  - "Longest X that appears twice" + monotone in length => BINARY SEARCH LENGTH + hash check.
     *  - Rolling hash update: new = (old*B - outgoing*B^L + incoming) mod M. Re-add M after subtraction.
     *  - Always verify on hash match (regionMatches) for correctness; hashing only filters.
     *  - Alternative exact solutions: suffix array + LCP (O(n log n)), suffix automaton.
     *  - Related: 187 Repeated DNA Sequences, 28 strStr (Rabin-Karp/KMP), 214, 686, 1062, 1923.
     */

    public static void main(String[] args) {
        String[] in = {"banana", "abcd", "aaaaa", "aaa", "abcabcabc", "mississippi", "a", "xyzxyzq"};
        int[] len = {3, 0, 4, 2, 6, 4, 0, 3};
        for (int i = 0; i < in.length; i++) {
            ck("bruteForce", in[i], len[i], bruteForce(in[i]));
            ck("binarySearchSubstrings", in[i], len[i], binarySearchSubstrings(in[i]));
            ck("rabinKarp", in[i], len[i], rabinKarp(in[i]));
        }
        System.out.println("LC 1044: all approaches passed");
    }

    private static void ck(String n, String in, int len, String got) {
        if (got.length() != len) throw new AssertionError(n + "(" + in + ") expected length " + len + " got \"" + got + "\"");
        if (len > 0 && in.indexOf(got) == in.lastIndexOf(got) && in.indexOf(got, in.indexOf(got) + 1) < 0)
            throw new AssertionError(n + "(" + in + ") \"" + got + "\" does not repeat");
    }
}
