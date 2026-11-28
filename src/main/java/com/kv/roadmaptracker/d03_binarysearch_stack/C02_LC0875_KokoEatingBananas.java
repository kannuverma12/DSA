package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 2 of 8

/**
 * =====================================================================================
 * LeetCode 875 - Koko Eating Bananas   [Medium]
 * Topics: Array, Binary Search (on the ANSWER)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 875 - Koko Eating Bananas)
 *   https://leetcode.com/problems/koko-eating-bananas/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Koko loves to eat bananas. There are n piles of bananas, the i^th pile has piles[i] bananas. The guards have gone and
 *   will come back in h hours.
 *
 *   Koko can decide her bananas-per-hour eating speed of k. Each hour, she chooses some pile of bananas and eats k bananas
 *   from that pile. If the pile has less than k bananas, she eats all of them instead and will not eat any more bananas
 *   during this hour.
 *
 *   Koko likes to eat slowly but still wants to finish eating all the bananas before the guards return.
 *
 *   Return the minimum integer k such that she can eat all the bananas within h hours.
 *
 *   Example 1:
 *
 *   Input: piles = [3,6,7,11], h = 8
 *
 *   Output: 4
 *
 *   Explanation:
 *
 *   At a speed of 4 bananas per hour, Koko takes 1, 2, 2, and 3 hours to finish the respective piles, totaling 8 hours.
 *
 *   Example 2:
 *
 *   Input: piles = [30,11,23,4,20], h = 5
 *
 *   Output: 30
 *
 *   Explanation:
 *
 *   Koko must finish each pile in exactly 1 hour, so her minimum eating speed must be 30 bananas per hour.
 *
 *   Example 3:
 *
 *   Input: piles = [30,11,23,4,20], h = 6
 *
 *   Output: 23
 *
 *   Explanation:
 *
 *   At a speed of 23 bananas per hour, Koko takes 2 hours for the first pile and 1 hour for each remaining pile, totaling
 *   6 hours.
 *
 *   Constraints:
 *
 *   - 1 <= piles.length <= 10^4
 *   - piles.length <= h <= 10^9
 *   - 1 <= piles[i] <= 10^9
 *
 * PROBLEM
 *   piles[i] bananas; guards return in h hours. Each hour Koko picks ONE pile and eats up to
 *   k bananas from it (a pile smaller than k takes the whole hour). Find the minimum integer
 *   k so she finishes within h hours.   piles=[3,6,7,11], h=8 -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "BINARY SEARCH ON THE ANSWER"
 *   Ask: "if speed k works, does k+1 work?"  Yes -> feasibility is MONOTONIC:
 *        k:   1 2 3 | 4 5 6 ... (F F F T T T)   -> find the first T.
 *   Whenever the question is "minimum X such that condition(X)" and condition is monotonic,
 *   binary search X, using a simple O(n) check function.
 *   Search space: low = 1, high = max(piles) (eating faster than the biggest pile is pointless).
 *
 * STEP 2: EDGE CASES
 *   - h == piles.length  -> k = max(piles)
 *   - single pile
 *   - large values: hours can overflow int (1e4 piles * 1e9 bananas) -> accumulate in long
 *   - ceil division: Math.ceil(p / (double) k)  - NOT Math.ceil(p / k), int division would drop the fraction first
 *
 * -------------------------------------------------------------------------------------
 * DETAILED EXPLANATION
 * -------------------------------------------------------------------------------------
 * 1) UNDERSTANDING THE PROBLEM
 *   - Koko picks a speed k (bananas per hour) ONCE and keeps it for all piles.
 *   - In one hour she works on ONE pile only. If the pile has fewer than k bananas she finishes it and the REST OF THAT HOUR IS WASTED
 *     (she cannot start the next pile in the same hour). So a pile of p bananas costs  ceil(p / k)  hours.
 *   - Total time for speed k:   hours(k) = sum over all piles of ceil(p / k).
 *   - Goal: the SMALLEST k with hours(k) <= h.
 *
 *   Example piles = [3, 6, 7, 11], h = 8
 *       k = 3 : ceil(3/3)+ceil(6/3)+ceil(7/3)+ceil(11/3) = 1+2+3+4 = 10 hours  > 8  -> too slow
 *       k = 4 : 1 + 2 + 2 + 3 = 8 hours  <= 8   -> works, and 3 did not, so the answer is 4
 *
 * 2) THE KEY OBSERVATION - hours(k) NEVER INCREASES WHEN k INCREASES
 *   A faster Koko cannot take longer. So the answers to "does speed k finish in time?" look like this:
 *        k        :  1     2     3    |  4     5     6   ...  11
 *        feasible :  no    no    no   |  yes   yes   yes ...  yes
 *   There is one boundary, and we want the first "yes". Any problem shaped "first value where a monotone yes/no flips" is a
 *   BINARY SEARCH - not over an array, but over the range of possible ANSWERS (hence "binary search on the answer").
 *
 * 3) CHOOSING THE SEARCH RANGE
 *   - Lowest sensible k = 1 (speed must be a positive integer).
 *   - Highest sensible k = max(piles). At that speed every pile takes exactly 1 hour, total = n hours, and the input guarantees
 *     n <= h, so it is ALWAYS feasible. Going faster than max(piles) saves nothing.
 *   - So the answer lies in [1, max(piles)] and max(piles) is known to work. That is why the loop below uses  lo < hi  with
 *     hi = mid (keep mid, it might be the answer) and lo = mid + 1 (mid failed, discard it).
 *
 * 4) THE FEASIBILITY CHECK  hoursNeeded(piles, k)
 *   Loop over all piles, add Math.ceil(p / (double) k).  O(n). The sum is a LONG because 10^4 piles * 10^9 hours (k = 1) = 10^13
 *   overflows int. (Integer-only equivalent: (p + k - 1) / k, which needs a long cast so p + k - 1 cannot overflow.)
 *
 * 5) THE THREE SOLUTIONS
 *   Approach 1 - LINEAR SEARCH: try k = 1, 2, 3, ... and stop at the first that works. Correct but O(n * max(piles)); with
 *                max(piles) = 10^9 that is ~10^13 operations -> TLE. Useful only as a reference to test the others.
 *   Approach 2 - BINARY SEARCH (optimal): halve the range [lo, hi] each step. About log2(10^9) = 30 checks of O(n) each
 *                => O(n log max) = ~3*10^5 operations.
 *   Approach 3 - BINARY SEARCH WITH A TIGHTER LOW BOUND: Koko must eat sum(piles) bananas in at most h hours, and each hour she eats at
 *                most k, so  k * h >= sum  =>  k >= ceil(sum / h). Starting lo there skips useless guesses. Same big-O, fewer checks.
 *
 * 6) TRACE OF APPROACH 2  (piles = [3, 6, 7, 11], h = 8, lo = 1, hi = 11)
 *      lo=1  hi=11  mid=6   hours = 1+1+2+2 = 6   <= 8  feasible   -> hi = 6   (6 works, maybe something smaller does)
 *      lo=1  hi=6   mid=3   hours = 1+2+3+4 = 10  >  8  too slow    -> lo = 4   (3 and everything below it is out)
 *      lo=4  hi=6   mid=5   hours = 1+2+2+3 = 8   <= 8  feasible   -> hi = 5
 *      lo=4  hi=5   mid=4   hours = 1+2+2+3 = 8   <= 8  feasible   -> hi = 4
 *      lo=4  hi=4   loop ends -> answer 4
 *   Approach 3 on the same input: sum = 27, ceil(27 / 8) = 4, so lo starts at 4 and hi = 11 - it converges to 4 with fewer checks.
 *
 * 7) WHY lo < hi AND NOT lo <= hi
 *   We are looking for a boundary and hi is always a valid answer, so we shrink until lo == hi, which IS the boundary. With
 *   `lo <= hi` and `hi = mid` the loop would never terminate (mid == lo == hi keeps hi unchanged).
 *
 * 8) COMMON MISTAKES
 *   - Using p / k instead of ceil(p / k): a pile of 7 at speed 4 takes 2 hours, not 1.
 *   - Math.ceil(p / k) with two ints: the division is already truncated to 1, so ceil returns 1.0. Cast one operand to double.
 *   - Accumulating hours in an int (overflow).
 *   - Setting hi = sum(piles) or something huge: still correct, just slower and riskier for overflow.
 *   - Writing hi = mid - 1 (loses a possibly correct answer) with the `lo < hi` template.
 */
