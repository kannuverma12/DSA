package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q184 | LeetCode 3644 - Maximum K to Sort a Permutation   [Medium]
 * Topics: Array, Bit Manipulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3644 - Maximum K to Sort a Permutation)
 *   https://leetcode.com/problems/maximum-k-to-sort-a-permutation/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums of length n, where nums is a permutation of the numbers in the range [0..n - 1].
 *
 *   You may swap elements at indices i and j only if nums[i] AND nums[j] == k, where AND denotes the bitwise AND operation
 *   and k is a non-negative integer.
 *
 *   Return the maximum value of k such that the array can be sorted in non-decreasing order using any number of such
 *   swaps. If nums is already sorted, return 0.
 *
 *   Example 1:
 *
 *   Input: nums = [0,3,2,1]
 *
 *   Output: 1
 *
 *   Explanation:
 *
 *   Choose k = 1. Swapping nums[1] = 3 and nums[3] = 1 is allowed since nums[1] AND nums[3] == 1, resulting in a sorted
 *   permutation: [0, 1, 2, 3].
 *
 *   Example 2:
 *
 *   Input: nums = [0,1,3,2]
 *
 *   Output: 2
 *
 *   Explanation:
 *
 *   Choose k = 2. Swapping nums[2] = 3 and nums[3] = 2 is allowed since nums[2] AND nums[3] == 2, resulting in a sorted
 *   permutation: [0, 1, 2, 3].
 *
 *   Example 3:
 *
 *   Input: nums = [3,2,1,0]
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   Only k = 0 allows sorting since no greater k allows the required swaps where nums[i] AND nums[j] == k.
 *
 *   Constraints:
 *
 *   - 1 <= n == nums.length <= 10^5
 *   - 0 <= nums[i] <= n - 1
 *   - nums is a permutation of integers from 0 to n - 1.
 *
 * PROBLEM  (checked against the official statement above)
 *   nums is a permutation of 0..n-1. You may swap nums[i] and nums[j] ONLY IF  nums[i] AND nums[j] == k (bitwise AND)
 *   - any number of times. Return the MAXIMUM non-negative k for which nums can be sorted into ascending order;
 *   return 0 if nums is already sorted.   [0,3,2,1] -> 1      [0,1,3,2] -> 2      [3,2,1,0] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- bitwise AND constraints => the answer is the AND of everything that MUST move
 *   Every element that is NOT in its sorted position (nums[i] != i) has to take part in at least one swap, and in a
 *   swap with k = nums[i] & nums[j] BOTH values contain the bits of k. Hence k must be a SUBSET of the bits of every
 *   misplaced value, so k <= AND of all misplaced values. Choosing exactly that AND works: all misplaced values
 *   share those common bits, so a suitable sequence of swaps (cycle by cycle, using the AND of the cycle's
 *   members) can sort them.
 *        answer = AND of all nums[i] such that nums[i] != i      (0 if there is none)
 *
 * STEP 2: EDGE CASES
 *   - already sorted -> 0 (no swap needed, the AND over an empty set is defined as 0 here)
 *   - exactly two elements swapped: k = their AND
 *   - the value 0 is misplaced -> AND becomes 0
 *   - n = 1 -> 0
 */
public class Q184_LC3644_MaximumKToSortAPermutation {

    // APPROACH 1: Brute force - for k from the largest candidate down to 0, BFS over permutations reachable by legal swaps
    // and check whether the sorted permutation is reachable. (n <= 6: 720 states.)
    // Time O(maxK * n! * n^2)   Space O(n!)
    static int bruteForce(int[] nums) {
        int n = nums.length, max = 1;
        boolean sorted = true;
        for (int i = 0; i < n; i++) if (nums[i] != i) sorted = false;
        if (sorted) return 0;                                            // nothing to do: defined as 0
        while (max <= n) max <<= 1;
        for (int k = max - 1; k >= 0; k--) if (canSort(nums, k)) return k;
        return 0;
    }

    private static boolean canSort(int[] start, int k) {
        int n = start.length;
        Set<String> seen = new HashSet<>();
        Deque<int[]> q = new ArrayDeque<>();
        q.add(start.clone());
        seen.add(java.util.Arrays.toString(start));
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            boolean sorted = true;
            for (int i = 0; i < n; i++) if (cur[i] != i) { sorted = false; break; }
            if (sorted) return true;
            for (int i = 0; i < n; i++)
                for (int j = i + 1; j < n; j++)
                    if ((cur[i] & cur[j]) == k) {
                        int[] next = cur.clone();
                        int t = next[i]; next[i] = next[j]; next[j] = t;
                        if (seen.add(java.util.Arrays.toString(next))) q.add(next);
                    }
        }
        return false;
    }

    // APPROACH 2 (OPTIMAL): AND of every element that is out of place.
    // Time O(n)   Space O(1)
    static int andOfMisplaced(int[] nums) {
        int and = -1;                                                       // all bits set
        boolean any = false;
        for (int i = 0; i < nums.length; i++)
            if (nums[i] != i) { and &= nums[i]; any = true; }
        return any ? and : 0;
    }

    /*
     * TIPS & TRICKS
     *  - A constraint of the form "x AND y == k" means k is a SUBSET of the bits of both x and y. Everything that
     *    must participate bounds k by the AND of those participants.
     *  - Show the bound is achievable (constructive argument) - or confirm it with a brute force on small n, as here.
     *  - Empty-set AND convention: return 0 when nothing needs to move.
     *  - Related: 3 (bit tricks) in this list Q094 371, 421 Maximum XOR (Q231), 136/137/260 Single Number, 191, 201 Bitwise
     *    AND of Numbers Range (common prefix), 1442, 2275 Largest Combination With Bitwise AND Greater Than Zero.
     */

    public static void main(String[] args) {
        int[][] t = {{0, 3, 2, 1}, {0, 1, 3, 2}, {3, 2, 1, 0}, {0, 1, 2, 3}, {0}, {1, 0}, {2, 0, 1}, {0, 2, 1}, {4, 3, 2, 1, 0}};
        for (int[] a : t) {
            int b = bruteForce(a);
            if (b != andOfMisplaced(a)) throw new AssertionError("mismatch for " + java.util.Arrays.toString(a) + ": brute " + b + " formula " + andOfMisplaced(a));
        }
        if (andOfMisplaced(t[0]) != 1 || andOfMisplaced(t[1]) != 2 || andOfMisplaced(t[2]) != 0 || andOfMisplaced(t[3]) != 0) throw new AssertionError("known examples");
        Random rnd = new Random(8);                                         // random permutations of size 2..6 (720 states max)
        for (int it = 0; it < 150; it++) {
            int n = 2 + rnd.nextInt(5);
            int[] p = new int[n];
            for (int i = 0; i < n; i++) p[i] = i;
            for (int i = n - 1; i > 0; i--) { int j = rnd.nextInt(i + 1), x = p[i]; p[i] = p[j]; p[j] = x; }
            if (bruteForce(p) != andOfMisplaced(p)) throw new AssertionError("random mismatch " + java.util.Arrays.toString(p));
        }
        System.out.println("LC 3644: all approaches passed");
    }
}
