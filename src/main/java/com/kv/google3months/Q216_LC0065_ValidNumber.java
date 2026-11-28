package com.kv.google3months;

import java.util.regex.Pattern;

/**
 * =====================================================================================
 * Q216 | LeetCode 65 - Valid Number   [Hard]
 * Topics: String, Finite State Machine
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 65 - Valid Number)
 *   https://leetcode.com/problems/valid-number/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s, return whether s is a valid number.
 *
 *   For example, all the following are valid numbers: "2", "0089", "-0.1", "+3.14", "4.", "-.9", "2e10", "-90E3", "3e+7",
 *   "+6e-1", "53.5e93", "-123.456e789", while the following are not valid numbers: "abc", "1a", "1e", "e3", "99e2.5", "--
 *   6", "-+3", "95a54e53".
 *
 *   Formally, a valid number is defined using one of the following definitions:
 *
 *   - An integer number followed by an optional exponent.
 *   - A decimal number followed by an optional exponent.
 *
 *   An integer number is defined with an optional sign '-' or '+' followed by digits.
 *
 *   A decimal number is defined with an optional sign '-' or '+' followed by one of the following definitions:
 *
 *   - Digits followed by a dot '.'.
 *   - Digits followed by a dot '.' followed by digits.
 *   - A dot '.' followed by digits.
 *
 *   An exponent is defined with an exponent notation 'e' or 'E' followed by an integer number.
 *
 *   The digits are defined as one or more digits.
 *
 *   Example 1:
 *
 *   Input: s = "0"
 *
 *   Output: true
 *
 *   Example 2:
 *
 *   Input: s = "e"
 *
 *   Output: false
 *
 *   Example 3:
 *
 *   Input: s = "."
 *
 *   Output: false
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 20
 *   - s consists of only English letters (both uppercase and lowercase), digits (0-9), plus '+', minus '-', or dot '.'.
 *
 * PROBLEM
 *   Is the string a valid NUMBER?  number := decimal-or-integer, optionally followed by an exponent.
 *     decimal  : [+-] ( digits "." [digits] | "." digits )         integer : [+-] digits
 *     exponent : (e | E) integer                                    (the exponent part must be an INTEGER)
 *   Valid: "2", "0089", "-0.1", "+3.14", "4.", "-.9", "2e10", "-90E3", "3e+7", "53.5e93"
 *   Invalid: "abc", "1a", "1e", "e3", "99e2.5", "--6", "-+3", "95a54e53", ".", "e", ".e1", "+.", "1 "
 *
 * STEP 1: RECOGNISE THE PATTERN  -- a small FINITE STATE MACHINE (or the equivalent regular expression)
 *   The grammar is regular. Three ways to implement it:
 *     (a) REGEX:      ^[+-]?(\d+\.?\d*|\.\d+)([eE][+-]?\d+)?$           (short; shows you know the grammar)
 *     (b) FLAG SCAN:  walk the characters keeping booleans seenDigit / seenDot / seenExp / seenDigitAfterExp and validate
 *                     each character against them (the common interview solution)
 *     (c) EXPLICIT DFA: states = {start, sign, int digits, dot-after-digits, dot-without-digits, fraction digits, e,
 *                     exp sign, exp digits}; transitions by character class; accept in {int, dot-after-digits, fraction,
 *                     exp digits}. Easiest to extend and to prove correct.
 *
 * STEP 2: EDGE CASES  (24% acceptance - every listed invalid example is a real test)
 *   - "." and "+." (no digits at all) ; "4." and ".5" are valid, "." is not
 *   - a sign only at the start or right after e/E ; a dot only before the exponent ; exponent needs digits after it
 *   - 'e' without digits before or after ; only ONE dot ; only ONE e ; spaces are invalid (even trailing)
 *   - "Infinity"/"NaN" are not valid here (don't rely on Double.parseDouble: it accepts "1d", "0x1p3", "NaN"...)
 */
public class Q216_LC0065_ValidNumber {

    private static final Pattern PATTERN = Pattern.compile("^[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?$");

    // APPROACH 1: Regular expression.
    // Time O(n)   Space O(1)
    static boolean regex(String s) { return PATTERN.matcher(s).matches(); }

