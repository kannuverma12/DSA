package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q162 | LeetCode 443 - String Compression   [Medium]
 * Topics: Two Pointers, String
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 443 - String Compression)
 *   https://leetcode.com/problems/string-compression/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of characters chars, compress it using the following algorithm:
 *
 *   Begin with an empty string s. For each group of consecutive repeating characters in chars:
 *
 *   - If the group's length is 1, append the character to s.
 *   - Otherwise, append the character followed by the group's length.
 *
 *   The compressed string s should not be returned separately, but instead, be stored in the input character array chars.
 *   Note that group lengths that are 10 or longer will be split into multiple characters in chars.
 *
 *   After you are done modifying the input array, return the new length of the array.
 *
 *   You must write an algorithm that uses only constant extra space.
 *
 *   Note: The characters in the array beyond the returned length do not matter and should be ignored.
 *
 *   Example 1:
 *
 *   Input: chars = ["a","a","b","b","c","c","c"]
 *   Output: 6
 *   Explanation: The groups are "aa", "bb", and "ccc". This compresses to "a2b2c3".
 *   After modifying the input array in-place, the first 6 characters of chars should be ["a","2","b","2","c","3"].
 *
 *   Example 2:
 *
 *   Input: chars = ["a"]
 *   Output: 1
 *   Explanation: The only group is "a", which remains uncompressed since it is a single character.
 *   After modifying the input array in-place, the first character of chars should be ["a"].
 *
 *   Example 3:
 *
 *   Input: chars = ["a","b","b","b","b","b","b","b","b","b","b","b","b"]
 *   Output: 4
 *   Explanation: The groups are "a" and "bbbbbbbbbbbb". This compresses to "ab12".
 *   After modifying the input array in-place, the first 4 characters of chars should be ["a","b","1","2"].
 *
 *   Constraints:
 *
 *   - 1 <= chars.length <= 2000
 *   - chars[i] is a lowercase English letter, uppercase English letter, digit, or symbol.
 *
 * PROBLEM
 *   Compress a char[] IN PLACE using run-length encoding: for each group of consecutive equal characters write
 *   the character, and if the group length is > 1 also write the length as digits. Return the NEW length; the
 *   array's first `newLength` cells hold the result. Use O(1) extra space.
 *   ["a","a","b","b","c","c","c"] -> 6, ["a","2","b","2","c","3"]
 *   ["a","b","b","b","b","b","b","b","b","b","b","b","b"] -> 4, ["a","b","1","2"] (12 is written as '1','2')
 *
 * STEP 1: RECOGNISE THE PATTERN  -- READ pointer scans runs, WRITE pointer never overtakes it
 *   The compressed form is never longer than the input for runs of length >= 2 (and equal for length 1), so a
 *   write pointer can safely overwrite cells the read pointer has already passed.
 *   Loop: find the run [i, j); write chars[i]; if run length > 1 write each digit of the length; i = j.
 *
 * STEP 2: EDGE CASES
 *   - a single character -> length 1, no digit written ("a", not "a1")
 *   - runs of length 10, 100, 1000 -> multiple DIGITS (write them most-significant first)
 *   - all distinct characters -> unchanged ; one very long run (length 2000 -> "a2000")
 *   - do not forget the LAST run (the inner while loop handles it naturally)
 */
public class Q162_LC0443_StringCompression {

    // APPROACH 1: Build the compressed string in a StringBuilder, then copy it back (O(n) extra space).
    // Time O(n)   Space O(n)
    static int withBuilder(char[] chars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chars.length; ) {
            int j = i;
            while (j < chars.length && chars[j] == chars[i]) j++;
            sb.append(chars[i]);
            if (j - i > 1) sb.append(j - i);
            i = j;
        }
        for (int k = 0; k < sb.length(); k++) chars[k] = sb.charAt(k);
        return sb.length();
    }

    // APPROACH 2 (OPTIMAL): Two pointers, in place, O(1) extra space.
    // Time O(n)   Space O(1)
    static int inPlace(char[] chars) {
        int write = 0, i = 0, n = chars.length;
        while (i < n) {
            int j = i;
            while (j < n && chars[j] == chars[i]) j++;                      // [i, j) is one run
            chars[write++] = chars[i];
            int len = j - i;
            if (len > 1) {
                int start = write;
                while (len > 0) { chars[write++] = (char) ('0' + len % 10); len /= 10; }   // digits, least significant first...
                for (int l = start, r = write - 1; l < r; l++, r--) { char t = chars[l]; chars[l] = chars[r]; chars[r] = t; }   // ...then reverse
            }
            i = j;
        }
        return write;
    }

    // APPROACH 3: In place, writing the digits via Integer.toString (simplest to read; tiny temporary string per run).
    // Time O(n)   Space O(1) apart from the short digit string
    static int inPlaceToString(char[] chars) {
        int write = 0, i = 0, n = chars.length;
        while (i < n) {
            int j = i;
            while (j < n && chars[j] == chars[i]) j++;
            chars[write++] = chars[i];
            if (j - i > 1) for (char d : Integer.toString(j - i).toCharArray()) chars[write++] = d;
            i = j;
        }
        return write;
    }

    /*
     * TIPS & TRICKS
     *  - In-place array rewriting => read pointer + write pointer, write <= read always. (Same as Q127's compaction,
     *    283 Move Zeroes, 26 Remove Duplicates, 27 Remove Element.)
     *  - Run detection: `j = i; while (j < n && a[j] == a[i]) j++;` then i = j - no special-casing of the last run.
     *  - Multi-digit counts: write digits MS-first - reverse after writing LS-first, or use Integer.toString.
     *  - Related: 38 Count and Say (Q155), 271 Encode and Decode, 394, 604, 1531 String Compression II (DP), 8, 65.
     */

    public static void main(String[] args) {
        char[][] in = {"aabbccc".toCharArray(), "a".toCharArray(), ("abbbbbbbbbbbb").toCharArray(), "abc".toCharArray(), "aaaaaaaaaa".toCharArray(), "aabbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb".toCharArray()};
        String[] e = {"a2b2c3", "a", "ab12", "abc", "a10", null};
        for (int i = 0; i < in.length; i++) {
            char[] a = in[i].clone(), b = in[i].clone(), c = in[i].clone();
            int la = withBuilder(a), lb = inPlace(b), lc = inPlaceToString(c);
            if (la != lb || lb != lc || !new String(a, 0, la).equals(new String(b, 0, lb)) || !new String(b, 0, lb).equals(new String(c, 0, lc))) throw new AssertionError("approaches disagree, case " + i);
            if (e[i] != null && !e[i].equals(new String(b, 0, lb))) throw new AssertionError("case " + i + " expected " + e[i] + " got " + new String(b, 0, lb));
        }
        char[] big = new char[2000];
        Arrays.fill(big, 'z');
        int len = inPlace(big);
        if (len != 5 || !new String(big, 0, len).equals("z2000")) throw new AssertionError("long run");
        System.out.println("LC 443: all approaches passed");
    }
}
