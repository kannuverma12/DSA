package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 4 of 10

import java.util.Random;

/**
 * =====================================================================================
 * Q217 | LeetCode 134 - Gas Station   [Medium]
 * Topics: Array, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 134 - Gas Station)
 *   https://leetcode.com/problems/gas-station/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are n gas stations along a circular route, where the amount of gas at the i^th station is gas[i].
 *
 *   You have a car with an unlimited gas tank and it costs cost[i] of gas to travel from the i^th station to its next (i +
 *   1)^th station. You begin the journey with an empty tank at one of the gas stations.
 *
 *   Given two integer arrays gas and cost, return the starting gas station's index if you can travel around the circuit
 *   once in the clockwise direction, otherwise return -1. If there exists a solution, it is guaranteed to be unique.
 *
 *   Example 1:
 *
 *   Input: gas = [1,2,3,4,5], cost = [3,4,5,1,2]
 *   Output: 3
 *   Explanation:
 *   Start at station 3 (index 3) and fill up with 4 unit of gas. Your tank = 0 + 4 = 4
 *   Travel to station 4. Your tank = 4 - 1 + 5 = 8
 *   Travel to station 0. Your tank = 8 - 2 + 1 = 7
 *   Travel to station 1. Your tank = 7 - 3 + 2 = 6
 *   Travel to station 2. Your tank = 6 - 4 + 3 = 5
 *   Travel to station 3. The cost is 5. Your gas is just enough to travel back to station 3.
 *   Therefore, return 3 as the starting index.
 *
 *   Example 2:
 *
 *   Input: gas = [2,3,4], cost = [3,4,3]
 *   Output: -1
 *   Explanation:
 *   You can't start at station 0 or 1, as there is not enough gas to travel to the next station.
 *   Let's start at station 2 and fill up with 4 unit of gas. Your tank = 0 + 4 = 4
 *   Travel to station 0. Your tank = 4 - 3 + 2 = 3
 *   Travel to station 1. Your tank = 3 - 3 + 3 = 3
 *   You cannot travel back to station 2, as it requires 4 unit of gas but you only have 3.
 *   Therefore, you can't travel around the circuit once no matter where you start.
 *
 *   Constraints:
 *
 *   - n == gas.length == cost.length
 *   - 1 <= n <= 10^5
 *   - 0 <= gas[i], cost[i] <= 10^4
 *   - The input is generated such that the answer is unique.
 *
 * PROBLEM
 *   n stations on a circle. gas[i] = fuel available at station i, cost[i] = fuel needed to travel from i to i+1. Starting
 *   with an empty tank at some station, can you complete the circuit clockwise? Return the starting station index, or -1.
 *   The answer is UNIQUE when it exists.   gas=[1,2,3,4,5], cost=[3,4,5,1,2] -> 3      gas=[2,3,4], cost=[3,4,3] -> -1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- two facts turn an O(n^2) simulation into ONE pass (greedy)
 *   Let diff[i] = gas[i] - cost[i].
 *   (1) FEASIBILITY: a solution exists iff sum(diff) >= 0 (total fuel covers total cost).
 *   (2) START CHOICE: scan once keeping the running tank. If the tank goes negative at station i, then NO station in the
 *       segment [start .. i] can be a valid start (each of them reaches i with at least as little fuel as `start` did, and
 *       `start` failed) - so reset: start = i + 1, tank = 0. If total >= 0 the surviving `start` is the answer.
 *   Brute force tries every start and simulates the circle.
 *
 * STEP 2: EDGE CASES
 *   - single station (gas >= cost -> 0) ; total gas == total cost (exactly feasible) ; the answer is the LAST index
 *   - several zero-diff stretches ; never needs more than one lap of scanning
 *   - sums may overflow int for huge inputs - use long
 */
public class C04_LC0134_GasStation {

