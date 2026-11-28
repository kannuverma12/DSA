package com.kv.google3months;

/**
 * =====================================================================================
 * LeetCode 5 - Longest Palindromic Substring   [Medium]
 * Topics: Two Pointers, String, Dynamic Programming, Manacher
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 5 - Longest Palindromic Substring)
 *   https://leetcode.com/problems/longest-palindromic-substring/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s, return the longest palindromic substring in s.
 *
 *   Example 1:
 *
 *   Input: s = "babad"
 *   Output: "bab"
 *   Explanation: "aba" is also a valid answer.
 *
 *   Example 2:
 *
 *   Input: s = "cbbd"
 *   Output: "bb"
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 1000
 *   - s consist of only digits and English letters.
 *
 * PROBLEM
 *   Return the longest palindromic SUBSTRING of s.   "babad" -> "bab" (or "aba")   "cbbd" -> "bb"
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   A palindrome is defined by its CENTER and mirrors outward. There are 2n-1 centers
 *   (n characters for odd length, n-1 gaps for even length). Palindrome property is also
 *   recursive: s[i..j] is a palindrome iff s[i]==s[j] and s[i+1..j-1] is a palindrome (DP).
 *   Ladder: brute force -> DP table -> expand around center -> Manacher.
 *
 * STEP 2: EDGE CASES
 *   - length 1, all same chars ("aaaa"), no repeated chars ("abc" -> any single char)
 *   - even-length palindromes ("abba") - forgetting the gap-centers is THE classic bug
 *   - ties: any answer accepted; keep the first
 *   - whole string is a palindrome
 */
public class Q013_LC0005_LongestPalindromicSubstring {

    // APPROACH 1: Brute force - test every substring.
    // Time O(n^3)   Space O(1)
    static String bruteForce(String s) {
        String best = "";
        for (int i = 0; i < s.length(); i++)
            for (int j = i; j < s.length(); j++)
                if (j - i + 1 > best.length() && isPal(s, i, j)) 
                    best = s.substring(i, j + 1);
        return best;
    }

    private static boolean isPal(String s, int i, int j) {
        while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false;
        return true;
    }

