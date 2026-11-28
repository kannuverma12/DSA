package com.kv.google3months;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * Q187 | LeetCode 1307 - Verbal Arithmetic Puzzle   [Hard]
 * Topics: Array, Math, String, Backtracking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1307 - Verbal Arithmetic Puzzle)
 *   https://leetcode.com/problems/verbal-arithmetic-puzzle/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an equation, represented by words on the left side and the result on the right side.
 *
 *   You need to check if the equation is solvable under the following rules:
 *
 *   - Each character is decoded as one digit (0 - 9).
 *   - No two characters can map to the same digit.
 *   - Each words[i] and result are decoded as one number without leading zeros.
 *   - Sum of numbers on the left side (words) will equal to the number on the right side (result).
 *
 *   Return true if the equation is solvable, otherwise return false.
 *
 *   Example 1:
 *
 *   Input: words = ["SEND","MORE"], result = "MONEY"
 *   Output: true
 *   Explanation: Map 'S'-> 9, 'E'->5, 'N'->6, 'D'->7, 'M'->1, 'O'->0, 'R'->8, 'Y'->'2'
 *   Such that: "SEND" + "MORE" = "MONEY" ,  9567 + 1085 = 10652
 *
 *   Example 2:
 *
 *   Input: words = ["SIX","SEVEN","SEVEN"], result = "TWENTY"
 *   Output: true
 *   Explanation: Map 'S'-> 6, 'I'->5, 'X'->0, 'E'->8, 'V'->7, 'N'->2, 'T'->1, 'W'->'3', 'Y'->4
 *   Such that: "SIX" + "SEVEN" + "SEVEN" = "TWENTY" ,  650 + 68782 + 68782 = 138214
 *
 *   Example 3:
 *
 *   Input: words = ["LEET","CODE"], result = "POINT"
 *   Output: false
 *   Explanation: There is no possible mapping to satisfy the equation, so we return false.
 *   Note that two different characters cannot map to the same digit.
 *
 *   Constraints:
 *
 *   - 2 <= words.length <= 5
 *   - 1 <= words[i].length, result.length <= 7
 *   - words[i], result contain only uppercase English letters.
 *   - The number of different characters used in the expression is at most 10.
 *
 * PROBLEM
 *   words[] and a result string. Decode the equation  words[0] + words[1] + ... = result  by assigning a DIFFERENT
 *   digit 0-9 to every distinct letter, with no leading zero in any multi-letter word (or the result). Is it
 *   solvable?   ["SEND","MORE"] = "MONEY" -> true (9567 + 1085 = 10652)      ["LEET","CODE"] = "POINT" -> false
 *
 * STEP 1: RECOGNISE THE PATTERN  -- backtracking over letters with a COEFFICIENT (weight) transformation
 *   Turn the whole equation into ONE linear equation: for every letter compute its WEIGHT = (sum of the place values
 *   10^position over all its occurrences in the words) - (the same in the result). The puzzle is solved iff
 *        sum over letters of weight[letter] * digit[letter] == 0
 *   Then it is "assign distinct digits to at most 10 letters" - DFS with a `used` mask, check the sum at the leaf.
 *   10! = 3.6M leaves at worst (cheap with an int sum). Pruning: leading letters cannot be 0.
 *   Naive alternative: evaluate every assignment by building the strings (much slower).
 *
 * STEP 2: EDGE CASES
 *   - more than 10 distinct letters -> false immediately ; leading zeros ("0abc" invalid) but a single-letter word
 *     may be 0
 *   - the result shorter than the longest word -> usually false (the weights catch it automatically)
 *   - same letter in several words ; weights may be negative ; use long for weights (10^7 place values stay int, but
 *     safe)
 */
public class Q187_LC1307_VerbalArithmeticPuzzle {

    // APPROACH 1: Brute force - assign digits, rebuild the numbers as Strings -> long, compare.
    // Time O(10! * L)   Space O(L)    (only used on small instances in tests)
    static boolean naive(String[] words, String result) {
        Set<Character> letters = new HashSet<>();
        for (String w : words) for (char c : w.toCharArray()) letters.add(c);
        for (char c : result.toCharArray()) letters.add(c);
        if (letters.size() > 10) return false;
        char[] ls = new char[letters.size()];
        int idx = 0;
        for (char c : letters) ls[idx++] = c;
        return assign(ls, 0, new int[26], new boolean[10], words, result);
    }