    // APPROACH 1: Brute force - simulate the trip from every starting station.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] gas, int[] cost) {
        int n = gas.length;
        for (int start = 0; start < n; start++) {
            long tank = 0;
            int steps = 0;
            while (steps < n) {
                int i = (start + steps) % n;
                tank += gas[i] - cost[i];
                if (tank < 0) break;
                steps++;
            }
            if (steps == n) return start;
        }
        return -1;
    }

    // APPROACH 2 (OPTIMAL): Greedy single pass with a reset of the start when the tank goes negative.
    // Time O(n)   Space O(1)
    static int greedyOnePass(int[] gas, int[] cost) {
        long total = 0, tank = 0;
        int start = 0;
        for (int i = 0; i < gas.length; i++) {
            long d = gas[i] - cost[i];
            total += d;
            tank += d;
            if (tank < 0) { start = i + 1; tank = 0; }                    // nobody in [start, i] can work
        }
        return total >= 0 ? start : -1;
    }

    // APPROACH 3: Prefix-sum view - the start is the station right AFTER the position where the prefix sum of diff is minimal.
    // Time O(n)   Space O(1)
    static int minPrefix(int[] gas, int[] cost) {
        long prefix = 0, min = Long.MAX_VALUE;
        int minIdx = -1;
        for (int i = 0; i < gas.length; i++) {
            prefix += gas[i] - cost[i];
            if (prefix < min) { min = prefix; minIdx = i; }
        }
        return prefix >= 0 ? (minIdx + 1) % gas.length : -1;
    }

    /*
     * TIPS & TRICKS
     *  - Circular "can I complete the loop" => (1) total balance >= 0 is necessary and sufficient for the EXISTENCE;
     *    (2) the start is right after the point where the running balance is at its minimum (or: reset the start whenever
     *    the running tank goes negative).
     *  - The reset argument: if you fail at i starting from s, every start between s and i fails too.
     *  - Same idea as Kadane / maximum subarray in circular arrays (Q189 918).
     *  - Related: 135 Candy, 55 Jump Game (Q023), 45 Jump Game II, 2078, 1094 Car Pooling, 1871.
     */

    public static void main(String[] args) {
        int[][] gas = {{1, 2, 3, 4, 5}, {2, 3, 4}, {5}, {5, 1, 2, 3, 4}, {3, 1, 1}, {4}, {1, 3, 1}, {0, 0, 5}};
        int[][] cost = {{3, 4, 5, 1, 2}, {3, 4, 3}, {4}, {4, 4, 1, 5, 1}, {1, 2, 2}, {5}, {2, 1, 1}, {1, 1, 1}};
        int[] e = {3, -1, 0, 4, 0, -1, 1, 2};
        for (int i = 0; i < gas.length; i++) {
            ck("bruteForce", e[i], bruteForce(gas[i], cost[i]));
            ck("greedyOnePass", e[i], greedyOnePass(gas[i], cost[i]));
            ck("minPrefix", e[i], minPrefix(gas[i], cost[i]));
        }
        Random rnd = new Random(2);
        for (int it = 0; it < 5000; it++) {
            int n = 1 + rnd.nextInt(8);
            int[] g = new int[n], c = new int[n];
            for (int i = 0; i < n; i++) { g[i] = rnd.nextInt(6); c[i] = rnd.nextInt(6); }
            int b = bruteForce(g, c);
            if (b != -1) {                                                       // the problem guarantees uniqueness; skip ambiguous inputs
                int count = 0;
                for (int s = 0; s < n; s++) { int[] gg = new int[n], cc = new int[n]; for (int i = 0; i < n; i++) { gg[i] = g[(s + i) % n]; cc[i] = c[(s + i) % n]; } if (bruteForce(gg, cc) == 0) count++; }
                if (count != 1) continue;
            }
            ck("random greedy", b, greedyOnePass(g, c));
            ck("random minPrefix", b, minPrefix(g, c));
        }
        System.out.println("LC 134: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
