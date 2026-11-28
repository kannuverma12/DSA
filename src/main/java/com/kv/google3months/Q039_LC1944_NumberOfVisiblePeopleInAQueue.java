package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q039 | LeetCode 1944 - Number of Visible People in a Queue   [Hard]
 * Topics: Array, Stack, Monotonic Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1944 - Number of Visible People in a Queue)
 *   https://leetcode.com/problems/number-of-visible-people-in-a-queue/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are n people standing in a queue, and they numbered from 0 to n - 1 in left to right order. You are given an
 *   array heights of distinct integers where heights[i] represents the height of the i^th person.
 *
 *   A person can see another person to their right in the queue if everybody in between is shorter than both of them. More
 *   formally, the i^th person can see the j^th person if i < j and min(heights[i], heights[j]) > max(heights[i+1],
 *   heights[i+2], ..., heights[j-1]).
 *
 *   Return an array answer of length n where answer[i] is the number of people the i^th person can see to their right in
 *   the queue.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: heights = [10,6,8,5,11,9]
 *   Output: [3,1,2,1,1,0]
 *   Explanation:
 *   Person 0 can see person 1, 2, and 4.
 *   Person 1 can see person 2.
 *   Person 2 can see person 3 and 4.
 *   Person 3 can see person 4.
 *   Person 4 can see person 5.
 *   Person 5 can see no one since nobody is to the right of them.
 *
 *   Example 2:
 *
 *   Input: heights = [5,1,2,3,10]
 *   Output: [4,1,1,1,0]
 *
 *   Constraints:
 *
 *   - n == heights.length
 *   - 1 <= n <= 10^5
 *   - 1 <= heights[i] <= 10^5
 *   - All the values of heights are unique.
 *
 * PROBLEM
 *   Distinct heights heights[0..n-1], people stand in a queue looking RIGHT. Person i can see
 *   person j (i<j) iff everyone strictly between them is shorter than BOTH i and j.
 *   Return, for each i, how many people to the right they can see.
 *   [10,6,8,5,11,9] -> [3,1,2,1,1,0]
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Process from the RIGHT with a monotonic DECREASING stack of the people still "visible" from the
 *   left. For person i:
 *     - every stack top shorter than h[i] is visible (i is taller than the blockers) -> pop, count++
 *     - if the stack still has a person (taller than i) after popping, i sees that one too -> count++
 *       (but nobody beyond it - it blocks the view)
 *   Then push i. Each person is pushed/popped once => O(n).
 *
 * STEP 2: EDGE CASES
 *   - single person -> [0] ; strictly increasing -> each sees only the next
 *   - strictly decreasing -> i sees everyone to the right? (each shorter => sees only the next
 *     since the next blocks... verify with the test below)
 *   - the "+1 for the taller blocker" is easy to forget
 */
public class Q039_LC1944_NumberOfVisiblePeopleInAQueue {

    // APPROACH 1: Brute force - for each i scan right keeping the running max between.
    // j is visible iff h[j] > max of the people between i and j... or we count the first time a
    // person is taller than everything seen; stop once someone taller than h[i] is met.
    // Time O(n^2)   Space O(1)
    static int[] bruteForce(int[] h) {
        int n = h.length;
        int[] ans = new int[n];
        for (int i = 0; i < n; i++) {
            int maxBetween = 0, c = 0;
            for (int j = i + 1; j < n; j++) {
                if (h[j] > maxBetween) {                // taller than all in between -> i can see j
                    c++;
                    maxBetween = h[j];
                }
                if (h[j] > h[i]) break;                 // i's view is blocked from here on
            }
            ans[i] = c;
        }
        return ans;
    }

    // APPROACH 2 (OPTIMAL): Monotonic decreasing stack, scanning from the right.
    // Time O(n)   Space O(n)
    static int[] monotonicStack(int[] h) {
        int n = h.length;
        int[] ans = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = n - 1; i >= 0; i--) {
            int c = 0;
            while (!st.isEmpty() && st.peek() < h[i]) { st.pop(); c++; }   // shorter people: all visible
            if (!st.isEmpty()) c++;                                        // first taller person
            ans[i] = c;
            st.push(h[i]);
        }
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - "How many can I see to the right" = counting pops of a monotonic stack (+1 for the blocker).
     *  - Direction rule: iterate from the side you LOOK TOWARDS so the stack holds the candidates.
     *  - Heights distinct => strict comparisons are enough; duplicates need extra care (pop on <=
     *    for "can see over equal").
     *  - Related: 739 Daily Temperatures, 496/503 Next Greater, 84, 901 Online Stock Span,
     *    1019 Next Greater in Linked List, 456 132 Pattern.
     */

    public static void main(String[] args) {
        int[][] t = {{10, 6, 8, 5, 11, 9}, {5, 1, 2, 3, 10}, {1}, {1, 2, 3, 4}, {4, 3, 2, 1}, {2, 4, 1, 3}};
        int[][] e = {{3, 1, 2, 1, 1, 0}, {4, 1, 1, 1, 0}, {0}, {1, 1, 1, 0}, {1, 1, 1, 0}, {1, 2, 1, 0}};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("monotonicStack", e[i], monotonicStack(t[i]));
        }
        System.out.println("LC 1944: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