    // APPROACH 2: Dynamic programming table  dp[i][j] = s[i..j] is palindrome.
    // dp[i][j] = s[i]==s[j] && (j-i<3 || dp[i+1][j-1]); iterate by increasing length (or i desc).
    // Time O(n^2)   Space O(n^2)
    static String dp(String s) {
        int n = s.length(), start = 0, bestLen = 1;
        boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = i; j < n; j++) {
                if (s.charAt(i) == s.charAt(j) && (j - i < 3 || pal[i + 1][j - 1])) {
                    pal[i][j] = true;
                    if (j - i + 1 > bestLen) { bestLen = j - i + 1; start = i; }
                }
            }
        }
        return s.substring(start, start + bestLen);
    }

    // APPROACH 3 (OPTIMAL for interviews): Expand around each center.
    // Time O(n^2) worst ("aaaa...")   Space O(1)
    static String expandAroundCenter(String s) {
        int start = 0, end = 0;
        for (int c = 0; c < s.length(); c++) {
            int odd = expand(s, c, c), even = expand(s, c, c + 1);
            int len = Math.max(odd, even);
            if (len > end - start + 1) {
                start = c - (len - 1) / 2;
                end = c + len / 2;
            }
        }
        return s.substring(start, end + 1);
    }

    private static int expand(String s, int l, int r) {
        while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
        return r - l - 1;
    }

    // APPROACH 4 (OPTIMAL asymptotically): Manacher's algorithm.
    // Time O(n)   Space O(n)
    //
    // WHY IT EXISTS
    //   Expand-around-center (approach 3) re-checks the same characters again and again: O(n^2) on "aaaa...a".
    //   Manacher never re-compares characters that an earlier palindrome has already proven to match, so each
    //   character is compared "fresh" only a bounded number of times => O(n) total.
    //
    // STEP 1 - TRANSFORM THE STRING (removes the odd/even length headache)
    //   Palindromes of even length ("abba") have no single center character. Put a '#' between every character
    //   and at both ends, so every palindrome becomes odd length with a real center:
    //        s = "abba"   ->   t = ^ # a # b # b # a # $
    //   '^' and '$' are two different sentinels at the ends. They never match anything, so the expansion loop
    //   `t[i+1+p[i]] == t[i-1-p[i]]` stops at the border and needs NO bounds checks.
    //
    // STEP 2 - THE ARRAY p[]
    //   p[i] = how many characters we can step out from center i in BOTH directions while t stays symmetric
    //   (the palindrome radius, not counting the center itself).
    //   Key fact: p[i] in the transformed string == the length of the palindrome in the ORIGINAL string.
    //        t = ^ # a # b # b # a # $          center on the middle '#': p = 4  => "abba" has length 4
    //   Why: every real character in the palindrome is paired with one '#', so radius R covers exactly R original characters.
    //
    // STEP 3 - THE TRICK: reuse the mirror (c = center, r = right edge of the palindrome that reaches furthest right)
    //   Inside a palindrome centered at c, the left half is the mirror image of the right half. So for a new center
    //   i < r, whatever was true at its mirror position  mirror = 2*c - i  is also true at i  (symmetry around c).
    //                 mirror        c         i
    //        ... [ ..... a  .....  | ..... a  ..... ]  ...
    //             left edge = 2c-r                 r
    //   So we can START with   p[i] = min(r - i, p[mirror])   instead of 0:
    //     - p[mirror] says how far the palindrome around the mirror extends. We may copy that, but ...
    //     - ... only up to r - i. Beyond r we know NOTHING about the characters (they were never compared), hence the min.
    //   Then the `while` loop tries to expand further. Two cases:
    //     a) p[mirror] < r - i : the mirror palindrome lies fully inside, so p[i] = p[mirror] is already exact;
    //                            the while loop fails immediately (0 extra work).
    //     b) p[mirror] >= r - i: we only know up to r, so the while loop extends past r. Every successful comparison
    //                            pushes r to the right, and r never moves left.
    //   => r only grows, at most to the end of t, so all the while-loop successes together are O(n).
    //
    // STEP 4 - UPDATE THE RIGHTMOST PALINDROME
    //   If the palindrome at i reaches further right than r (i + p[i] > r), it becomes the new reference: c = i, r = i + p[i].
    //
    // STEP 5 - REMEMBER THE BEST
    //   bestR = largest p[i] seen, bestC = its center in t.
    //
    // STEP 6 - MAP BACK TO THE ORIGINAL STRING
    //   Index in t -> index in s:  t[k] is original s[(k - 2) / 2] for letters, and the center bestC with radius bestR
    //   starts at t-index (bestC - bestR). Dividing by 2 converts it:  start = (bestC - bestR) / 2.
    //   The answer has length bestR:  s.substring(start, start + bestR).
    //
    // WORKED EXAMPLE  s = "babad"
    //   t = ^ # b # a # b # a # d # $      (indices 0..12)
    //   i=2  'b'  i >= r, nothing to mirror: expand "#b#" -> p=1                         c=2, r=3
    //   i=3  '#'  i >= r: p=0
    //   i=4  'a'  i >= r: expand # b # -> "#b#a#b#" p=3 (original "bab")                 c=4, r=7   best: bestR=3, bestC=4
    //   i=5  '#'  mirror=3, p[3]=0 -> start 0, expand fails -> p=0
    //   i=6  'b'  mirror=2, p[2]=1, r-i=1 -> start p=1 (free), expand past r: "#a#b#a#" p=3 (original "aba")   c=6, r=9
    //             (case b: the mirror was not enough, the loop extended beyond r and moved r right)
    //   i=8  'a'  mirror=4, p[4]=3 but r-i=1 -> start p=1, expand fails -> p=1
    //   i=10 'd'  i >= r: p=1
    //   Largest radius = 3 first found at bestC=4  =>  start = (4 - 3) / 2 = 0  =>  s.substring(0, 3) = "bab"  ("aba" is also valid).
    //
    // WHEN i >= r (no palindrome covers i) there is nothing to mirror, so p[i] starts at 0 and the while loop does all the work.
    static String manacher(String s) {
        StringBuilder sb = new StringBuilder("^");
        for (char ch : s.toCharArray()) sb.append('#').append(ch);
        sb.append("#$");
        
        char[] t = sb.toString().toCharArray();
        int[] p = new int[t.length];
        int c = 0, r = 0, bestC = 0, bestR = 0;
        for (int i = 1; i < t.length - 1; i++) {
            if (i < r) 
                p[i] = Math.min(r - i, p[2 * c - i]);
            while (t[i + 1 + p[i]] == t[i - 1 - p[i]]) 
                p[i]++;
            if (i + p[i] > r) {
                 c = i; 
                 r = i + p[i]; 
            }
            if (p[i] > bestR) { 
                bestR = p[i]; 
                bestC = i; 
            }
        }
        int start = (bestC - bestR) / 2;
        return s.substring(start, start + bestR);
    }

    /*
     * TIPS & TRICKS
     *  - "Palindrome" => think CENTER. Always run both odd (c,c) and even (c,c+1) expansions.
     *  - Expansion returns r-l-1 after the loop overshoots by one on each side.
     *  - DP loop order: dp[i][j] needs dp[i+1][j-1] -> iterate i DESCENDING (or by length).
     *  - Manacher is rarely required; know that it exists and that the padding trick
     *    ("#") unifies odd/even.
     *  - Related: 647 Palindromic Substrings (count: sum of expansions), 516 Longest Palindromic
     *    Subsequence (DP, different!), 131 Palindrome Partitioning, 214 Shortest Palindrome (KMP).
     */

    public static void main(String[] args) {
        String[] in = {"babad", "cbbd", "a", "ac", "aaaa", "abba", "forgeeksskeegfor", "abcdcbaxyz", "bb", "racecar"};
        int[] len = {3, 2, 1, 1, 4, 4, 10, 7, 2, 7};
        for (int i = 0; i < in.length; i++) {
            ck("bruteForce", in[i], len[i], bruteForce(in[i]));
            ck("dp", in[i], len[i], dp(in[i]));
            ck("expand", in[i], len[i], expandAroundCenter(in[i]));
            ck("manacher", in[i], len[i], manacher(in[i]));
        }
        System.out.println("LC 5: all approaches passed");
    }

    private static void ck(String n, String in, int len, String got) {
        if (got.length() != len || !in.contains(got) || !isPal(got, 0, got.length() - 1))
            throw new AssertionError(n + "(" + in + ") got " + got);
    }
}
