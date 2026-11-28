package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q196 | LeetCode 12 - Integer to Roman   [Medium]
 * Topics: Hash Table, Math, String
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 12 - Integer to Roman)
 *   https://leetcode.com/problems/integer-to-roman/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Seven different symbols represent Roman numerals with the following values:
 *
 *   			Symbol
 *   			Value
 *
 *   			I
 *   			1
 *
 *   			V
 *   			5
 *
 *   			X
 *   			10
 *
 *   			L
 *   			50
 *
 *   			C
 *   			100
 *
 *   			D
 *   			500
 *
 *   			M
 *   			1000
 *
 *   Roman numerals are formed by appending the conversions of decimal place values from highest to lowest. Converting a
 *   decimal place value into a Roman numeral has the following rules:
 *
 *   - If the value does not start with 4 or 9, select the symbol of the maximal value that can be subtracted from the
 *     input, append that symbol to the result, subtract its value, and convert the remainder to a Roman numeral.
 *
 *   - If the value starts with 4 or 9 use the subtractive form representing one symbol subtracted from the following
 *     symbol, for example, 4 is 1 (I) less than 5 (V): IV and 9 is 1 (I) less than 10 (X): IX. Only the following
 *     subtractive forms are used: 4 (IV), 9 (IX), 40 (XL), 90 (XC), 400 (CD) and 900 (CM).
 *
 *   - Only powers of 10 (I, X, C, M) can be appended consecutively at most 3 times to represent multiples of 10. You
 *     cannot append 5 (V), 50 (L), or 500 (D) multiple times. If you need to append a symbol 4 times use the subtractive
 *     form.
 *
 *   Given an integer, convert it to a Roman numeral.
 *
 *   Example 1:
 *
 *   Input: num = 3749
 *
 *   Output: "MMMDCCXLIX"
 *
 *   Explanation:
 *
 *   3000 = MMM as 1000 (M) + 1000 (M) + 1000 (M)
 *    700 = DCC as 500 (D) + 100 (C) + 100 (C)
 *     40 = XL as 10 (X) less of 50 (L)
 *      9 = IX as 1 (I) less of 10 (X)
 *   Note: 49 is not 1 (I) less of 50 (L) because the conversion is based on decimal places
 *
 *   Example 2:
 *
 *   Input: num = 58
 *
 *   Output: "LVIII"
 *
 *   Explanation:
 *
 *   50 = L
 *    8 = VIII
 *
 *   Example 3:
 *
 *   Input: num = 1994
 *
 *   Output: "MCMXCIV"
 *
 *   Explanation:
 *
 *   1000 = M
 *    900 = CM
 *     90 = XC
 *      4 = IV
 *
 *   Constraints:
 *
 *   - 1 <= num <= 3999
 *
 * PROBLEM
 *   Convert an integer 1..3999 to a Roman numeral. Symbols: I=1 V=5 X=10 L=50 C=100 D=500 M=1000. Subtractive forms:
 *   IV=4 IX=9 XL=40 XC=90 CD=400 CM=900.   3 -> "III"   58 -> "LVIII"   1994 -> "MCMXCIV"
 *
 * STEP 1: RECOGNISE THE PATTERN  -- GREEDY over an ordered value table that INCLUDES the subtractive pairs
 *   Roman numerals are a greedy decomposition when the table lists all 13 "digits":
 *       1000 M, 900 CM, 500 D, 400 CD, 100 C, 90 XC, 50 L, 40 XL, 10 X, 9 IX, 5 V, 4 IV, 1 I
 *   From the largest value down: while num >= value, append the symbol and subtract. Alternatively split the number
 *   into its DECIMAL DIGITS and look each digit up in a precomputed table (thousands / hundreds / tens / ones), which
 *   needs no loops over the value list.
 *
 * STEP 2: EDGE CASES
 *   - 4 / 9 / 40 / 90 / 400 / 900 (the subtractive forms) ; 3999 (MMMCMXCIX) ; 1000, 2000 ; numbers with zero digits
 *     (1004 -> MIV)
 *   - without the pair entries in the table the greedy gives IIII instead of IV
 *   - validate by converting back (Roman -> int) over the whole range
 */
