package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 5 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * LeetCode 17 - Letter Combinations of a Phone Number   [Medium]
 * Topics: Hash Table, String, Backtracking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 17 - Letter Combinations of a Phone Number)
 *   https://leetcode.com/problems/letter-combinations-of-a-phone-number/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string containing digits from 2-9 inclusive, return all possible letter combinations that the number could
 *   represent. Return the answer in any order.
 *
 *   A mapping of digits to letters (just like on the telephone buttons) is given below. Note that 1 does not map to any
 *   letters.
 *
 *   [image on LeetCode]
 *
 *   Example 1:
 *
 *   Input: digits = "23"
 *   Output: ["ad","ae","af","bd","be","bf","cd","ce","cf"]
 *
 *   Example 2:
 *
 *   Input: digits = "2"
 *   Output: ["a","b","c"]
 *
 *   Constraints:
 *
 *   - 1 <= digits.length <= 4
 *   - digits[i] is a digit in the range ['2', '9'].
 *
 * PROBLEM
 *   Digits 2-9 map to letters like a phone keypad (2:abc 3:def ... 7:pqrs 8:tuv 9:wxyz).
 *   Return all letter strings the digit string can represent. "23" -> ad ae af bd be bf cd ce cf
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Generate ALL combinations, one choice per position" => BACKTRACKING / cartesian product.
 *   Decision tree: level i = digit i, branches = its letters. Leaves = answers.
 *   The output size (3^a * 4^b) is the lower bound on time: no algorithm can beat it.
 *
 * STEP 2: EDGE CASES
 *   - empty input -> EMPTY LIST (not [""])  <- classic bug
 *   - digits 7 and 9 have 4 letters
 *   - single digit
 */
public class C05_LC0017_LetterCombinationsOfPhoneNumber {

    private static final String[] MAP = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};

    // APPROACH 1: Iterative BFS / queue ("grow every partial string by one letter")
    // Time O(4^n * n)   Space O(4^n * n)
    static List<String> iterativeQueue(String digits) {
        if (digits.isEmpty()) return new ArrayList<>();
        Queue<String> q = new LinkedList<>();
        q.add("");
        for (char d : digits.toCharArray()) {
            for (int size = q.size(); size > 0; size--) {
                String prefix = q.poll();
                for (char c : MAP[d - '0'].toCharArray()) q.add(prefix + c);
            }
        }
        return new ArrayList<>(q);
    }

    // APPROACH 2 (OPTIMAL / canonical): Backtracking with a shared StringBuilder
    // choose -> explore -> un-choose. No intermediate string copies; copy only at leaves.
    // Time O(4^n * n)  (n digits; each leaf copies n chars)   Space O(n) recursion (excluding output)
    static List<String> backtracking(String digits) {
        List<String> res = new ArrayList<>();
        if (digits.isEmpty()) return res;
        dfs(digits, 0, new StringBuilder(), res);
        return res;
    }

    private static void dfs(String digits, int idx, StringBuilder cur, List<String> res) {
        if (idx == digits.length()) { res.add(cur.toString()); return; }
        for (char c : MAP[digits.charAt(idx) - '0'].toCharArray()) {
            cur.append(c);                     // choose
            dfs(digits, idx + 1, cur, res);    // explore
            cur.setLength(cur.length() - 1);   // un-choose
        }
    }

    // APPROACH 3: Odometer / mixed-radix counter (no recursion, no queue)
    // Treat positions as digits of a counter, each with its own base = #letters.
    // Time O(4^n * n)   Space O(n)
    static List<String> odometer(String digits) {
        List<String> res = new ArrayList<>();
        int n = digits.length();
        if (n == 0) return res;
        int[] pos = new int[n];
        while (true) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append(MAP[digits.charAt(i) - '0'].charAt(pos[i]));
            res.add(sb.toString());
            int i = n - 1;
            while (i >= 0 && ++pos[i] == MAP[digits.charAt(i) - '0'].length()) pos[i--] = 0;
            if (i < 0) break;
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Backtracking template: if (done) record; for (choice) { choose; recurse; undo; }
     *  - Always handle the empty input explicitly BEFORE the recursion.
     *  - Order of output follows letter order - handy for deterministic tests.
     *  - Same template: 22 Generate Parentheses, 39/40 Combination Sum, 46/47 Permutations,
     *    78/90 Subsets, 79 Word Search, 51 N-Queens, 131 Palindrome Partitioning.
     */

    public static void main(String[] args) {
        String[] in = {"23", "", "2", "7", "79", "234"};
        int[] sizes = {9, 0, 3, 4, 16, 27};
        for (int i = 0; i < in.length; i++) {
            List<String> a = backtracking(in[i]);
            if (a.size() != sizes[i] || new HashSet<>(a).size() != sizes[i]) throw new AssertionError("backtracking " + in[i]);
            if (!a.equals(iterativeQueue(in[i]))) throw new AssertionError("queue " + in[i]);
            if (!a.equals(odometer(in[i]))) throw new AssertionError("odometer " + in[i]);
        }
        if (!backtracking("23").equals(Arrays.asList("ad", "ae", "af", "bd", "be", "bf", "cd", "ce", "cf"))) throw new AssertionError("order");
        System.out.println("LC 17: all approaches passed");
    }
}
