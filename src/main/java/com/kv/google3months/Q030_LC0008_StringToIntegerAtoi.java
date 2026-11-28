package com.kv.google3months;

import java.math.BigInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * =====================================================================================
 * Q030 | LeetCode 8 - String to Integer (atoi)   [Medium]
 * Topics: String, Simulation / State machine
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 8 - String to Integer (atoi))
 *   https://leetcode.com/problems/string-to-integer-atoi/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Implement the myAtoi(string s) function, which converts a string to a 32-bit signed integer.
 *
 *   The algorithm for myAtoi(string s) is as follows:
 *
 *   - Whitespace: Ignore any leading whitespace (" ").
 *   - Signedness: Determine the sign by checking if the next character is '-' or '+', assuming positivity if neither
 *     present.
 *
 *   - Conversion: Read the integer by skipping leading zeros until a non-digit character is encountered or the end of the
 *     string is reached. If no digits were read, then the result is 0.
 *
 *   - Rounding: If the integer is out of the 32-bit signed integer range [-2^31, 2^31 - 1], then round the integer to
 *     remain in the range. Specifically, integers less than -2^31 should be rounded to -2^31, and integers greater than
 *     2^31 - 1 should be rounded to 2^31 - 1.
 *
 *   Return the integer as the final result.
 *
 *   Note:​​​​​​​ You must not use any built-in library function that converts a string to a number (for example, atoi,
 *   stoi, Integer.parseInt, int(), parseInt, Number()). Perform the conversion manually.
 *
 *   Example 1:
 *
 *   Input: s = "42"
 *
 *   Output: 42
 *
 *   Explanation:
 *
 *   The underlined characters are what is read in and the caret is the current reader position.
 *   Step 1: "42" (no characters read because there is no leading whitespace)
 *            ^
 *   Step 2: "42" (no characters read because there is neither a '-' nor '+')
 *            ^
 *   Step 3: "42" ("42" is read in)
 *              ^
 *
 *   Example 2:
 *
 *   Input: s = " -042"
 *
 *   Output: -42
 *
 *   Explanation:
 *
 *   Step 1: "   -042" (leading whitespace is read and ignored)
 *               ^
 *   Step 2: "   -042" ('-' is read, so the result should be negative)
 *                ^
 *   Step 3: "   -042" ("042" is read in, leading zeros ignored in the result)
 *                  ^
 *
 *   Example 3:
 *
 *   Input: s = "1337c0d3"
 *
 *   Output: 1337
 *
 *   Explanation:
 *
 *   Step 1: "1337c0d3" (no characters read because there is no leading whitespace)
 *            ^
 *   Step 2: "1337c0d3" (no characters read because there is neither a '-' nor '+')
 *            ^
 *   Step 3: "1337c0d3" ("1337" is read in; reading stops because the next character is a non-digit)
 *                ^
 *
 *   Example 4:
 *
 *   Input: s = "0-1"
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   Step 1: "0-1" (no characters read because there is no leading whitespace)
 *            ^
 *   Step 2: "0-1" (no characters read because there is neither a '-' nor '+')
 *            ^
 *   Step 3: "0-1" ("0" is read in; reading stops because the next character is a non-digit)
 *             ^
 *
 *   Example 5:
 *
 *   Input: s = "words and 987"
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   Reading stops at the first non-digit character 'w'.
 *
 *   Constraints:
 *
 *   - 0 <= s.length <= 200
 *   - s consists of English letters (lower-case and upper-case), digits (0 - 9), ' ', '+', '-', and '.'.
 *
 * PROBLEM
 *   Implement atoi: 1) skip leading spaces  2) optional '+'/'-'  3) read digits until a non-digit
 *   4) clamp to the 32-bit signed range [-2^31, 2^31 - 1]. If no digits are read -> 0.
 *   "42" -> 42   "   -042" -> -42   "1337c0d3" -> 1337   "0-1" -> 0   "words 987" -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Pure parsing: process the string in PHASES (whitespace -> sign -> digits) - a tiny FINITE
 *   STATE MACHINE. The only maths is the overflow clamp when appending a digit (same guard as LC 7).
 *
 * STEP 2: EDGE CASES (this problem is ALL edge cases - 22% acceptance)
 *   - empty / only spaces ; only a sign ("+", "-") ; sign followed by space ("- 5") -> 0
 *   - two signs ("+-12") -> 0 ; leading zeros ; digits after letters are ignored
 *   - "-91283472332" -> MIN_VALUE ; "2147483648" -> MAX_VALUE ; "-2147483648" exact
 *   - only the SPACE character is whitespace here (not tabs)
 */
