package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 6 of 12

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * Q055 | LeetCode 31 - Next Permutation   [Medium]
 * Topics: Array, Two Pointers
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 31 - Next Permutation)
 *   https://leetcode.com/problems/next-permutation/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A permutation of an array of integers is an arrangement of its members into a sequence or linear order.
 *
 *   - For example, for arr = [1, 2, 3], the following are all the permutations of arr: [1, 2, 3], [1, 3, 2], [2, 1, 3],
 *     [2, 3, 1], [3, 1, 2], [3, 2, 1].
 *
 *   The next permutation of an array of integers is the next lexicographically greater permutation of its integer. More
 *   formally, if all the permutations of the array are sorted in one container according to their lexicographical order,
 *   then the next permutation of that array is the permutation that follows it in the sorted container. If such
 *   arrangement is not possible, the array must be rearranged as the lowest possible order (i.e., sorted in ascending
 *   order).
 *
 *   Examples:
 *
 *   - The next permutation of arr = [1, 2, 3] is [1, 3, 2].
 *   - The next permutation of arr = [2, 3, 1] is [3, 1, 2].
 *   - The next permutation of arr = [3, 2, 1] is [1, 2, 3] because [3, 2, 1] does not have a lexicographical larger
 *     rearrangement.
 *
 *   Given an array of integers nums, find the next permutation of nums.
 *
 *   The replacement must be in place and use only constant extra memory.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3]
 *   Output: [1,3,2]
 *
 *   Example 2:
 *
 *   Input: nums = [3,2,1]
 *   Output: [1,2,3]
 *
 *   Example 3:
 *
 *   Input: nums = [1,1,5]
 *   Output: [1,5,1]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 100
 *   - 0 <= nums[i] <= 100
 *
 * PROBLEM
 *   Rearrange nums IN PLACE into the next lexicographically greater permutation; if none exists
 *   (already the largest) rearrange to the smallest (ascending). Use O(1) extra memory.
 *   [1,2,3] -> [1,3,2]     [3,2,1] -> [1,2,3]     [1,1,5] -> [1,5,1]
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Think of numbers as digits of a big number: we want the SMALLEST larger arrangement, so change
 *   as FAR RIGHT as possible.
 *     1. From the right find the first index i with a[i] < a[i+1]   (the "pivot"; the suffix after i
 *        is non-increasing = the largest arrangement of those digits).
 *     2. From the right find the first j with a[j] > a[i], swap a[i] and a[j]  (smallest bigger digit).
 *     3. REVERSE the suffix after i (it is still non-increasing -> make it the smallest, ascending).
 *   If no pivot exists the whole array is descending -> just reverse it.
 *
 * STEP 2: EDGE CASES
 *   - length 1 ; fully descending -> wrap to ascending ; fully ascending
 *   - duplicates: use strict comparisons (a[i] < a[i+1], a[j] > a[i]) so [1,5,1] -> [5,1,1] is right
 *   - do the swap with the RIGHTMOST larger element (suffix is non-increasing, so scanning from the
 *     right finds the smallest larger value)
 */
public class S06_LC0031_NextPermutation {

    // APPROACH 1: Brute force - generate every distinct permutation, sort, pick the next one.
    // Time O(n! * n)   Space O(n! * n)   (only for n <= 8 - shows what we are optimising)
    static void bruteForce(int[] a) {
        List<List<Integer>> all = new ArrayList<>();

        permute(a, 0, all);

        all.sort((x, y) -> { for (int i = 0; i < x.size(); i++) if (!x.get(i).equals(y.get(i))) return x.get(i) - y.get(i); return 0; });
        
        List<Integer> cur = new ArrayList<>();
        
        for (int x : a) cur.add(x);
        
        int idx = all.indexOf(cur), pick = 0;

        for (int i = 0; i < all.size(); i++) {
            if (!all.get(i).equals(cur) && compare(all.get(i), cur) > 0) { 
                pick = i; break; 
            }
        }
        if (idx == all.size() - 1 || compare(all.get(all.size() - 1), cur) == 0) pick = 0;
        List<Integer> next = all.get(pick);
        for (int i = 0; i < a.length; i++) a[i] = next.get(i);
    }

    private static int compare(List<Integer> x, List<Integer> y) {
        for (int i = 0; i < x.size(); i++) if (!x.get(i).equals(y.get(i))) return x.get(i) - y.get(i);
        return 0;
    }

    private static void permute(int[] a, int k, List<List<Integer>> out) {
        if (k == a.length) { List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x); out.add(l); return; }
        for (int i = k; i < a.length; i++) { swap(a, k, i); permute(a, k + 1, out); swap(a, k, i); }
    }

    // APPROACH 2 (OPTIMAL): Pivot / swap / reverse in place.
    // Time O(n)   Space O(1)
    static void inPlace(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;               // 1. find the pivot
        if (i >= 0) {
            int j = a.length - 1;
            while (a[j] <= a[i]) j--;                         // 2. smallest value larger than a[i] (from the right)
            swap(a, i, j);
        }
        reverse(a, i + 1, a.length - 1);                      // 3. make the suffix ascending
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    private static void reverse(int[] a, int l, int r) { while (l < r) swap(a, l++, r--); }

    /*
     * TIPS & TRICKS
     *  - "Next greater arrangement of digits": find the rightmost ascent, swap with the next bigger digit
     *    on the right, reverse the tail. Memorise the three steps as  PIVOT - SWAP - REVERSE.
     *  - The suffix after the pivot is non-increasing, hence reversing sorts it in O(n).
     *  - Previous permutation: same with the comparisons flipped.
     *  - Related: 46/47 Permutations, 60 Permutation Sequence (factorial number system), 556 Next
     *    Greater Element III, 784, 267 Palindrome Permutation II, 1842 Next Palindrome.
     */

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3}, {3, 2, 1}, {1, 1, 5}, {1, 3, 2}, {2, 3, 1}, {1}, {1, 5, 1}, {2, 2, 2}, {1, 2, 3, 6, 5, 4}, {5, 4, 7, 5, 3, 2}};
        int[][] e = {{1, 3, 2}, {1, 2, 3}, {1, 5, 1}, {2, 1, 3}, {3, 1, 2}, {1}, {5, 1, 1}, {2, 2, 2}, {1, 2, 4, 3, 5, 6}, {5, 5, 2, 3, 4, 7}};
        for (int i = 0; i < in.length; i++) {
            int[] x = in[i].clone(), y = in[i].clone();
            inPlace(x);
            if (!Arrays.equals(x, e[i])) throw new AssertionError("inPlace " + Arrays.toString(in[i]) + " got " + Arrays.toString(x));
            if (in[i].length <= 6) {
                bruteForce(y);
                if (!Arrays.equals(y, e[i])) throw new AssertionError("bruteForce " + Arrays.toString(in[i]) + " got " + Arrays.toString(y));
            }
        }
        System.out.println("LC 31: all approaches passed");
    }
}
