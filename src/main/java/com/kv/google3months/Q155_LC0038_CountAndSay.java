package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q155 | LeetCode 38 - Count and Say   [Medium]
 * Topics: String, Simulation, Run-Length Encoding
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 38 - Count and Say)
 *   https://leetcode.com/problems/count-and-say/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   The count-and-say sequence is a sequence of digit strings defined by the recursive formula:
 *
 *   - countAndSay(1) = "1"
 *   - countAndSay(n) is the run-length encoding of countAndSay(n - 1).
 *
 *   Run-length encoding (RLE) is a string compression method that works by replacing each maximal group of consecutive
 *   identical characters with the concatenation of the length of the group followed by the character itself. For example,
 *   to compress the string "3322251" we replace "33" with "23", replace "222" with "32", replace "5" with "15", and
 *   replace "1" with "11". Thus the compressed string becomes "23321511".
 *
 *   Given a positive integer n, return the n^th element of the count-and-say sequence.
 *
 *   Example 1:
 *
 *   Input: n = 4
 *
 *   Output: "1211"
 *
 *   Explanation:
 *
 *   countAndSay(1) = "1"
 *   countAndSay(2) = RLE of "1" = "11"
 *   countAndSay(3) = RLE of "11" = "21"
 *   countAndSay(4) = RLE of "21" = "1211"
 *
 *   Example 2:
 *
 *   Input: n = 1
 *
 *   Output: "1"
 *
 *   Explanation:
 *
 *   This is the base case.
 *
 *   Constraints:
 *
 *   - 1 <= n <= 30
 *
 *   Follow up: Could you solve it iteratively?
 *
 * PROBLEM
 *   countAndSay(1) = "1"; countAndSay(n) = the run-length ENCODING of countAndSay(n-1), read aloud:
 *   "1" -> "11" (one 1) -> "21" (two 1s) -> "1211" (one 2, one 1) -> "111221" -> "312211" -> ...
 *   Return countAndSay(n) for 1 <= n <= 30.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- iterate RUN-LENGTH ENCODING n - 1 times
 *   One step = scan the previous string, group equal consecutive characters, and output <count><char> for
 *   each group. No cleverness is needed, only a clean run-length loop. The strings grow ~30% per step
 *   (Conway's constant ~ 1.3036), so n = 30 gives a string of ~4,000 characters.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> "1" (no iteration)
 *   - the LAST run must be flushed after the loop (a classic RLE bug)
 *   - counts are single digits here (never exceeds 3 in this sequence) but use String.valueOf(count) anyway
 *   - use StringBuilder, not repeated `+=` concatenation
 */
public class Q155_LC0038_CountAndSay {

    // APPROACH 1: Iterative run-length encoding with a counting loop.
    // Time O(total length of all strings) ~ O(1.3^n)   Space O(length of the result)
    static String iterative(int n) {
        String cur = "1";
        for (int step = 1; step < n; step++) {
            StringBuilder next = new StringBuilder();
            int i = 0;
            while (i < cur.length()) {
                char c = cur.charAt(i);
                int j = i;
                while (j < cur.length() && cur.charAt(j) == c) j++;          // extend the run
                next.append(j - i).append(c);
                i = j;
            }
            cur = next.toString();
        }
        return cur;
    }

    // APPROACH 2: Recursion on n (the definition, read literally).
    // Time same as iterative   Space O(n) call stack + strings
    static String recursive(int n) {
        if (n == 1) return "1";
        String prev = recursive(n - 1);
        StringBuilder sb = new StringBuilder();
        int count = 1;
        for (int i = 1; i <= prev.length(); i++) {
            if (i < prev.length() && prev.charAt(i) == prev.charAt(i - 1)) count++;
            else { sb.append(count).append(prev.charAt(i - 1)); count = 1; }        // flush the run (also the final one at i == length)
        }
        return sb.toString();
    }

    // APPROACH 3: Memoised / cached iteration - answer many queries without recomputing earlier terms.
    // (LeetCode runs several tests; caching all 30 terms once is a common micro-optimisation.)
    private static final Map<Integer, String> CACHE = new HashMap<>();

    static String cached(int n) {
        String hit = CACHE.get(n);
        if (hit != null) return hit;
        String result = n == 1 ? "1" : encode(cached(n - 1));
        CACHE.put(n, result);
        return result;
    }

    private static String encode(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int j = i;
            while (j < s.length() && s.charAt(j) == s.charAt(i)) j++;
            sb.append(j - i).append(s.charAt(i));
            i = j;
        }
        return sb.toString();
    }

    /*
     * TIPS & TRICKS
     *  - Run-length encoding template: i = start of a run; j runs forward while chars equal; emit (j - i, char);
     *    i = j. The two-pointer form avoids the "forgot the last run" bug.
     *  - Simulation problems: build term k from term k-1; keep only the previous term.
     *  - Related: 443 String Compression (in-place RLE with write pointer), 271 Encode and Decode Strings,
     *    394 Decode String, 604 Design Compressed String Iterator, 1531, 8, 65.
     */

    public static void main(String[] args) {
        String[] e = {"1", "11", "21", "1211", "111221", "312211", "13112221", "1113213211", "31131211131221", "13211311123113112211"};
        for (int n = 1; n <= e.length; n++) {
            ck("iterative", n, e[n - 1], iterative(n));
            ck("recursive", n, e[n - 1], recursive(n));
            ck("cached", n, e[n - 1], cached(n));
        }
        ck("length30", 30, "4462", String.valueOf(iterative(30).length()));          // known length of the 30th term
        ck("same30", 30, iterative(30), recursive(30));
        System.out.println("LC 38: all approaches passed");
    }

    private static void ck(String nm, int n, String e, String g) { if (!e.equals(g)) throw new AssertionError(nm + "(" + n + ") expected " + e + " got " + g); }
}