public class C02_LC0875_KokoEatingBananas {

    // Feasibility check: total hours Koko needs at speed k = sum of ceil(p / k) over all piles. O(n).
    // Math.ceil rounds UP, so a pile of 7 at speed 4 -> ceil(1.75) = 2 hours. p / (double) k forces real division
    // (plain int p / k would drop the fraction BEFORE ceil sees it). Doubles are exact for values up to 10^9, so no rounding risk.
    // `hours` is a long because the sum can reach 10^13.
    private static long hoursNeeded(int[] piles, int k) {
        long hours = 0;
        for (int p : piles) {
            hours += (long) Math.ceil(p / (double) k);
        }
        return hours;
    }

    // APPROACH 1: Brute force - try k = 1, 2, 3, ... until feasible.
    // Time O(n * max(piles))   Space O(1)   -> far too slow for max ~ 1e9.
    static int linearSearch(int[] piles, int h) {
        int k = 1;
        while (hoursNeeded(piles, k) > h) 
            k++;
        return k;
    }

    // APPROACH 2 (OPTIMAL): Binary search on k.
    // Time O(n log(max(piles)))   Space O(1)
    // Template for "first true": lo=min, hi=max (hi is always feasible); while (lo<hi) {mid; if ok hi=mid else lo=mid+1}
    static int binarySearch(int[] piles, int h) {
        int lo = 1, hi = 0;
        for (int p : piles) 
            hi = Math.max(hi, p);
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (hoursNeeded(piles, mid) <= h) 
                hi = mid;   // mid works -> try smaller (keep mid)
            else 
                lo = mid + 1;                            // mid too slow -> must be larger
        }
        return lo;
    }

    // APPROACH 3: Tighter bounds (still binary search).
    // lower bound = ceil(sum / h)  (can't beat total / hours), upper bound = max(piles).
    // Same complexity, fewer iterations on average.
    static int binarySearchTightBounds(int[] piles, int h) {
        long sum = 0;
        int max = 0;
        for (int p : piles) { sum += p; max = Math.max(max, p); }
        int lo = (int) Math.max(1, Math.ceil((double) sum / h)), hi = max;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (hoursNeeded(piles, mid) <= h) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    /*
     * TIPS & TRICKS
     *  - Phrases that scream "binary search on answer": "minimum ... such that", "maximum
     *    possible minimum", "smallest capacity/speed/days", with a monotonic feasibility test.
     *  - Recipe: (1) define check(x) (2) decide the range [lo, hi] (3) loop with lo<hi and
     *    hi=mid / lo=mid+1 (4) the answer is lo.
     *  - Use mid = lo + (hi-lo)/2 to avoid overflow.
     *  - Same family: 1011 Ship Packages, 410 Split Array Largest Sum, 1482 Bouquets,
     *    1631 Path With Minimum Effort, 778 Swim in Rising Water, 2812 Safest Path,
     *    1870 Speed to Arrive on Time, 1838 Frequency of Most Frequent Element.
     */

    public static void main(String[] args) {
        int[][] piles = {{3, 6, 7, 11}, {30, 11, 23, 4, 20}, {30, 11, 23, 4, 20}, {1000000000}, {1, 1, 1, 1}, {312884470}};
        int[] h = {8, 5, 6, 2, 4, 312884469};
        int[] e = {4, 30, 23, 500000000, 1, 2};
        for (int i = 0; i < piles.length; i++) {
            if (piles[i][0] < 1000) ck("linearSearch", e[i], linearSearch(piles[i], h[i]));
            ck("binarySearch", e[i], binarySearch(piles[i], h[i]));
            ck("tightBounds", e[i], binarySearchTightBounds(piles[i], h[i]));
        }
        System.out.println("LC 875: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
