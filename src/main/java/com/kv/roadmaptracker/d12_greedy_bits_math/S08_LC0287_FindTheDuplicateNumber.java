package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 8 of 12

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * Q059 | LeetCode 287 - Find the Duplicate Number   [Medium]
 * Topics: Array, Two Pointers (Floyd), Binary Search, Bit Manipulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 287 - Find the Duplicate Number)
 *   https://leetcode.com/problems/find-the-duplicate-number/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers nums containing n + 1 integers where each integer is in the range [1, n] inclusive.
 *
 *   There is only one repeated number in nums, return this repeated number.
 *
 *   You must solve the problem without modifying the array nums and using only constant extra space.
 *
 *   Example 1:
 *
 *   Input: nums = [1,3,4,2,2]
 *   Output: 2
 *
 *   Example 2:
 *
 *   Input: nums = [3,1,3,4,2]
 *   Output: 3
 *
 *   Example 3:
 *
 *   Input: nums = [3,3,3,3,3]
 *   Output: 3
 *
 *   Constraints:
 *
 *   - 1 <= n <= 10^5
 *   - nums.length == n + 1
 *   - 1 <= nums[i] <= n
 *   - All the integers in nums appear only once except for precisely one integer which appears two or more times.
 *
 *   Follow up:
 *
 *   - How can we prove that at least one duplicate number must exist in nums?
 *   - Can you solve the problem in linear runtime complexity?
 *
 * PROBLEM
 *   nums has n + 1 integers, each in [1, n]; exactly ONE value repeats (possibly many times). Find it
 *   WITHOUT modifying the array and using O(1) extra space.   [1,3,4,2,2] -> 2    [3,1,3,4,2] -> 3
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the constraints are the hint
 *   n + 1 numbers into n slots => PIGEONHOLE. Values in [1, n] are valid INDICES, so treat i -> nums[i]
 *   as a linked list / functional graph. Two indices pointing to the same next index create a CYCLE,
 *   and the cycle ENTRANCE is the duplicate value => FLOYD'S TORTOISE AND HARE (same as LC 142).
 *   Other ways (each with a different cost / constraint trade-off):
 *     sort (modifies), hash set (O(n) space), binary search on the VALUE using counting (pigeonhole),
 *     bit counting, negative marking (modifies).
 *
 * STEP 2: EDGE CASES
 *   - duplicate appears more than twice ([2,2,2,2,2])
 *   - duplicate is the smallest/largest ; n = 1 ([1,1])
 *   - 0 never appears, so index 0 is the entry point of the "list" (nums[0] is never 0)
 *   - Floyd phase 2: restart one pointer from the START, move both at speed 1
 */
public class S08_LC0287_FindTheDuplicateNumber {

    // APPROACH 1: Brute force - compare every pair.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a) {
        for (int i = 0; i < a.length; i++) 
            for (int j = i + 1; j < a.length; j++) 
                if (a[i] == a[j]) 
                    return a[i];
        return -1;
    }

    // APPROACH 2: Sort a copy and compare neighbours (does not modify the original).
    // Time O(n log n)   Space O(n)
    static int sorting(int[] a) {
        int[] c = a.clone();
        Arrays.sort(c);
        for (int i = 1; i < c.length; i++) 
            if (c[i] == c[i - 1]) return c[i];
        return -1;
    }

    // APPROACH 3: HashSet of seen values.
    // Time O(n)   Space O(n)
    static int hashSet(int[] a) {
        Set<Integer> seen = new HashSet<>();
        for (int x : a) if (!seen.add(x)) return x;
        return -1;
    }

    // APPROACH 4: Binary search on the VALUE range [1, n] using the pigeonhole principle.
    // If count(values <= mid) > mid, the duplicate is in [1, mid]; else in (mid, n].
    // Time O(n log n)   Space O(1)
    static int binarySearchOnValue(int[] a) {
        int lo = 1, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2, cnt = 0;
            for (int x : a)
                if (x <= mid) cnt++;
            if (cnt > mid) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // APPROACH 5 (OPTIMAL): Floyd's cycle detection on the functional graph i -> nums[i].
    // Phase 1: find a meeting point inside the cycle. Phase 2: from the start and from the meeting point
    // step one at a time; they meet at the cycle entrance = the duplicate.
    // Time O(n)   Space O(1)   (array untouched)
    static int floyd(int[] a) {
        int slow = a[0], fast = a[a[0]];
        while (slow != fast) { slow = a[slow]; fast = a[a[fast]]; }
        slow = 0;
        while (slow != fast) { slow = a[slow]; fast = a[fast]; }
        return slow;
    }

    // APPROACH 6: Bit counting - for each bit compare how many numbers have it vs how many SHOULD in 1..n.
    // Time O(n log n)   Space O(1)
    static int bitCounting(int[] a) {
        int n = a.length - 1, dup = 0;
        for (int bit = 0; bit < 31; bit++) {
            int mask = 1 << bit, actual = 0, expected = 0;
            for (int x : a) if ((x & mask) != 0) actual++;
            for (int v = 1; v <= n; v++) if ((v & mask) != 0) expected++;
            if (actual > expected) dup |= mask;
        }
        return dup;
    }

    /*
     * TIPS & TRICKS
     *  - "n+1 values in [1,n], O(1) space, no modification" => Floyd's cycle detection (array as linked list).
     *  - Cycle ENTRANCE finding: phase 2 restarts one pointer at the head. (142 Linked List Cycle II.)
     *  - If modification is allowed: negate nums[|x|-1] as a visited marker (442 Find All Duplicates).
     *  - Binary search "on the answer" works because count(<= mid) is a monotone signal (pigeonhole).
     *  - Related: 142, 141, 268 Missing Number, 41 First Missing Positive, 442, 448, 202 Happy Number.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 3, 4, 2, 2}, {3, 1, 3, 4, 2}, {3, 3, 3, 3, 3}, {1, 1}, {2, 2, 2, 2, 2}, {1, 4, 4, 2, 4}, {2, 5, 9, 6, 9, 3, 8, 9, 7, 1}};
        int[] e = {2, 3, 3, 1, 2, 4, 9};
        for (int i = 0; i < t.length; i++) {
            int[] before = t[i].clone();
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("sorting", e[i], sorting(t[i]));
            ck("hashSet", e[i], hashSet(t[i]));
            ck("binarySearchOnValue", e[i], binarySearchOnValue(t[i]));
            ck("floyd", e[i], floyd(t[i]));
            ck("bitCounting", e[i], bitCounting(t[i]));
            if (!Arrays.equals(before, t[i])) throw new AssertionError("array was modified");
        }
        System.out.println("LC 287: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