public class Q196_LC0012_IntegerToRoman {

    private static final int[] VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] SYMBOLS = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    // APPROACH 1 (OPTIMAL, canonical): Greedy over the 13-entry value table.
    // Time O(1) (bounded by 3999: at most ~15 symbols)   Space O(1)
    static String greedy(int num) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < VALUES.length && num > 0; i++)
            while (num >= VALUES[i]) { sb.append(SYMBOLS[i]); num -= VALUES[i]; }
        return sb.toString();
    }

    // APPROACH 2: Digit-by-digit lookup tables (thousands, hundreds, tens, ones) - no loop over the values.
    // Time O(1)   Space O(1)
    private static final String[] THOUSANDS = {"", "M", "MM", "MMM"};
    private static final String[] HUNDREDS = {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"};
    private static final String[] TENS = {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"};
    private static final String[] ONES = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};

    static String digitTables(int num) {
        return THOUSANDS[num / 1000] + HUNDREDS[num % 1000 / 100] + TENS[num % 100 / 10] + ONES[num % 10];
    }

    // APPROACH 3: Naive repeated-symbol construction WITHOUT the subtractive pairs, then patch (IIII -> IV ...). Shows
    // why the table must contain the pairs - not recommended.
    // Time O(1)   Space O(1)
    static String naiveThenPatch(int num) {
        int[] v = {1000, 500, 100, 50, 10, 5, 1};
        String[] s = {"M", "D", "C", "L", "X", "V", "I"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.length; i++) while (num >= v[i]) { sb.append(s[i]); num -= v[i]; }
        return sb.toString().replace("DCCCC", "CM").replace("CCCC", "CD").replace("LXXXX", "XC").replace("XXXX", "XL").replace("VIIII", "IX").replace("IIII", "IV");
    }

    // Reverse conversion (used as the test oracle): subtract a symbol that precedes a larger one.
    static int romanToInt(String r) {
        Map<Character, Integer> val = new HashMap<>();
        val.put('I', 1); val.put('V', 5); val.put('X', 10); val.put('L', 50); val.put('C', 100); val.put('D', 500); val.put('M', 1000);
        int total = 0;
        for (int i = 0; i < r.length(); i++) {
            int v = val.get(r.charAt(i));
            total += i + 1 < r.length() && v < val.get(r.charAt(i + 1)) ? -v : v;
        }
        return total;
    }

    /*
     * TIPS & TRICKS
     *  - Greedy works when the "coin system" is canonical: add the SUBTRACTIVE pairs (CM, CD, XC, XL, IX, IV) as extra
     *    coins in descending order.
     *  - Digit tables turn the conversion into 4 constant-time lookups; great when the range is small and fixed.
     *  - Always test with the inverse function over the entire range (1..3999 is only 3999 values).
     *  - Related: 13 Roman to Integer (scan with the "smaller before larger => subtract" rule), 273 Integer to English
     *    Words, 168 Excel Sheet Column Title, 12/13 pair, 166, 8 (Q030).
     */

    public static void main(String[] args) {
        int[] nums = {3, 58, 1994, 3999, 4, 9, 40, 90, 400, 900, 1000, 1004, 2024, 14, 49, 1};
        String[] e = {"III", "LVIII", "MCMXCIV", "MMMCMXCIX", "IV", "IX", "XL", "XC", "CD", "CM", "M", "MIV", "MMXXIV", "XIV", "XLIX", "I"};
        for (int i = 0; i < nums.length; i++) {
            ck("greedy", e[i], greedy(nums[i]));
            ck("digitTables", e[i], digitTables(nums[i]));
            ck("naiveThenPatch", e[i], naiveThenPatch(nums[i]));
        }
        for (int n = 1; n <= 3999; n++) {                                  // exhaustive round trip
            String g = greedy(n);
            if (romanToInt(g) != n) throw new AssertionError("round trip failed for " + n + " -> " + g);
            if (!g.equals(digitTables(n))) throw new AssertionError("digitTables differs at " + n);
        }
        System.out.println("LC 12: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }
}
