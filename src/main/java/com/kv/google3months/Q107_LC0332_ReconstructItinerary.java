package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q107 | LeetCode 332 - Reconstruct Itinerary   [Hard]
 * Topics: DFS, Graph, Eulerian Path, Hierholzer's Algorithm
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 332 - Reconstruct Itinerary)
 *   https://leetcode.com/problems/reconstruct-itinerary/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a list of airline tickets where tickets[i] = [from_i, to_i] represent the departure and the arrival
 *   airports of one flight. Reconstruct the itinerary in order and return it.
 *
 *   All of the tickets belong to a man who departs from "JFK", thus, the itinerary must begin with "JFK". If there are
 *   multiple valid itineraries, you should return the itinerary that has the smallest lexical order when read as a single
 *   string.
 *
 *   - For example, the itinerary ["JFK", "LGA"] has a smaller lexical order than ["JFK", "LGB"].
 *
 *   You may assume all tickets form at least one valid itinerary. You must use all the tickets once and only once.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: tickets = [["MUC","LHR"],["JFK","MUC"],["SFO","SJC"],["LHR","SFO"]]
 *   Output: ["JFK","MUC","LHR","SFO","SJC"]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: tickets = [["JFK","SFO"],["JFK","ATL"],["SFO","ATL"],["ATL","JFK"],["ATL","SFO"]]
 *   Output: ["JFK","ATL","JFK","SFO","ATL","SFO"]
 *   Explanation: Another possible reconstruction is ["JFK","SFO","ATL","JFK","ATL","SFO"] but it is larger in lexical
 *   order.
 *
 *   Constraints:
 *
 *   - 1 <= tickets.length <= 300
 *   - tickets[i].length == 2
 *   - from_i.length == 3
 *   - to_i.length == 3
 *   - from_i and to_i consist of uppercase English letters.
 *   - from_i != to_i
 *
 * PROBLEM
 *   tickets[i] = [from, to]. Start at "JFK" and use EVERY ticket exactly once. If several itineraries exist
 *   return the LEXICOGRAPHICALLY smallest one (compare airport names left to right). A valid itinerary is
 *   guaranteed to exist.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- EULERIAN PATH (visit every EDGE once)
 *   "Use every ticket exactly once" = a path that traverses every edge of a directed multigraph exactly
 *   once. Not a Hamiltonian path (nodes) - that is the classic confusion.
 *   Two ways:
 *     (a) BACKTRACKING DFS over sorted adjacency lists: try destinations in lexical order, mark the ticket
 *         used, recurse, undo; the first complete path is the answer (correct but exponential worst case).
 *     (b) HIERHOLZER'S ALGORITHM: DFS that consumes edges (always the smallest destination first) and appends
 *         a node to the route only when it is STUCK (post-order); reverse at the end. O(E log E) because of
 *         the sorted/priority adjacency, and it never needs to backtrack.
 *
 * STEP 2: EDGE CASES
 *   - duplicate tickets (multigraph) - store multiplicity: list/priority queue holds repeats
 *   - dead-end branch must be visited LAST: Hierholzer handles it automatically via post-order
 *   - a node with no outgoing tickets at the end (the final airport)
 *   - all tickets form one cycle back to JFK
 */
public class Q107_LC0332_ReconstructItinerary {

    // APPROACH 1: Backtracking with sorted adjacency + used flags.
    // Time O(E^d) worst (exponential)   Space O(E)
    static List<String> backtracking(List<List<String>> tickets) {
        Map<String, List<String>> adj = new HashMap<>();
        for (List<String> t : tickets) adj.computeIfAbsent(t.get(0), k -> new ArrayList<>()).add(t.get(1));
        Map<String, boolean[]> used = new HashMap<>();
        for (Map.Entry<String, List<String>> e : adj.entrySet()) { Collections.sort(e.getValue()); used.put(e.getKey(), new boolean[e.getValue().size()]); }
        List<String> path = new ArrayList<>();
        path.add("JFK");
        dfs("JFK", tickets.size(), adj, used, path);
        return path;
    }

    private static boolean dfs(String cur, int remaining, Map<String, List<String>> adj, Map<String, boolean[]> used, List<String> path) {
        if (remaining == 0) return true;
        List<String> next = adj.get(cur);
        if (next == null) return false;
        boolean[] u = used.get(cur);
        for (int i = 0; i < next.size(); i++) {
            if (u[i] || (i > 0 && next.get(i).equals(next.get(i - 1)) && !u[i - 1])) continue;      // skip identical sibling branches
            u[i] = true;
            path.add(next.get(i));
            if (dfs(next.get(i), remaining - 1, adj, used, path)) return true;
            path.remove(path.size() - 1);
            u[i] = false;
        }
        return false;
    }

