package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Stretch 1 of 2

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q220 | LeetCode 990 - Satisfiability of Equality Equations   [Medium]
 * Topics: Array, String, Union-Find, Graph
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 990 - Satisfiability of Equality Equations)
 *   https://leetcode.com/problems/satisfiability-of-equality-equations/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of strings equations that represent relationships between variables where each string
 *   equations[i] is of length 4 and takes one of two different forms: "x_i==y_i" or "x_i!=y_i".Here, x_i and y_i are
 *   lowercase letters (not necessarily different) that represent one-letter variable names.
 *
 *   Return true if it is possible to assign integers to variable names so as to satisfy all the given equations, or false
 *   otherwise.
 *
 *   Example 1:
 *
 *   Input: equations = ["a==b","b!=a"]
 *   Output: false
 *   Explanation: If we assign say, a = 1 and b = 1, then the first equation is satisfied, but not the second.
 *   There is no way to assign the variables to satisfy both equations.
 *
 *   Example 2:
 *
 *   Input: equations = ["b==a","a==b"]
 *   Output: true
 *   Explanation: We could assign a = 1 and b = 1 to satisfy both equations.
 *
 *   Constraints:
 *
 *   - 1 <= equations.length <= 500
 *   - equations[i].length == 4
 *   - equations[i][0] is a lowercase letter.
 *   - equations[i][1] is either '=' or '!'.
 *   - equations[i][2] is '='.
 *   - equations[i][3] is a lowercase letter.
 *
 * PROBLEM
 *   equations[i] has the form "a==b" or "a!=b" over single lowercase variables. Is there an assignment of INTEGERS to the
 *   variables that satisfies all equations?   ["a==b","b!=a"] -> false      ["b==a","a==b"] -> true
 *   ["a==b","b==c","a==c"] -> true      ["a==b","b!=c","c==a"] -> false
 *
 * STEP 1: RECOGNISE THE PATTERN  -- equality is an EQUIVALENCE relation => UNION-FIND, in two phases
 *   "==" is reflexive, symmetric and TRANSITIVE: it partitions the variables into equivalence classes (connected components).
 *     Phase 1: UNION the two variables of every "==" equation.
 *     Phase 2: for every "!=" equation, FIND both roots - if they are the same component the system is contradictory.
 *   The order matters: ALL equalities must be merged BEFORE any inequality is checked (a later "==" can invalidate an earlier
 *   "!=").  Graph view: connected components of the "==" graph, then verify no "!=" edge lies inside a component.
 *
 * STEP 2: EDGE CASES
 *   - "a!=a" (a variable differs from itself) -> immediately false ; "a==a" is always fine
 *   - inequality between variables that never appear in any equality (always satisfiable)
 *   - chains of equalities connecting two variables that appear in a "!=" far earlier in the list
 *   - the alphabet has only 26 variables: arrays instead of maps
 */
public class S01_LC0990_SatisfiabilityOfEqualityEquations {

    // APPROACH 1: Union-Find with path compression over the 26 letters.
    // Time O(n * alpha(26))   Space O(26)
    static boolean unionFind(String[] equations) {
        int[] parent = new int[26];
        for (int i = 0; i < 26; i++) parent[i] = i;
        for (String eq : equations)
            if (eq.charAt(1) == '=') parent[find(parent, eq.charAt(0) - 'a')] = find(parent, eq.charAt(3) - 'a');
        for (String eq : equations)
            if (eq.charAt(1) == '!' && find(parent, eq.charAt(0) - 'a') == find(parent, eq.charAt(3) - 'a')) return false;
        return true;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    // APPROACH 2: Graph + DFS component labelling of the "==" edges, then check the "!=" pairs.
    // Time O(n + 26^2)   Space O(26^2)
    static boolean dfsComponents(String[] equations) {
        @SuppressWarnings("unchecked")
        List<Integer>[] g = new List[26];
        for (int i = 0; i < 26; i++) g[i] = new ArrayList<>();
        for (String eq : equations)
            if (eq.charAt(1) == '=') { int a = eq.charAt(0) - 'a', b = eq.charAt(3) - 'a'; g[a].add(b); g[b].add(a); }
        int[] comp = new int[26];
        java.util.Arrays.fill(comp, -1);
        int id = 0;
        for (int v = 0; v < 26; v++) if (comp[v] == -1) label(v, id++, g, comp);
        for (String eq : equations)
            if (eq.charAt(1) == '!' && comp[eq.charAt(0) - 'a'] == comp[eq.charAt(3) - 'a']) return false;
        return true;
    }

    private static void label(int v, int id, List<Integer>[] g, int[] comp) {
        comp[v] = id;
        for (int w : g[v]) if (comp[w] == -1) label(w, id, g, comp);
    }

    // APPROACH 3: Brute force - try to assign each variable a value in 0..(#variables-1); check all equations.
    // (A valid assignment exists iff one exists with at most 26 distinct values, so the search space is bounded;
    // used only on tiny alphabets in the tests.)
    // Time O(m^m * n)   Space O(m)
    static boolean bruteForce(String[] equations) {
        boolean[] used = new boolean[26];
        for (String eq : equations) { used[eq.charAt(0) - 'a'] = true; used[eq.charAt(3) - 'a'] = true; }
        List<Integer> vars = new ArrayList<>();
        for (int i = 0; i < 26; i++) if (used[i]) vars.add(i);
        return assign(equations, vars, 0, new int[26]);
    }

    private static boolean assign(String[] equations, List<Integer> vars, int k, int[] value) {
        if (k == vars.size()) {
            for (String eq : equations) {
                boolean same = value[eq.charAt(0) - 'a'] == value[eq.charAt(3) - 'a'];
                if (eq.charAt(1) == '=' ? !same : same) return false;
            }
            return true;
        }
        for (int v = 0; v < vars.size(); v++) {
            value[vars.get(k)] = v;
            if (assign(equations, vars, k + 1, value)) return true;
        }
        return false;
    }

    /*
     * TIPS & TRICKS
     *  - "Equalities and inequalities among variables" => UNION-FIND for the equalities FIRST, then validate the
     *    inequalities against the final components. Never interleave.
     *  - Only 26 possible variables: arrays; for general names use a HashMap<String, Integer> id.
     *  - Same two-phase "merge, then verify" pattern: 399 Evaluate Division (weighted union-find), 721 Accounts Merge (Q050),
     *    547 (Q099), 684 Redundant Connection, 1319, 839.
     */

    public static void main(String[] args) {
        String[][] t = {{"a==b", "b!=a"}, {"b==a", "a==b"}, {"a==b", "b==c", "a==c"}, {"a==b", "b!=c", "c==a"}, {"c==c", "b==d", "x!=z"}, {"a!=a"}, {"a==a"}, {"a!=b", "b==c", "a==c"}, {"a==b", "c==d", "b!=c"}, {"a!=b", "b!=c", "c!=a"}};
        boolean[] e = {false, true, true, false, true, false, true, false, true, true};
        for (int i = 0; i < t.length; i++) {
            ck("unionFind", e[i], unionFind(t[i]));
            ck("dfsComponents", e[i], dfsComponents(t[i]));
            ck("bruteForce", e[i], bruteForce(t[i]));
        }
        System.out.println("LC 990: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
