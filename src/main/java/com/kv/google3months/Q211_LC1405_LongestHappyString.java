package com.kv.google3months;

import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * Q211 | LeetCode 1405 - Longest Happy String   [Medium]
 * Topics: String, Greedy, Heap (Priority Queue)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1405 - Longest Happy String)
 *   https://leetcode.com/problems/longest-happy-string/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A string s is called happy if it satisfies the following conditions:
 *
 *   - s only contains the letters 'a', 'b', and 'c'.
 *   - s does not contain any of "aaa", "bbb", or "ccc" as a substring.
 *   - s contains at most a occurrences of the letter 'a'.
 *   - s contains at most b occurrences of the letter 'b'.
 *   - s contains at most c occurrences of the letter 'c'.
 *
 *   Given three integers a, b, and c, return the longest possible happy string. If there are multiple longest happy
 *   strings, return any of them. If there is no such string, return the empty string "".
 *
 *   A substring is a contiguous sequence of characters within a string.
 *
 *   Example 1:
 *
 *   Input: a = 1, b = 1, c = 7
 *   Output: "ccaccbcc"
 *   Explanation: "ccbccacc" would also be a correct answer.
 *
 *   Example 2:
 *
 *   Input: a = 7, b = 1, c = 0
 *   Output: "aabaa"
 *   Explanation: It is the only correct answer in this case.
 *
 *   Constraints:
 *
 *   - 0 <= a, b, c <= 100
 *   - a + b + c > 0
 *
 * PROBLEM
 *   A string is HAPPY if it contains only 'a', 'b', 'c', has NO "aaa", "bbb" or "ccc" as a substring, and uses at most
 *   a of 'a', b of 'b', c of 'c'. Return the LONGEST happy string (any one if several).
 *   a=1, b=1, c=7 -> "ccaccbcc" (length 8)      a=7, b=1, c=0 -> "aabaa" (length 5)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- greedy "use the most frequent letter, but never three in a row" (Q-list 621 / 767 family)
 *   At every step take the letter with the LARGEST remaining count - unless that would create a third equal letter in a
 *   row, in which case take the SECOND largest. If no second letter is available, stop (we cannot extend further).
 *   A max-heap of (count, letter) gives the largest and, after popping it, the second largest. Taking the biggest first
 *   keeps the counts balanced, which is what maximises the final length. Another view: append up to TWO of the largest
 *   letter per step, then separate with ONE of the next letter.
 *
 * STEP 2: EDGE CASES
 *   - one letter only (a = 5, b = c = 0) -> "aa" ; all zero -> ""
 *   - the largest letter equal to the last two characters -> must switch ; nothing to switch to -> stop
 *   - re-insert the popped largest letter into the heap after taking the second one
 *   - output validity is the contract: tests check "no three in a row" and the optimal length
 */
public class Q211_LC1405_LongestHappyString {

    // APPROACH 1: Brute force - DFS over every extension, keep the longest (tiny counts only).
    // Time exponential   Space O(length)
    static int bruteForceLength(int a, int b, int c) { return dfs(new int[] {a, b, c}, -1, 0); }

