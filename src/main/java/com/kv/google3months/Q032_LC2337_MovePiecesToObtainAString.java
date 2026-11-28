package com.kv.google3months;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q032 | LeetCode 2337 - Move Pieces to Obtain a String   [Medium]
 * Topics: Two Pointers, String
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2337 - Move Pieces to Obtain a String)
 *   https://leetcode.com/problems/move-pieces-to-obtain-a-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given two strings start and target, both of length n. Each string consists only of the characters 'L', 'R',
 *   and '_' where:
 *
 *   - The characters 'L' and 'R' represent pieces, where a piece 'L' can move to the left only if there is a blank space
 *     directly to its left, and a piece 'R' can move to the right only if there is a blank space directly to its right.
 *
 *   - The character '_' represents a blank space that can be occupied by any of the 'L' or 'R' pieces.
 *
 *   Return true if it is possible to obtain the string target by moving the pieces of the string start any number of
 *   times. Otherwise, return false.
 *
 *   Example 1:
 *
 *   Input: start = "_L__R__R_", target = "L______RR"
 *   Output: true
 *   Explanation: We can obtain the string target from start by doing the following moves:
 *   - Move the first piece one step to the left, start becomes equal to "L___R__R_".
 *   - Move the last piece one step to the right, start becomes equal to "L___R___R".
 *   - Move the second piece three steps to the right, start becomes equal to "L______RR".
 *   Since it is possible to get the string target from start, we return true.
 *
 *   Example 2:
 *
 *   Input: start = "R_L_", target = "__LR"
 *   Output: false
 *   Explanation: The 'R' piece in the string start can move one step to the right to obtain "_RL_".
 *   After that, no pieces can move anymore, so it is impossible to obtain the string target from start.
 *
 *   Example 3:
 *
 *   Input: start = "_R", target = "R_"
 *   Output: false
 *   Explanation: The piece in the string start can move only to the right, so it is impossible to obtain the string target
 *   from start.
 *
 *   Constraints:
 *
 *   - n == start.length == target.length
 *   - 1 <= n <= 10^5
 *   - start and target consist of the characters 'L', 'R', and '_'.
 *
 * PROBLEM
 *   start and target consist of 'L', 'R' and '_' (blank). An 'L' may move LEFT into an adjacent
 *   blank; an 'R' may move RIGHT into an adjacent blank. Pieces never jump over each other.
 *   Can start be transformed into target?   "_L__R__R_" -> "L______RR" = true
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Pieces can never cross each other, so the ORDER of the non-blank letters is invariant.
 *   For the i-th piece (same letter in both strings):
 *       'L' needs target position <= start position (can only go left)
 *       'R' needs target position >= start position (can only go right)
 *   => match the pieces pairwise with TWO POINTERS skipping blanks.
 *
 * STEP 2: EDGE CASES
 *   - different lengths (impossible by constraints) / different numbers of pieces
 *   - no pieces at all ("___" vs "___") -> true
 *   - same letters but wrong order ("LR" vs "RL") -> false
 *   - L must not move right, R must not move left
 */
public class Q032_LC2337_MovePiecesToObtainAString {

    // APPROACH 1: Collect (letter, index) lists for both strings and compare pairwise.
    // Time O(n)   Space O(n)
    static boolean collectAndCompare(String start, String target) {
        List<int[]> a = pieces(start), b = pieces(target);
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            int[] x = a.get(i), y = b.get(i);
            if (x[0] != y[0]) return false;                          // order/letter invariant
            if (x[0] == 'L' && y[1] > x[1]) return false;            // L cannot move right
            if (x[0] == 'R' && y[1] < x[1]) return false;            // R cannot move left
        }
        return true;
    }

    private static List<int[]> pieces(String s) {
        List<int[]> res = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) != '_') res.add(new int[] {s.charAt(i), i});
        return res;
    }

    // APPROACH 2 (OPTIMAL): Two pointers, no extra lists.
    // Time O(n)   Space O(1)
    static boolean twoPointers(String start, String target) {
        int n = start.length(), i = 0, j = 0;
        while (i < n || j < n) {
            while (i < n && start.charAt(i) == '_') i++;
            while (j < n && target.charAt(j) == '_') j++;
            if (i == n || j == n) return i == n && j == n;           // piece counts must match
            if (start.charAt(i) != target.charAt(j)) return false;
            if (start.charAt(i) == 'L' && i < j) return false;       // L moves only left: j <= i
            if (start.charAt(i) == 'R' && i > j) return false;       // R moves only right: j >= i
            i++;
            j++;
        }
        return true;
    }

    /*
     * TIPS & TRICKS
     *  - "Elements can't pass each other" => relative ORDER is invariant => compare sequences with
     *    two pointers, then validate per-element movement constraints.
     *  - Skip filler characters ('_') with inner while loops; end-of-string check at the same time.
     *  - Related: 777 Swap Adjacent in LR String (same idea), 2410, 392 Is Subsequence, 844, 986.
     */

    public static void main(String[] args) {
        String[][] t = {{"_L__R__R_", "L______RR"}, {"R_L_", "__LR"}, {"_R", "R_"}, {"___", "___"}, {"LR", "RL"},
            {"L_", "_L"}, {"_L", "L_"}, {"R__L", "_R_L"}, {"LL_R", "L_LR"}};
        boolean[] e = {true, false, false, true, false, false, true, true, false};
        for (int i = 0; i < t.length; i++) {
            ck("collect", e[i], collectAndCompare(t[i][0], t[i][1]));
            ck("twoPointers", e[i], twoPointers(t[i][0], t[i][1]));
        }
        System.out.println("LC 2337: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