    // APPROACH 2: Single pass with boolean flags.
    // Time O(n)   Space O(1)
    static boolean flags(String s) {
        boolean seenDigit = false, seenDot = false, seenExp = false, digitAfterExp = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c) && c <= '9') { seenDigit = true; if (seenExp) digitAfterExp = true; }
            else if (c == '+' || c == '-') { if (i != 0 && s.charAt(i - 1) != 'e' && s.charAt(i - 1) != 'E') return false; }
            else if (c == '.') { if (seenDot || seenExp) return false; seenDot = true; }
            else if (c == 'e' || c == 'E') { if (seenExp || !seenDigit) return false; seenExp = true; digitAfterExp = false; }
            else return false;
        }
        return seenDigit && digitAfterExp;
    }

    // APPROACH 3 (OPTIMAL for clarity/extensibility): Explicit DFA.
    // States: 0 start, 1 sign, 2 integer digits, 3 dot after digits, 4 dot with no digits before, 5 fraction digits,
    //         6 e, 7 exponent sign, 8 exponent digits. Accepting: 2, 3, 5, 8.
    // Time O(n)   Space O(1)
    static boolean dfa(String s) {
        int state = 0;
        for (char c : s.toCharArray()) {
            int type = c >= '0' && c <= '9' ? 0 : (c == '+' || c == '-') ? 1 : c == '.' ? 2 : (c == 'e' || c == 'E') ? 3 : 4;   // digit/sign/dot/exp/other
            state = NEXT[state][type];
            if (state == -1) return false;
        }
        return state == 2 || state == 3 || state == 5 || state == 8;
    }

    //                       digit sign  dot  exp other
    private static final int[][] NEXT = {
        /* 0 start        */ { 2,    1,    4,   -1,  -1},
        /* 1 sign         */ { 2,   -1,    4,   -1,  -1},
        /* 2 int digits   */ { 2,   -1,    3,    6,  -1},
        /* 3 dot w/ digits*/ { 5,   -1,   -1,    6,  -1},
        /* 4 dot no digits*/ { 5,   -1,   -1,   -1,  -1},
        /* 5 fraction     */ { 5,   -1,   -1,    6,  -1},
        /* 6 e            */ { 8,    7,   -1,   -1,  -1},
        /* 7 exp sign     */ { 8,   -1,   -1,   -1,  -1},
        /* 8 exp digits   */ { 8,   -1,   -1,   -1,  -1}
    };

    /*
     * TIPS & TRICKS
     *  - A "validate this format" problem whose grammar is REGULAR => write the DFA table (states x character classes).
     *    It is longer than flags but every cell is a decision you can defend.
     *  - Decide the accepting states by asking "can the string END here?": after int digits, after "4.", after fraction
     *    digits, after exponent digits - NOT after a bare sign, a bare dot, or "e".
     *  - Do not use Double.parseDouble/NumberFormat as the validator (accepts 'd'/'f' suffixes, hex, NaN, ...).
     *  - Related: Q030 8 atoi (a forgiving parser), 468 Validate IP Address, 20, 394 (Q129), 224 (Q120), 2047 Number of
     *    Valid Words in a Sentence.
     */

    public static void main(String[] args) {
        String[] valid = {"2", "0089", "-0.1", "+3.14", "4.", "-.9", "2e10", "-90E3", "3e+7", "+6e-1", "53.5e93", "-123.456e789", "0", ".5", "5.", "1E9", "0e0"};
        String[] invalid = {"abc", "1a", "1e", "e3", "99e2.5", "--6", "-+3", "95a54e53", ".", "e", ".e1", "+.", ".-4", "1 ", "+-1", "1e1.1", "", " ", "+", "-", "1e+", "e", "6e6.5", "1..2", "0e", "4e+"};
        for (String s : valid) {
            ck("regex", s, true, regex(s));
            ck("flags", s, true, flags(s));
            ck("dfa", s, true, dfa(s));
        }
        for (String s : invalid) {
            ck("regex", s, false, regex(s));
            ck("flags", s, false, flags(s));
            ck("dfa", s, false, dfa(s));
        }
        System.out.println("LC 65: all approaches passed");
    }

    private static void ck(String n, String in, boolean e, boolean g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
