package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q222 | LeetCode 765 - Couples Holding Hands   [Hard]
 * Topics: Greedy, DFS, BFS, Union-Find, Graph
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 765 - Couples Holding Hands)
 *   https://leetcode.com/problems/couples-holding-hands/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are n couples sitting in 2n seats arranged in a row and want to hold hands.
 *
 *   The people and seats are represented by an integer array row where row[i] is the ID of the person sitting in the i^th
 *   seat. The couples are numbered in order, the first couple being (0, 1), the second couple being (2, 3), and so on with
 *   the last couple being (2n - 2, 2n - 1).
 *
 *   Return the minimum number of swaps so that every couple is sitting side by side. A swap consists of choosing any two
 *   people, then they stand up and switch seats.
 *
 *   Example 1:
 *
 *   Input: row = [0,2,1,3]
 *   Output: 1
 *   Explanation: We only need to swap the second (row[1]) and third (row[2]) person.
 *
 *   Example 2:
 *
 *   Input: row = [3,2,0,1]
 *   Output: 0
 *   Explanation: All couples are already seated side by side.
 *
 *   Constraints:
 *
 *   - 2n == row.length
 *   - 2 <= n <= 30​​​​​​​
 *   - 0 <= row[i] < 2n
 *   - All the elements of row are unique.
 *
 * PROBLEM
 *   2n people sit in a row (row[i] = person id). Couples are (0,1), (2,3), (4,5), ... Each SWAP exchanges ANY two
 *   people. Return the minimum number of swaps so every couple sits side by side (positions (2k, 2k+1)).
 *   [0,2,1,3] -> 1      [3,2,0,1] -> 0      [5,4,2,6,3,1,0,7] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- GREEDY seat by seat, equivalently count CYCLES (components)
 *   Look at seats in PAIRS (0,1), (2,3), ... For the person at seat 2k, find their partner (id ^ 1) and, if the partner is
 *   not already at seat 2k + 1, SWAP the partner into place. Each swap fixes one couple permanently and costs 1; never
 *   hurts. Total swaps = number of swaps performed.
 *   Graph view: each seat-pair is a node, and each couple is an edge connecting the two seat-pairs their members occupy.
 *   A connected component with k seat-pairs needs exactly k - 1 swaps  =>  answer = n - (#components) (union-find).
 *   Keep a position array so finding a partner is O(1).
 *
 * STEP 2: EDGE CASES
 *   - already arranged -> 0 ; two seat-pairs swapping their partners -> 1 ; one big cycle of n pairs -> n - 1
 *   - partner of x is x ^ 1 (works because couples are (2k, 2k + 1))
 *   - update the position table on every swap
 */
public class Q222_LC0765_CouplesHoldingHands {

    // APPROACH 1: BFS over all arrangements (shortest sequence of swaps) - only for tiny rows.
    // Time O(states * n^2)   Space O(states)
    static int bfs(int[] row) {
        Set<String> seen = new HashSet<>();
        Deque<int[]> q = new ArrayDeque<>();
        q.add(row.clone());
        seen.add(Arrays.toString(row));
        for (int swaps = 0; !q.isEmpty(); swaps++) {
            for (int size = q.size(); size > 0; size--) {
                int[] cur = q.poll();
                if (done(cur)) return swaps;
                for (int i = 0; i < cur.length; i++)
                    for (int j = i + 1; j < cur.length; j++) {
                        int[] next = cur.clone();
                        int t = next[i]; next[i] = next[j]; next[j] = t;
                        if (seen.add(Arrays.toString(next))) q.add(next);
                    }
            }
        }
        return -1;
    }

    private static boolean done(int[] r) {
        for (int i = 0; i < r.length; i += 2) if ((r[i] ^ 1) != r[i + 1]) return false;
        return true;
    }

    // APPROACH 2 (OPTIMAL, greedy): fix seat pairs left to right using a position table.
    // Time O(n)   Space O(n)
    static int greedy(int[] row) {
        int n = row.length, swaps = 0;
        int[] a = row.clone(), pos = new int[n];
        for (int i = 0; i < n; i++) pos[a[i]] = i;
        for (int i = 0; i < n; i += 2) {
            int partner = a[i] ^ 1;
            if (a[i + 1] == partner) continue;
            int j = pos[partner], other = a[i + 1];
            a[j] = other; pos[other] = j;                                           // bring the partner to seat i + 1
            a[i + 1] = partner; pos[partner] = i + 1;
            swaps++;
        }
        return swaps;
    }

    // APPROACH 3: Union-Find on the seat PAIRS: answer = pairs - components.
    // Time O(n alpha(n))   Space O(n)
    static int unionFind(int[] row) {
        int pairs = row.length / 2;
        int[] parent = new int[pairs];
        for (int i = 0; i < pairs; i++) parent[i] = i;
        for (int i = 0; i < pairs; i++) {
            int a = row[2 * i] / 2, b = row[2 * i + 1] / 2;                           // the couple ids sitting on this seat pair
            parent[find(parent, a)] = find(parent, b);
        }
        int components = 0;
        for (int i = 0; i < pairs; i++) if (find(parent, i) == i) components++;
        return pairs - components;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    /*
     * TIPS & TRICKS
     *  - "Minimum swaps to arrange things in pairs/cycles" => think CYCLES: a cycle of k elements needs k - 1 swaps.
     *    Union-Find (components) or a greedy walk with a position table both count them.
     *  - Partner of person x is x ^ 1 when couples are (2k, 2k + 1) - bit tricks for pairing.
     *  - Greedy is safe: fixing the current seat pair never makes a later fix more expensive.
     *  - Related: 41 / 268 (cyclic sort swaps), 1202 Smallest String With Swaps, 2134, 1536 Minimum Swaps to Arrange a
     *    Binary Grid, 854 K-Similar Strings, 947, 684.
     */

    public static void main(String[] args) {
        int[][] t = {{0, 2, 1, 3}, {3, 2, 0, 1}, {5, 4, 2, 6, 3, 1, 0, 7}, {0, 1}, {1, 0}, {0, 2, 4, 1, 3, 5}, {2, 0, 5, 4, 3, 1}, {1, 3, 0, 2}, {0, 4, 2, 6, 1, 5, 3, 7}};
        for (int[] r : t) {
            int g = greedy(r);
            if (g != unionFind(r)) throw new AssertionError("greedy vs unionFind for " + Arrays.toString(r));
            if (r.length <= 6 && g != bfs(r)) throw new AssertionError("greedy vs bfs for " + Arrays.toString(r));
        }
        if (greedy(t[0]) != 1 || greedy(t[1]) != 0 || greedy(t[2]) != 2) throw new AssertionError("known examples");
        Random rnd = new Random(9);
        for (int it = 0; it < 500; it++) {
            int n = 2 * (1 + rnd.nextInt(3));                                         // 2, 4 or 6 people
            int[] r = new int[n];
            for (int i = 0; i < n; i++) r[i] = i;
            for (int i = n - 1; i > 0; i--) { int j = rnd.nextInt(i + 1), x = r[i]; r[i] = r[j]; r[j] = x; }
            int b = bfs(r);
            if (greedy(r) != b || unionFind(r) != b) throw new AssertionError("random " + Arrays.toString(r));
        }
        System.out.println("LC 765: all approaches passed");
    }
}