    private static boolean assign(char[] ls, int k, int[] digit, boolean[] used, String[] words, String result) {
        if (k == ls.length) {
            long sum = 0;
            for (String w : words) { if (w.length() > 1 && digit[w.charAt(0) - 'A'] == 0) return false; sum += value(w, digit); }
            if (result.length() > 1 && digit[result.charAt(0) - 'A'] == 0) return false;
            return sum == value(result, digit);
        }
        for (int d = 0; d <= 9; d++) {
            if (used[d]) continue;
            used[d] = true;
            digit[ls[k] - 'A'] = d;
            if (assign(ls, k + 1, digit, used, words, result)) return true;
            used[d] = false;
        }
        return false;
    }

    private static long value(String w, int[] digit) {
        long v = 0;
        for (char c : w.toCharArray()) v = v * 10 + digit[c - 'A'];
        return v;
    }

    // APPROACH 2 (OPTIMAL): Weight per letter, DFS over letters with a used-digits mask.
    // Time O(10!)   Space O(10)
    static boolean weights(String[] words, String result) {
        Map<Character, Long> weight = new HashMap<>();
        Set<Character> leading = new HashSet<>();
        for (String w : words) accumulate(w, 1, weight, leading);
        accumulate(result, -1, weight, leading);
        if (weight.size() > 10) return false;
        char[] ls = new char[weight.size()];
        long[] w = new long[ls.length];
        boolean[] noZero = new boolean[ls.length];
        int i = 0;
        for (Map.Entry<Character, Long> e : weight.entrySet()) { ls[i] = e.getKey(); w[i] = e.getValue(); noZero[i] = leading.contains(e.getKey()); i++; }
        return dfs(w, noZero, 0, 0L, 0);
    }

    private static void accumulate(String s, int sign, Map<Character, Long> weight, Set<Character> leading) {
        long place = 1;
        for (int i = s.length() - 1; i >= 0; i--) { weight.merge(s.charAt(i), sign * place, Long::sum); place *= 10; }
        if (s.length() > 1) leading.add(s.charAt(0));
    }

    private static boolean dfs(long[] w, boolean[] noZero, int k, long sum, int usedMask) {
        if (k == w.length) return sum == 0;
        for (int d = 0; d <= 9; d++) {
            if ((usedMask >> d & 1) == 1 || (d == 0 && noZero[k])) continue;
            if (dfs(w, noZero, k + 1, sum + w[k] * d, usedMask | (1 << d))) return true;
        }
        return false;
    }

    /*
     * TIPS & TRICKS
     *  - Cryptarithms: collapse the equation into per-letter WEIGHTS (place value, + for addends, - for the result);
     *    the goal becomes sum(weight * digit) == 0, which is trivial to check at a leaf.
     *  - Leading letters of multi-letter words forbid digit 0 ; single-letter words may be 0.
     *  - More than 10 letters => impossible. Further speed-ups: column-by-column propagation with carries, or sorting
     *    letters by |weight| for better pruning.
     *  - Related: 17 (Q009), 51 (Q058), 37 Sudoku Solver, 79 (Q096), 22, 282 Expression Add Operators, 1239.
     */

    public static void main(String[] args) {
        String[][] w = {{"SEND", "MORE"}, {"SIX", "SEVEN", "SEVEN"}, {"THIS", "IS", "TOO"}, {"LEET", "CODE"}, {"A", "B"}, {"AB", "BA"}, {"A"}, {"AAAAAAAAAAAA", "B"}};
        String[] r = {"MONEY", "TWENTY", "FUNNY", "POINT", "A", "AAA", "A", "ABCDEFGHIJK"};
        boolean[] e = {true, true, true, false, true, false, true, false};
        for (int i = 0; i < w.length; i++) {
            if (distinctLetters(w[i], r[i]) <= 8) ck("naive", e[i], naive(w[i], r[i]));
            ck("weights", e[i], weights(w[i], r[i]));
        }
        System.out.println("LC 1307: all approaches passed");
    }

    private static int distinctLetters(String[] words, String result) {
        Set<Character> letters = new HashSet<>();
        for (String s : words) for (char c : s.toCharArray()) letters.add(c);
        for (char c : result.toCharArray()) letters.add(c);
        return letters.size();
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
