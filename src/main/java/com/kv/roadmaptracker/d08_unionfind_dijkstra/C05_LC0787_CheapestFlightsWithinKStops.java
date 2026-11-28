package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 5 of 8

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q108 | LeetCode 787 - Cheapest Flights Within K Stops   [Medium]
 * Topics: Dynamic Programming, DFS, BFS, Graph, Heap, Shortest Path
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 787 - Cheapest Flights Within K Stops)
 *   https://leetcode.com/problems/cheapest-flights-within-k-stops/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There are n cities connected by some number of flights. You are given an array flights where flights[i] = [from_i,
 *   to_i, price_i] indicates that there is a flight from city from_i to city to_i with cost price_i.
 *
 *   You are also given three integers src, dst, and k, return the cheapest price from src to dst with at most k stops. If
 *   there is no such route, return -1.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 4, flights = [[0,1,100],[1,2,100],[2,0,100],[1,3,600],[2,3,200]], src = 0, dst = 3, k = 1
 *   Output: 700
 *   Explanation:
 *   The graph is shown above.
 *   The optimal path with at most 1 stop from city 0 to 3 is marked in red and has cost 100 + 600 = 700.
 *   Note that the path through cities [0,1,2,3] is cheaper but is invalid because it uses 2 stops.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 3, flights = [[0,1,100],[1,2,100],[0,2,500]], src = 0, dst = 2, k = 1
 *   Output: 200
 *   Explanation:
 *   The graph is shown above.
 *   The optimal path with at most 1 stop from city 0 to 2 is marked in red and has cost 100 + 100 = 200.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 3, flights = [[0,1,100],[1,2,100],[0,2,500]], src = 0, dst = 2, k = 0
 *   Output: 500
 *   Explanation:
 *   The graph is shown above.
 *   The optimal path with no stops from city 0 to 2 is marked in red and has cost 500.
 *
 *   Constraints:
 *
 *   - 2 <= n <= 100
 *   - 0 <= flights.length <= (n * (n - 1) / 2)
 *   - flights[i].length == 3
 *   - 0 <= from_i, to_i < n
 *   - from_i != to_i
 *   - 1 <= price_i <= 10^4
 *   - There will not be any multiple flights between two cities.
 *   - 0 <= src, dst, k < n
 *   - src != dst
 *
 * PROBLEM
 *   n cities, flights[i] = [from, to, price]. Find the CHEAPEST price from src to dst with AT MOST k stops
 *   (stops = intermediate cities, so at most k + 1 flights); return -1 if impossible.
 *   n=4, flights=[[0,1,100],[1,2,100],[2,0,100],[1,3,600],[2,3,200]], src=0, dst=3, k=1 -> 700
 *
 * STEP 1: RECOGNISE THE PATTERN  -- shortest path WITH A HOP LIMIT
 *   Plain Dijkstra fails: the cheapest path may use too many edges, while a more expensive path with fewer
 *   edges is the valid one. The hop count is part of the STATE. Options:
 *     (a) BELLMAN-FORD limited to k + 1 rounds (relax edges using the PREVIOUS round's distances only)
 *     (b) BFS / level-by-level with pruning on cost
 *     (c) DIJKSTRA over states (city, stopsUsed) ordered by cost
 *     (d) DP: best[stops][city]
 *
 * STEP 2: EDGE CASES
 *   - src == dst (cost 0 ; problem guarantees src != dst) ; k = 0 (direct flight only)
 *   - unreachable -> -1 ; cycles (never helpful, but BFS must not loop forever)
 *   - Bellman-Ford MUST copy the distance array each round, otherwise one round can chain several edges
 *     and break the "at most k+1 flights" limit
 */
public class C05_LC0787_CheapestFlightsWithinKStops {

    private static final int INF = Integer.MAX_VALUE / 2;

    // APPROACH 1 (OPTIMAL, simplest): Bellman-Ford limited to k + 1 relaxation rounds.
    // Time O(k * E)   Space O(n)
    static int bellmanFord(int n, int[][] flights, int src, int dst, int k) {
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        for (int round = 0; round <= k; round++) {
            int[] next = dist.clone();                                  // relax from the previous round's values only
            for (int[] f : flights) if (dist[f[0]] != INF && dist[f[0]] + f[2] < next[f[1]]) next[f[1]] = dist[f[0]] + f[2];
            dist = next;
        }
        return dist[dst] >= INF ? -1 : dist[dst];
    }

    // APPROACH 2: BFS level by level (a level = one more flight) with cost pruning.
    // Time O(k * E) worst   Space O(n + E)
    @SuppressWarnings("unchecked")
    static int bfsLevels(int n, int[][] flights, int src, int dst, int k) {
        List<int[]>[] adj = new List[n];
        for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
        for (int[] f : flights) adj[f[0]].add(new int[] {f[1], f[2]});
        int[] best = new int[n];
        Arrays.fill(best, INF);
        best[src] = 0;
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[] {src, 0});
        for (int stops = 0; stops <= k && !q.isEmpty(); stops++) {
            for (int size = q.size(); size > 0; size--) {
                int[] cur = q.poll();
                for (int[] nb : adj[cur[0]]) {
                    int cost = cur[1] + nb[1];
                    if (cost < best[nb[0]]) { best[nb[0]] = cost; q.add(new int[] {nb[0], cost}); }   // only cheaper arrivals matter
                }
            }
        }
        return best[dst] >= INF ? -1 : best[dst];
    }

    // APPROACH 3: Dijkstra over (city, flightsUsed) states keyed by cost.
    // Time O(E log E) (states bounded by n * (k + 2))   Space O(n * k)
    @SuppressWarnings("unchecked")
    static int dijkstraWithStops(int n, int[][] flights, int src, int dst, int k) {
        List<int[]>[] adj = new List[n];
        for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
        for (int[] f : flights) adj[f[0]].add(new int[] {f[1], f[2]});
        int[] fewestFlights = new int[n];                                // pruning: skip if we reached this city before with <= flights
        Arrays.fill(fewestFlights, Integer.MAX_VALUE);
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);       // {cost, city, flights}
        pq.add(new int[] {0, src, 0});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int cost = cur[0], city = cur[1], flightsUsed = cur[2];
            if (city == dst) return cost;                                // first pop of dst is the cheapest feasible
            if (flightsUsed > k || flightsUsed >= fewestFlights[city]) continue;
            fewestFlights[city] = flightsUsed;
            for (int[] nb : adj[city]) pq.add(new int[] {cost + nb[1], nb[0], flightsUsed + 1});
        }
        return -1;
    }

    // APPROACH 4: DP table dp[f][city] = cheapest cost to reach `city` using exactly <= f flights.
    // Time O(k * E)   Space O(k * n)
    static int dpTable(int n, int[][] flights, int src, int dst, int k) {
        int[][] dp = new int[k + 2][n];
        for (int[] row : dp) Arrays.fill(row, INF);
        for (int f = 0; f <= k + 1; f++) dp[f][src] = 0;
        for (int f = 1; f <= k + 1; f++)
            for (int[] fl : flights)
                if (dp[f - 1][fl[0]] != INF) dp[f][fl[1]] = Math.min(dp[f][fl[1]], dp[f - 1][fl[0]] + fl[2]);
        return dp[k + 1][dst] >= INF ? -1 : dp[k + 1][dst];
    }

    /*
     * TIPS & TRICKS
     *  - "Shortest path with at most K edges" => Bellman-Ford with K+1 rounds (copy the array each round!).
     *  - A constraint on edge count turns the state into (node, hops); plain Dijkstra on nodes is NOT enough.
     *  - Stops vs flights: k stops = k + 1 flights. Off-by-one is the main bug.
     *  - Related: 743 Network Delay Time, 1928 Minimum Cost to Reach Destination in Time, 2093, 1631, 1514,
     *    882, 1334, 505 The Maze II.
     */

    public static void main(String[] args) {
        int[] ns = {4, 3, 3, 4, 5, 2};
        int[][][] fl = {
            {{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}}, {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}},
            {{0, 1, 1}, {0, 2, 5}, {1, 2, 1}, {2, 3, 1}}, {{0, 1, 5}, {1, 2, 5}, {0, 3, 2}, {3, 1, 2}, {1, 4, 1}, {4, 2, 1}}, {{0, 1, 5}}
        };
        int[] src = {0, 0, 0, 0, 0, 1}, dst = {3, 2, 2, 3, 2, 0}, ks = {1, 1, 0, 1, 2, 3};
        int[] e = {700, 200, 500, 6, 7, -1};
        for (int i = 0; i < ns.length; i++) {
            ck("bellmanFord", e[i], bellmanFord(ns[i], fl[i], src[i], dst[i], ks[i]));
            ck("bfsLevels", e[i], bfsLevels(ns[i], fl[i], src[i], dst[i], ks[i]));
            ck("dijkstraWithStops", e[i], dijkstraWithStops(ns[i], fl[i], src[i], dst[i], ks[i]));
            ck("dpTable", e[i], dpTable(ns[i], fl[i], src[i], dst[i], ks[i]));
        }
        System.out.println("LC 787: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