    // APPROACH 2 (OPTIMAL, expected): Hierholzer with a min-heap per airport; build the route in reverse.
    // Time O(E log E)   Space O(E)
    static List<String> hierholzerRecursive(List<List<String>> tickets) {
        Map<String, PriorityQueue<String>> adj = new HashMap<>();
        for (List<String> t : tickets) adj.computeIfAbsent(t.get(0), k -> new PriorityQueue<>()).add(t.get(1));
        LinkedList<String> route = new LinkedList<>();
        visit("JFK", adj, route);
        return route;
    }

    private static void visit(String airport, Map<String, PriorityQueue<String>> adj, LinkedList<String> route) {
        PriorityQueue<String> q = adj.get(airport);
        while (q != null && !q.isEmpty()) visit(q.poll(), adj, route);                  // consume the smallest ticket first
        route.addFirst(airport);                                                         // post-order, prepend = reversed
    }

    // APPROACH 3: Hierholzer, iterative (no recursion depth issues on 300+ chained tickets).
    // Time O(E log E)   Space O(E)
    static List<String> hierholzerIterative(List<List<String>> tickets) {
        Map<String, PriorityQueue<String>> adj = new HashMap<>();
        for (List<String> t : tickets) adj.computeIfAbsent(t.get(0), k -> new PriorityQueue<>()).add(t.get(1));
        Deque<String> stack = new ArrayDeque<>();
        LinkedList<String> route = new LinkedList<>();
        stack.push("JFK");
        while (!stack.isEmpty()) {
            PriorityQueue<String> q = adj.get(stack.peek());
            if (q != null && !q.isEmpty()) stack.push(q.poll());                         // walk forward
            else route.addFirst(stack.pop());                                            // stuck: finalise this airport
        }
        return route;
    }

    /*
     * TIPS & TRICKS
     *  - "Use every edge exactly once" => EULERIAN path/circuit => Hierholzer. Existence: directed graph needs
     *    out-degree - in-degree = 1 at the start, -1 at the end, 0 elsewhere (or all 0 for a circuit).
     *  - Hierholzer = DFS that appends a node when it has no unused edges left; reverse the result. Choosing
     *    the smallest neighbour first (min-heap) gives the lexicographically smallest route.
     *  - Hamiltonian (every NODE once) is NP-hard; Eulerian (every EDGE once) is linear. Do not mix them up.
     *  - Related: 753 Cracking the Safe (de Bruijn / Eulerian circuit), 2097 Valid Arrangement of Pairs,
     *    1202, 207/210 (DFS order), 126.
     */

    private static List<List<String>> tickets(String[]... t) {
        List<List<String>> r = new ArrayList<>();
        for (String[] x : t) r.add(Arrays.asList(x));
        return r;
    }

    public static void main(String[] args) {
        List<List<List<String>>> in = Arrays.asList(
            tickets(new String[] {"MUC", "LHR"}, new String[] {"JFK", "MUC"}, new String[] {"SFO", "SJC"}, new String[] {"LHR", "SFO"}),
            tickets(new String[] {"JFK", "SFO"}, new String[] {"JFK", "ATL"}, new String[] {"SFO", "ATL"}, new String[] {"ATL", "JFK"}, new String[] {"ATL", "SFO"}),
            tickets(new String[] {"JFK", "KUL"}, new String[] {"JFK", "NRT"}, new String[] {"NRT", "JFK"}),
            tickets(new String[] {"JFK", "A"}, new String[] {"JFK", "A"}, new String[] {"A", "JFK"}),
            tickets(new String[] {"JFK", "A"}));
        String[] e = {"[JFK, MUC, LHR, SFO, SJC]", "[JFK, ATL, JFK, SFO, ATL, SFO]", "[JFK, NRT, JFK, KUL]", "[JFK, A, JFK, A]", "[JFK, A]"};
        for (int i = 0; i < in.size(); i++) {
            ck("backtracking", e[i], backtracking(in.get(i)));
            ck("hierholzerRecursive", e[i], hierholzerRecursive(in.get(i)));
            ck("hierholzerIterative", e[i], hierholzerIterative(in.get(i)));
        }
        System.out.println("LC 332: all approaches passed");
    }

    private static void ck(String n, String e, List<String> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
