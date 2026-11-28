package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * Q192 | LeetCode 229 - Majority Element II   [Medium]
 * Topics: Array, Hash Table, Sorting, Counting, Boyer-Moore Voting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 229 - Majority Element II)
 *   https://leetcode.com/problems/majority-element-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array of size n, find all elements that appear more than ⌊n / 3⌋ times.
 *
 *   Example 1:
 *
 *   Input: nums = [3,2,3]
 *   Output: [3]
 *
 *   Example 2:
 *
 *   Input: nums = [1]
 *   Output: [1]
 *
 *   Example 3:
 *
 *   Input: nums = [1,2]
 *   Output: [1,2]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 5 * 10^4
 *   - -10^9 <= nums[i] <= 10^9
 *
 *   Follow up: Could you solve the problem in linear time and in O(1) space?
 *
 * PROBLEM
 *   Return all elements that appear MORE THAN floor(n / 3) times. Follow-up: O(n) time and O(1) space.
 *   [3,2,3] -> [3]      [1] -> [1]      [1,2] -> [1,2]      [1,1,1,3,3,2,2,2] -> [1,2]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- generalised BOYER-MOORE voting (at most k-1 candidates for "> n/k")
 *   At most TWO elements can occur more than n/3 times (three of them would need more than n elements). So keep TWO
 *   candidates with TWO counters:
 *       element equals candidate 1 -> count1++
 *       element equals candidate 2 -> count2++
 *       a counter is 0              -> that slot adopts the element
 *       otherwise                   -> count1--, count2-- (the element "cancels" one vote from each of three distinct values)
 *   Survivors are only CANDIDATES - a second pass counts their real frequency and checks > n/3.
 *   (Q-list 169 Majority Element is the k = 2 / one-candidate version.)
 *
 * STEP 2: EDGE CASES
 *   - the two candidates must be DIFFERENT values (check "equals candidate" BEFORE "counter is zero")
 *   - the verification pass is mandatory: [1,2,3] leaves candidates 3 and 2 whose counts are 1 (not > 1)
 *   - n < 3 (threshold 0 or 1) ; all elements equal -> one result ; no majority -> []
 *   - result order is arbitrary
 */
public class Q192_LC0229_MajorityElementII {

    // APPROACH 1: HashMap frequency count.
    // Time O(n)   Space O(n)
    static List<Integer> hashMap(int[] nums) {
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int x : nums) cnt.merge(x, 1, Integer::sum);
        List<Integer> res = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : cnt.entrySet()) if (e.getValue() > nums.length / 3) res.add(e.getKey());
        return res;
    }

    // APPROACH 2: Sort and scan the runs.
    // Time O(n log n)   Space O(1) / O(n)
    static List<Integer> sorting(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < a.length; ) {
            int j = i;
            while (j < a.length && a[j] == a[i]) j++;
            if (j - i > a.length / 3) res.add(a[i]);
            i = j;
        }
        return res;
    }

    // APPROACH 3 (OPTIMAL): Boyer-Moore voting with two candidates + verification pass.
    // Time O(n)   Space O(1)
    static List<Integer> boyerMoore(int[] nums) {
        int c1 = 0, c2 = 1, n1 = 0, n2 = 0;                                // c1 != c2 initially
        for (int x : nums) {
            if (x == c1) n1++;
            else if (x == c2) n2++;
            else if (n1 == 0) { c1 = x; n1 = 1; }
            else if (n2 == 0) { c2 = x; n2 = 1; }
            else { n1--; n2--; }
        }
        n1 = 0;
        n2 = 0;
        for (int x : nums) { if (x == c1) n1++; else if (x == c2) n2++; }   // verify the candidates
        List<Integer> res = new ArrayList<>();
        if (n1 > nums.length / 3) res.add(c1);
        if (n2 > nums.length / 3) res.add(c2);
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Appears more than n/k times" => at most k-1 such values => k-1 candidates in Misra-Gries / Boyer-Moore
     *    voting. Always verify with a second pass.
     *  - Initialise the two candidates to DIFFERENT dummy values and test equality before "counter == 0".
     *  - Streaming / O(1) space => voting; O(n) space is fine => hash map (simplest, least bug-prone).
     *  - Related: 169 Majority Element (k = 2), 2404 Most Frequent Even Element, 347 (Q002), 1150 Check If a Number Is
     *    Majority Element in a Sorted Array, 2824.
     */

    private static List<Integer> sorted(List<Integer> l) { List<Integer> c = new ArrayList<>(l); Collections.sort(c); return c; }

    public static void main(String[] args) {
        int[][] t = {{3, 2, 3}, {1}, {1, 2}, {2, 2, 1, 3}, {1, 1, 1, 3, 3, 2, 2, 2}, {1, 2, 3}, {0, 0, 0}, {1, 2, 1, 2, 3, 4}, {4, 2, 1, 1}, {1, 1, 2, 2, 3, 3, 3, 1}};
        String[] e = {"[3]", "[1]", "[1, 2]", "[2]", "[1, 2]", "[]", "[0]", "[]", "[1]", "[1, 3]"};
        for (int i = 0; i < t.length; i++) {
            ck("hashMap", e[i], sorted(hashMap(t[i])));
            ck("sorting", e[i], sorted(sorting(t[i])));
            ck("boyerMoore", e[i], sorted(boyerMoore(t[i])));
        }
        java.util.Random rnd = new java.util.Random(6);
        for (int it = 0; it < 5000; it++) {
            int[] a = new int[1 + rnd.nextInt(15)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(4);
            ck("random", sorted(hashMap(a)).toString(), sorted(boyerMoore(a)));
        }
        System.out.println("LC 229: all approaches passed");
    }

    private static void ck(String n, String e, List<Integer> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
