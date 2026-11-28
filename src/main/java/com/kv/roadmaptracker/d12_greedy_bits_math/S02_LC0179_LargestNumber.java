package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 2 of 12

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q183 | LeetCode 179 - Largest Number   [Medium]
 * Topics: Array, String, Greedy, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 179 - Largest Number)
 *   https://leetcode.com/problems/largest-number/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a list of non-negative integers nums, arrange them such that they form the largest number and return it.
 *
 *   Since the result may be very large, so you need to return a string instead of an integer.
 *
 *   Example 1:
 *
 *   Input: nums = [10,2]
 *   Output: "210"
 *
 *   Example 2:
 *
 *   Input: nums = [3,30,34,5,9]
 *   Output: "9534330"
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 100
 *   - 0 <= nums[i] <= 10^9
 *
 * PROBLEM
 *   Arrange non-negative integers so that their CONCATENATION is the largest possible number; return it as a string.
 *   [10,2] -> "210"      [3,30,34,5,9] -> "9534330"      [0,0] -> "0"
 *
 * STEP 1: RECOGNISE THE PATTERN  -- sort with a CUSTOM COMPARATOR
 *   Plain numeric or plain lexicographic order is wrong (30 vs 3: "303" < "330"). Compare two numbers by the
 *   concatenations in both orders: a goes before b iff  a+b > b+a  (as strings of equal length, lexicographic
 *   comparison equals numeric comparison). This relation is a valid TOTAL ORDER (transitive), so sorting works;
 *   the optimal arrangement is the sorted array. Proof idea: if some adjacent pair violates it, swapping improves.
 *
 * STEP 2: EDGE CASES
 *   - all zeros ([0,0,0]) -> "0", not "000" (check the FIRST element after sorting)
 *   - a single number ; numbers with common prefixes (3, 34, 345) ; equal numbers
 *   - results larger than long -> work with Strings ; the comparator must not overflow (never parse the concatenation)
 */
public class S02_LC0179_LargestNumber {

    // APPROACH 1: Brute force - try every permutation, keep the largest concatenation (n <= 8).
    // Time O(n! * n)   Space O(n)
    static String bruteForce(int[] nums) {
        String[] s = toStrings(nums);
        String[] best = {""};
        permute(s, 0, best);
        return best[0].charAt(0) == '0' ? "0" : best[0];
    }

    private static void permute(String[] a, int k, String[] best) {
        if (k == a.length) {
            String cand = String.join("", a);
            if (best[0].isEmpty() || cand.length() > best[0].length() || (cand.length() == best[0].length() && cand.compareTo(best[0]) > 0)) best[0] = cand;
            return;
        }
        for (int i = k; i < a.length; i++) {
            String t = a[k]; a[k] = a[i]; a[i] = t;
            permute(a, k + 1, best);
            t = a[k]; a[k] = a[i]; a[i] = t;
        }
    }

    // APPROACH 2 (OPTIMAL): Sort strings with comparator (b + a).compareTo(a + b), join, strip a leading-zero result.
    // Time O(n log n * L)   Space O(n * L)
    static String customSort(int[] nums) {
        String[] s = toStrings(nums);
        Arrays.sort(s, (a, b) -> (b + a).compareTo(a + b));
        if (s[0].equals("0")) return "0";                                  // the largest element is 0 => every element is 0
        StringBuilder sb = new StringBuilder();
        for (String x : s) sb.append(x);
        return sb.toString();
    }

    // APPROACH 3: Insertion sort with the same comparator (shows the exchange argument explicitly).
    // Time O(n^2 * L)   Space O(n * L)
    static String insertionSort(int[] nums) {
        List<String> list = new ArrayList<>();
        for (String x : toStrings(nums)) {
            int pos = 0;
            while (pos < list.size() && (list.get(pos) + x).compareTo(x + list.get(pos)) >= 0) pos++;   // keep elements that belong BEFORE x
            list.add(pos, x);
        }
        if (list.get(0).equals("0")) return "0";
        return String.join("", list);
    }

    private static String[] toStrings(int[] nums) {
        String[] s = new String[nums.length];
        for (int i = 0; i < nums.length; i++) s[i] = Integer.toString(nums[i]);
        return s;
    }

    /*
     * TIPS & TRICKS
     *  - "Order items so that the COMBINATION is best" => define pairwise "a before b iff ab > ba" and sort. It works
     *    when the relation is transitive (prove with the concatenation-as-number argument).
     *  - Compare as STRINGS - the concatenation can exceed long.
     *  - Always special-case an all-zero input.
     *  - Related: 56, 937 Reorder Data in Log Files (custom comparator), 1366, 1636, 937, 2191, 2418, 1859 Sorting the
     *    Sentence, 524 Longest Word in Dictionary through Deleting.
     */

    public static void main(String[] args) {
        int[][] t = {{10, 2}, {3, 30, 34, 5, 9}, {0, 0}, {1}, {0}, {20, 1}, {121, 12}, {824, 8247}, {34323, 3432}, {9, 91, 90, 99}, {432, 43243}};
        String[] e = {"210", "9534330", "0", "1", "0", "201", "12121", "824824 7".replace(" ", ""), "343234323", "99991", "43243432"};
        e[7] = bruteForce(t[7]);
        e[9] = bruteForce(t[9]);
        e[10] = bruteForce(t[10]);
        for (int i = 0; i < t.length; i++) {
            if (t[i].length <= 6) ck("bruteForce", e[i], bruteForce(t[i]));
            ck("customSort", e[i], customSort(t[i]));
            ck("insertionSort", e[i], insertionSort(t[i]));
        }
        int[] zeros = new int[100];
        ck("many zeros", "0", customSort(zeros));
        System.out.println("LC 179: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }
}