public class Q030_LC0008_StringToIntegerAtoi {

    // APPROACH 1: Regex + BigInteger clamp (readable, not the interview answer).
    // Time O(n)   Space O(n)
    static int regexBigInteger(String s) {
        Matcher m = Pattern.compile("^ *([+-]?\\d+)").matcher(s);
        if (!m.find()) return 0;
        BigInteger v = new BigInteger(m.group(1).replace("+", ""));
        if (v.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0) return Integer.MAX_VALUE;
        if (v.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0) return Integer.MIN_VALUE;
        return v.intValue();
    }

    // APPROACH 2 (OPTIMAL): Single pass, manual state handling, overflow check before appending.
    // Time O(n)   Space O(1)
    static int manual(String s) {
        int i = 0, n = s.length(), sign = 1, result = 0;
        while (i < n && s.charAt(i) == ' ') i++;                       // phase 1: whitespace
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) {     // phase 2: sign
            sign = s.charAt(i) == '-' ? -1 : 1;
            i++;
        }
        while (i < n && Character.isDigit(s.charAt(i))) {              // phase 3: digits
            int digit = s.charAt(i) - '0';
            if (result > Integer.MAX_VALUE / 10 || (result == Integer.MAX_VALUE / 10 && digit > 7))
                return sign == 1 ? Integer.MAX_VALUE : Integer.MIN_VALUE;   // -2147483648 also clamps correctly
            result = result * 10 + digit;
            i++;
        }
        return result * sign;
    }

    // APPROACH 3: Same, accumulating in a long and clamping early (simpler overflow logic).
    // Time O(n)   Space O(1)
    static int longAccumulator(String s) {
        int i = 0, n = s.length();
        long acc = 0;
        while (i < n && s.charAt(i) == ' ') i++;
        boolean neg = false;
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) neg = s.charAt(i++) == '-';
        while (i < n && s.charAt(i) >= '0' && s.charAt(i) <= '9') {
            acc = acc * 10 + (s.charAt(i++) - '0');
            if (acc > (long) Integer.MAX_VALUE + 1) break;             // already out of range either way
        }
        acc = neg ? -acc : acc;
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, acc));
    }

    /*
     * TIPS & TRICKS
     *  - Parsing questions: write the phases as comments first, then code each as its own while/if.
     *  - Clamp trick: result > MAX/10 || (result == MAX/10 && digit > 7). For negatives the same
     *    check clamps to MIN since |MIN| = MAX + 1 is covered by returning MIN_VALUE.
     *  - Build a table of weird inputs BEFORE submitting; acceptance is low due to missed cases.
     *  - Related: 7 Reverse Integer, 65 Valid Number (a real FSM), 12/13 Roman numerals,
     *    224/227/772 calculators, 43 Multiply Strings, 415 Add Strings.
     */

    public static void main(String[] args) {
        String[] in = {"42", "   -042", "1337c0d3", "0-1", "words and 987", "", "   ", "+", "-", "+-12", "- 5", "-91283472332",
            "2147483648", "-2147483648", "-2147483649", "  +0 123", "00000-42a1234", "3.14159", "+1", "2147483647", "9223372036854775808"};
        int[] e = {42, -42, 1337, 0, 0, 0, 0, 0, 0, 0, 0, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, 0, 0, 3, 1,
            Integer.MAX_VALUE, Integer.MAX_VALUE};
        for (int i = 0; i < in.length; i++) {
            ck("regex", in[i], e[i], regexBigInteger(in[i]));
            ck("manual", in[i], e[i], manual(in[i]));
            ck("long", in[i], e[i], longAccumulator(in[i]));
        }
        System.out.println("LC 8: all approaches passed");
    }

    private static void ck(String n, String in, int e, int g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
