package com.kv.google3months;

/**
 * =====================================================================================
 * Q182 | LeetCode 3723 - Maximize Sum of Squares of Digits   [Medium]
 * Topics: Math, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3723 - Maximize Sum of Squares of Digits)
 *   https://leetcode.com/problems/maximize-sum-of-squares-of-digits/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given two positive integers num and sum.
 *
 *   A positive integer n is good if it satisfies both of the following:
 *
 *   - The number of digits in n is exactly num.
 *   - The sum of digits in n is exactly sum.
 *
 *   The score of a good integer n is the sum of the squares of digits in n.
 *
 *   Return a string denoting the good integer n that achieves the maximum score. If there are multiple possible integers,
 *   return the maximum ​​​​​​​one. If no such integer exists, return an empty string.
 *
 *   Example 1:
 *
 *   Input: num = 2, sum = 3
 *
 *   Output: "30"
 *
 *   Explanation:
 *
 *   There are 3 good integers: 12, 21, and 30.
 *
 *   - The score of 12 is 1^2 + 2^2 = 5.
 *   - The score of 21 is 2^2 + 1^2 = 5.
 *   - The score of 30 is 3^2 + 0^2 = 9.
 *
 *   The maximum score is 9, which is achieved by the good integer 30. Therefore, the answer is "30".
 *
 *   Example 2:
 *
 *   Input: num = 2, sum = 17
 *
 *   Output: "98"
 *
 *   Explanation:
 *
 *   There are 2 good integers: 89 and 98.
 *
 *   - The score of 89 is 8^2 + 9^2 = 145.
 *   - The score of 98 is 9^2 + 8^2 = 145.
 *
 *   The maximum score is 145. The maximum good integer that achieves this score is 98. Therefore, the answer is "98".
 *
 *   Example 3:
 *
 *   Input: num = 1, sum = 10
 *
 *   Output: ""
 *
 *   Explanation:
 *
 *   There are no integers that have exactly 1 digit and whose digits sum to 10. Therefore, the answer is "".
 *
 *   Constraints:
 *
 *   - 1 <= num <= 2 * 10^5
 *   - 1 <= sum <= 2 * 10^6
 *
 * PROBLEM  (checked against the official statement above)
 *   You are given positive integers `num` and `sum`. A positive integer n is GOOD if it has EXACTLY `num` digits
 *   and its digits add up to `sum`. The score of n is the sum of the SQUARES of its digits. Return the good integer
 *   (as a string) with the MAXIMUM score; if several tie, return the LARGEST one; if no good integer exists return "".
 *   num=2, sum=3 -> "30"      num=2, sum=17 -> "98"      num=1, sum=10 -> ""
 *
 * STEP 1: RECOGNISE THE PATTERN  -- convexity => CONCENTRATE the mass
 *   x^2 is convex: for a fixed total, the sum of squares is largest when the digits are as UNEQUAL as possible
 *   (moving a unit from a smaller digit to a larger one increases the total). So greedily make as many digits as
 *   possible equal to 9, one digit hold the remainder, and the rest 0:
 *        sum = 9 * q + r   ->  q nines, one digit r, then zeros
 *   To get the LARGEST number among equal scores, put the big digits FIRST (9...9 r 0...0). The leading digit is
 *   non-zero automatically (a positive sum puts a positive digit first).
 *   Feasibility: need 1 <= sum <= 9 * num (and num digits available for q + 1 digits).
 *
 * STEP 2: EDGE CASES
 *   - sum > 9 * num -> "" (impossible) ; sum = 9 * num -> "9...9"
 *   - sum < 9 -> a single non-zero digit then zeros (e.g. num=3, sum=5 -> "500")
 *   - q + 1 > num cannot happen when sum <= 9 * num (r = 0 uses no extra digit)
 *   - the number may have up to 10^5 digits -> return a String, never an int/long
 */
public class Q182_LC3723_MaximizeSumOfSquaresOfDigits {

    // APPROACH 1: Brute force - enumerate every `num`-digit number (num <= 6), keep the best (score, then value).
    // Time O(10^num * num)   Space O(1)
    static String bruteForce(int num, int sum) {
        long lo = (long) Math.pow(10, num - 1), hi = (long) Math.pow(10, num);
        long bestVal = -1, bestScore = -1;
        for (long x = lo; x < hi; x++) {
            int s = 0, sq = 0;
            for (long y = x; y > 0; y /= 10) { int d = (int) (y % 10); s += d; sq += d * d; }
            if (s != sum) continue;
            if (sq > bestScore || (sq == bestScore && x > bestVal)) { bestScore = sq; bestVal = x; }
        }
        return bestVal < 0 ? "" : Long.toString(bestVal);
    }

    // APPROACH 2 (OPTIMAL): Greedy - fill from the left with min(9, remaining).
    // Time O(num)   Space O(num)
    static String greedy(int num, int sum) {
        if (sum > 9 * num || sum < 1) return "";
        StringBuilder sb = new StringBuilder(num);
        int remaining = sum;
        for (int i = 0; i < num; i++) {
            int d = Math.min(9, remaining);
            sb.append(d);
            remaining -= d;
        }
        return sb.toString();
    }

    /*
     * TIPS & TRICKS
     *  - Maximise a CONVEX function of the parts (sum of squares) with a fixed total => make the parts as UNEQUAL as
     *    the bounds allow (greedy: fill to the cap one by one). Minimise it => make them as EQUAL as possible.
     *  - "Largest among ties" => place the larger digits at the most significant positions.
     *  - Compare a closed-form greedy against a brute force on tiny sizes; here num <= 5 gives 90 000 candidates.
     *  - Related: Q181 3727, 402 Remove K Digits (Q064), 179 Largest Number (next), 738 Monotone Increasing Digits,
     *    1403 Minimum Subsequence in Non-Increasing Order, 2578.
     */

    public static void main(String[] args) {
        for (int num = 1; num <= 5; num++)
            for (int sum = 1; sum <= 9 * num + 3; sum++) {
                String b = bruteForce(num, sum), g = greedy(num, sum);
                if (!b.equals(g)) throw new AssertionError("num=" + num + " sum=" + sum + " brute=" + b + " greedy=" + g);
            }
        if (!greedy(2, 3).equals("30") || !greedy(2, 17).equals("98") || !greedy(1, 10).isEmpty() || !greedy(3, 27).equals("999") || !greedy(3, 5).equals("500"))
            throw new AssertionError("known cases");
        if (greedy(100000, 9 * 100000).length() != 100000) throw new AssertionError("large");
        System.out.println("LC 3723: all approaches passed");
    }
}
