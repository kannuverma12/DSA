package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q127 | LeetCode 151 - Reverse Words in a String   [Medium]
 * Topics: Two Pointers, String
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 151 - Reverse Words in a String)
 *   https://leetcode.com/problems/reverse-words-in-a-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an input string s, reverse the order of the words.
 *
 *   A word is defined as a sequence of non-space characters. The words in s will be separated by at least one space.
 *
 *   Return a string of the words in reverse order concatenated by a single space.
 *
 *   Note that s may contain leading or trailing spaces or multiple spaces between two words. The returned string should
 *   only have a single space separating the words. Do not include any extra spaces.
 *
 *   Example 1:
 *
 *   Input: s = "the sky is blue"
 *   Output: "blue is sky the"
 *
 *   Example 2:
 *
 *   Input: s = "  hello world  "
 *   Output: "world hello"
 *   Explanation: Your reversed string should not contain leading or trailing spaces.
 *
 *   Example 3:
 *
 *   Input: s = "a good   example"
 *   Output: "example good a"
 *   Explanation: You need to reduce multiple spaces between two words to a single space in the reversed string.
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 10^4
 *   - s contains English letters (upper-case and lower-case), digits, and spaces ' '.
 *   - There is at least one word in s.
 *
 *   Follow-up: If the string data type is mutable in your language, can you solve it in-place with O(1) extra space?
 *
 * PROBLEM
 *   Reverse the ORDER of the words in s. A word = a maximal run of non-space characters. The result must
 *   have exactly ONE space between words and no leading/trailing spaces.
 *   "the sky is blue" -> "blue is sky the"      "  hello world  " -> "world hello"
 *   "a good   example" -> "example good a"
 *   Follow-up: do it in place with O(1) extra space (when the string is mutable, e.g. char[]).
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Easy mode: split on whitespace, reverse the list, join with " ".
 *   O(1)-space mode (the interview follow-up) = the REVERSAL TRICK from Q060 Rotate Array:
 *       1) reverse the WHOLE character array            "eulb si yks eht"
 *       2) reverse EACH WORD back to normal             "blue is sky the"
 *       3) compact the spaces with a read/write pointer pair (also trims the ends)
 *
 * STEP 2: EDGE CASES
 *   - leading / trailing / multiple spaces ; a single word ; only spaces (return "")
 *   - a single character ; words separated by many spaces
 *   - regex split(" ") produces EMPTY strings for consecutive spaces: use trim() + split("\\s+") or skip empties
 */
public class Q127_LC0151_ReverseWordsInAString {

    // APPROACH 1: Split, reverse the word list, join.
    // Time O(n)   Space O(n)
    static String splitReverseJoin(String s) {
        String t = s.trim();
        if (t.isEmpty()) return "";
        List<String> words = Arrays.asList(t.split("\\s+"));
        Collections.reverse(words);
        return String.join(" ", words);
    }

    // APPROACH 2: Scan from the END, extract each word, append it (no split/regex).
    // Time O(n)   Space O(n)
    static String backwardScan(String s) {
        StringBuilder sb = new StringBuilder();
        int i = s.length() - 1;
        while (i >= 0) {
            while (i >= 0 && s.charAt(i) == ' ') i--;                  // skip spaces
            if (i < 0) break;
            int end = i;
            while (i >= 0 && s.charAt(i) != ' ') i--;                  // find the word start
            if (sb.length() > 0) sb.append(' ');
            sb.append(s, i + 1, end + 1);
        }
        return sb.toString();
    }

    // APPROACH 3: Push words on a stack/deque as they are scanned; pop to build the result.
    // Time O(n)   Space O(n)
    static String dequeWords(String s) {
        Deque<String> st = new ArrayDeque<>();
        StringBuilder word = new StringBuilder();
        for (int i = 0; i <= s.length(); i++) {
            if (i < s.length() && s.charAt(i) != ' ') word.append(s.charAt(i));
            else if (word.length() > 0) { st.push(word.toString()); word.setLength(0); }
        }
        return String.join(" ", st);                                  // ArrayDeque.push adds at the FRONT: iteration is reversed already
    }

    // APPROACH 4 (OPTIMAL space): In place on a char[]: reverse all, reverse each word, compact spaces.
    // Time O(n)   Space O(1) extra (besides the char[] itself)
    static String inPlace(String s) {
        char[] a = s.toCharArray();
        int n = a.length;
        reverse(a, 0, n - 1);
        int write = 0, i = 0;
        while (i < n) {
            while (i < n && a[i] == ' ') i++;                           // skip leading / repeated spaces
            if (i == n) break;
            if (write > 0) a[write++] = ' ';                            // one separator between words
            int start = write;
            while (i < n && a[i] != ' ') a[write++] = a[i++];           // copy the (still reversed) word
            reverse(a, start, write - 1);                               // restore its letters
        }
        return new String(a, 0, write);
    }

    private static void reverse(char[] a, int l, int r) { while (l < r) { char t = a[l]; a[l++] = a[r]; a[r--] = t; } }

    /*
     * TIPS & TRICKS
     *  - Reverse-the-order-of-words in O(1) space => reverse everything, then reverse each word (the same
     *    "reversal as block swap" trick as rotate array).
     *  - Compaction with two pointers (read / write) removes extra spaces in the same pass.
     *  - Beware split(" ") with consecutive spaces; prefer trim() + split("\\s+") or manual scanning.
     *  - Related: 557 Reverse Words in a String III, 186 Reverse Words II (in-place, single spaces), 189,
     *    344 Reverse String, 345, 443 String Compression (read/write pointers), 2000, 1816.
     */

    public static void main(String[] args) {
        String[] in = {"the sky is blue", "  hello world  ", "a good   example", "word", "   ", "", "a", " a b ", "  multiple   spaces   between  "};
        String[] e = {"blue is sky the", "world hello", "example good a", "word", "", "", "a", "b a", "between spaces multiple"};
        for (int i = 0; i < in.length; i++) {
            ck("splitReverseJoin", in[i], e[i], splitReverseJoin(in[i]));
            ck("backwardScan", in[i], e[i], backwardScan(in[i]));
            ck("dequeWords", in[i], e[i], dequeWords(in[i]));
            ck("inPlace", in[i], e[i], inPlace(in[i]));
        }
        System.out.println("LC 151: all approaches passed");
    }

    private static void ck(String n, String in, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + "(\"" + in + "\") expected \"" + e + "\" got \"" + g + "\""); }
}
