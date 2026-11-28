package com.kv.google3months;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * Q057 | LeetCode 904 - Fruit Into Baskets   [Medium]
 * Topics: Array, Hash Table, Sliding Window
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 904 - Fruit Into Baskets)
 *   https://leetcode.com/problems/fruit-into-baskets/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are visiting a farm that has a single row of fruit trees arranged from left to right. The trees are represented by
 *   an integer array fruits where fruits[i] is the type of fruit the i^th tree produces.
 *
 *   You want to collect as much fruit as possible. However, the owner has some strict rules that you must follow:
 *
 *   - You only have two baskets, and each basket can only hold a single type of fruit. There is no limit on the amount of
 *     fruit each basket can hold.
 *
 *   - Starting from any tree of your choice, you must pick exactly one fruit from every tree (including the start tree)
 *     while moving to the right. The picked fruits must fit in one of your baskets.
 *
 *   - Once you reach a tree with fruit that cannot fit in your baskets, you must stop.
 *
 *   Given the integer array fruits, return the maximum number of fruits you can pick.
 *
 *   Example 1:
 *
 *   Input: fruits = [1,2,1]
 *   Output: 3
 *   Explanation: We can pick from all 3 trees.
 *
 *   Example 2:
 *
 *   Input: fruits = [0,1,2,2]
 *   Output: 3
 *   Explanation: We can pick from trees [1,2,2].
 *   If we had started at the first tree, we would only pick from trees [0,1].
 *
 *   Example 3:
 *
 *   Input: fruits = [1,2,3,2,2]
 *   Output: 4
 *   Explanation: We can pick from trees [2,3,2,2].
 *   If we had started at the first tree, we would only pick from trees [1,2].
 *
 *   Constraints:
 *
 *   - 1 <= fruits.length <= 10^5
 *   - 0 <= fruits[i] < fruits.length
 *
 * PROBLEM
 *   fruits[i] = type of fruit on tree i. You have two baskets, each holds ONE type (unlimited count).
 *   Start at any tree, pick exactly one fruit from every tree moving right; stop when a tree's fruit
 *   fits neither basket. Return the maximum fruits you can pick.
 *   <=> LONGEST SUBARRAY WITH AT MOST 2 DISTINCT VALUES.   [1,2,3,2,2] -> 4 ([2,3,2,2])
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Longest subarray with at most K distinct" => SLIDING WINDOW + frequency map (K = 2). Same
 *   recipe as Q001: expand right, while distinct > K shrink left, record max window.
 *   (The "last two types" version keeps only a few variables - O(1) space.)
 *
 * STEP 2: EDGE CASES
 *   - one type only ; length 1 ; exactly two types -> whole array
 *   - remove a key from the map when its count hits 0 (otherwise distinct count is wrong)
 *   - alternating patterns [1,2,1,2,3]
 */
public class Q057_LC0904_FruitIntoBaskets {

    // APPROACH 1: Brute force - for each start extend while <= 2 distinct types.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] f) {
        int best = 0;
        for (int i = 0; i < f.length; i++) {
            Set<Integer> types = new HashSet<>();
            int j = i;
            while (j < f.length && (types.contains(f[j]) || types.size() < 2)) 
                types.add(f[j++]);
            best = Math.max(best, j - i);
        }
        return best;
    }

    // APPROACH 2: Sliding window + frequency HashMap (works for ANY K - generalises to LC 340/992).
    // Time O(n)   Space O(K)
    static int slidingWindowMap(int[] f) {
        Map<Integer, Integer> cnt = new HashMap<>();
        int left = 0, best = 0;
        for (int right = 0; right < f.length; right++) {
            cnt.merge(f[right], 1, Integer::sum);
            while (cnt.size() > 2) {
                if (cnt.merge(f[left], -1, Integer::sum) == 0) cnt.remove(f[left]);
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    // APPROACH 3 (OPTIMAL, O(1) space): track the last two types and the length of the current run of
    // the most recent type. When a third type appears, the window restarts at that last run.
    // Time O(n)   Space O(1)
    static int lastTwoTypes(int[] f) {
        int a = -1, b = -1, cntLastRun = 0, cur = 0, best = 0;
        for (int x : f) {
            cur = (x == a || x == b) ? cur + 1 : cntLastRun + 1;   // third type: keep only the last run
            cntLastRun = (x == b) ? cntLastRun + 1 : 1;            // run length of the latest fruit type
            if (x != b) { a = b; b = x; }
            best = Math.max(best, cur);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - Translate the story: "two baskets" = "at most 2 distinct". Always restate the real problem.
     *  - "At most K distinct": window + counter map, shrink while size > K, delete zero-count keys.
     *  - "EXACTLY K distinct" = atMost(K) - atMost(K-1) (992).
     *  - Related: 3, 340 Longest Substring with At Most K Distinct, 159, 424, 1004, 1695, 992, 76, 438.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 1}, {0, 1, 2, 2}, {1, 2, 3, 2, 2}, {3, 3, 3, 1, 2, 1, 1, 2, 3, 3, 4}, {1}, {1, 1, 1}, {1, 2, 1, 2, 3}, {0, 1, 6, 6, 4, 4, 6}};
        int[] e = {3, 3, 4, 5, 1, 3, 4, 5};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("slidingWindowMap", e[i], slidingWindowMap(t[i]));
            ck("lastTwoTypes", e[i], lastTwoTypes(t[i]));
        }
        System.out.println("LC 904: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