    private static int dfs(int[] cnt, int last, int run) {
        int best = 0;
        for (int i = 0; i < 3; i++) {
            if (cnt[i] == 0 || (i == last && run == 2)) continue;
            cnt[i]--;
            best = Math.max(best, 1 + dfs(cnt, i, i == last ? run + 1 : 1));
            cnt[i]++;
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL, canonical): Max-heap greedy.
    // Time O(n log 3) = O(n)   Space O(1)
    static String heapGreedy(int a, int b, int c) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[0] - x[0]);       // {count, letter index}
        if (a > 0) pq.add(new int[] {a, 0});
        if (b > 0) pq.add(new int[] {b, 1});
        if (c > 0) pq.add(new int[] {c, 2});
        StringBuilder sb = new StringBuilder();
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int n = sb.length();
            char ch = (char) ('a' + top[1]);
            if (n >= 2 && sb.charAt(n - 1) == ch && sb.charAt(n - 2) == ch) {       // would make "xxx": use the second best instead
                if (pq.isEmpty()) break;
                int[] second = pq.poll();
                sb.append((char) ('a' + second[1]));
                if (--second[0] > 0) pq.add(second);
                pq.add(top);                                                         // the largest stays available
            } else {
                sb.append(ch);
                if (--top[0] > 0) pq.add(top);
            }
        }
        return sb.toString();
    }

    // APPROACH 3: Counter-based greedy without a heap: sort the three counts by index each step.
    // Time O(n)   Space O(1)
    static String countersGreedy(int a, int b, int c) {
        int[] cnt = {a, b, c};
        StringBuilder sb = new StringBuilder();
        while (true) {
            Integer[] order = {0, 1, 2};
            java.util.Arrays.sort(order, (x, y) -> cnt[y] - cnt[x]);                // largest count first
            boolean placed = false;
            for (int idx : order) {
                if (cnt[idx] == 0) break;
                char ch = (char) ('a' + idx);
                int n = sb.length();
                if (n >= 2 && sb.charAt(n - 1) == ch && sb.charAt(n - 2) == ch) continue;   // blocked: try the next letter
                sb.append(ch);
                cnt[idx]--;
                placed = true;
                break;
            }
            if (!placed) break;
        }
        return sb.toString();
    }

    /*
     * TIPS & TRICKS
     *  - "Build the longest sequence avoiding k equal in a row" => greedy on the MOST FREQUENT remaining item, with a
     *    fallback to the next one when the run limit is hit. Heap = the clean implementation.
     *  - After using the second-best letter, PUSH BACK the best one you popped.
     *  - Same skeleton: 767 Reorganize String (no two adjacent equal), 621 Task Scheduler (Q038), 358 Rearrange String k
     *    Distance Apart, 984 String Without AAA or BBB, 1054 Distant Barcodes.
     *  - For "any valid answer" verify the PROPERTY and the length against a brute force.
     */

    static boolean happy(String s, int a, int b, int c) {
        int[] cnt = new int[3];
        for (int i = 0; i < s.length(); i++) {
            cnt[s.charAt(i) - 'a']++;
            if (i >= 2 && s.charAt(i) == s.charAt(i - 1) && s.charAt(i) == s.charAt(i - 2)) return false;
        }
        return cnt[0] <= a && cnt[1] <= b && cnt[2] <= c;
    }

    public static void main(String[] args) {
        int[][] t = {{1, 1, 7}, {7, 1, 0}, {0, 0, 0}, {5, 0, 0}, {2, 2, 1}, {4, 4, 3}, {1, 1, 1}, {0, 8, 11}, {3, 3, 3}};
        int[] len = {8, 5, 0, 2, 5, 11, 3, 0, 9};
        for (int i = 0; i < t.length; i++) {
            len[i] = bruteForceLength(t[i][0], t[i][1], t[i][2]);
            String h = heapGreedy(t[i][0], t[i][1], t[i][2]), g = countersGreedy(t[i][0], t[i][1], t[i][2]);
            if (!happy(h, t[i][0], t[i][1], t[i][2]) || h.length() != len[i]) throw new AssertionError("heapGreedy " + java.util.Arrays.toString(t[i]) + " -> " + h);
            if (!happy(g, t[i][0], t[i][1], t[i][2]) || g.length() != len[i]) throw new AssertionError("countersGreedy " + java.util.Arrays.toString(t[i]) + " -> " + g);
        }
        Random rnd = new Random(10);
        for (int it = 0; it < 500; it++) {
            int a = rnd.nextInt(6), b = rnd.nextInt(6), c = rnd.nextInt(6);
            int best = bruteForceLength(a, b, c);
            String h = heapGreedy(a, b, c);
            if (!happy(h, a, b, c) || h.length() != best) throw new AssertionError("random " + a + "," + b + "," + c + " -> " + h + " expected length " + best);
        }
        System.out.println("LC 1405: all approaches passed");
    }
}
