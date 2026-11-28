package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 2 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * =====================================================================================
 * Q050 | LeetCode 721 - Accounts Merge   [Medium]
 * Topics: Array, Hash Table, String, DFS, Union-Find
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 721 - Accounts Merge)
 *   https://leetcode.com/problems/accounts-merge/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a list of accounts where each element accounts[i] is a list of strings, where the first element
 *   accounts[i][0] is a name, and the rest of the elements are emails representing emails of the account.
 *
 *   Now, we would like to merge these accounts. Two accounts definitely belong to the same person if there is some common
 *   email to both accounts. Note that even if two accounts have the same name, they may belong to different people as
 *   people could have the same name. A person can have any number of accounts initially, but all of their accounts
 *   definitely have the same name.
 *
 *   After merging the accounts, return the accounts in the following format: the first element of each account is the
 *   name, and the rest of the elements are emails in sorted order. The accounts themselves can be returned in any order.
 *
 *   Example 1:
 *
 *   Input: accounts = [["John","johnsmith@mail.com","john_newyork@mail.com"],["John","johnsmith@mail.com","john00@mail.com"],["Mary","mary@mail.com"],["John","johnnybravo@mail.com"]]
 *   Output: [["John","john00@mail.com","john_newyork@mail.com","johnsmith@mail.com"],["Mary","mary@mail.com"],["John","johnnybravo@mail.com"]]
 *   Explanation:
 *   The first and second John's are the same person as they have the common email "johnsmith@mail.com".
 *   The third John and Mary are different people as none of their email addresses are used by other accounts.
 *   We could return these lists in any order, for example the answer [['Mary', 'mary@mail.com'], ['John',
 *   'johnnybravo@mail.com'],
 *   ['John', 'john00@mail.com', 'john_newyork@mail.com', 'johnsmith@mail.com']] would still be accepted.
 *
 *   Example 2:
 *
 *   Input: accounts = [["Gabe","Gabe0@m.co","Gabe3@m.co","Gabe1@m.co"],["Kevin","Kevin3@m.co","Kevin5@m.co","Kevin0@m.co"],["Ethan","Ethan5@m.co","Ethan4@m.co","Ethan0@m.co"],["Hanzo","Hanzo3@m.co","Hanzo1@m.co","Hanzo0@m.co"],["Fern","Fern5@m.co","Fern1@m.co","Fern0@m.co"]]
 *   Output: [["Ethan","Ethan0@m.co","Ethan4@m.co","Ethan5@m.co"],["Gabe","Gabe0@m.co","Gabe1@m.co","Gabe3@m.co"],["Hanzo","Hanzo0@m.co","Hanzo1@m.co","Hanzo3@m.co"],["Kevin","Kevin0@m.co","Kevin3@m.co","Kevin5@m.co"],["Fern","Fern0@m.co","Fern1@m.co","Fern5@m.co"]]
 *
 *   Constraints:
 *
 *   - 1 <= accounts.length <= 1000
 *   - 2 <= accounts[i].length <= 10
 *   - 1 <= accounts[i][j].length <= 30
 *   - accounts[i][0] consists of English letters.
 *   - accounts[i][j] (for j > 0) is a valid email.
 *
 * PROBLEM
 *   accounts[i] = [name, email1, email2, ...]. Two accounts belong to the same person if they share
 *   ANY email (names may coincide for different people). Merge them; return each account as
 *   [name, sorted unique emails...] in any order.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- CONNECTED COMPONENTS
 *   "Merge items that share something, transitively" => graph connectivity: UNION-FIND (DSU) or DFS.
 *   Model choices:
 *     (a) DSU over ACCOUNT indices: the first time an email is seen remember its owner; if seen again,
 *         union(current account, owner)
 *     (b) Graph with EMAILS as nodes: connect all emails of an account to the account's first email;
 *         each DFS component = one person; name comes from any account that owns the component.
 *
 * STEP 2: EDGE CASES
 *   - same name, different people (must NOT merge by name)
 *   - transitive links: A-B share, B-C share => A, B, C merge
 *   - duplicate emails inside one account ; single-email accounts
 *   - output emails sorted (TreeSet) ; name = the shared name of the group
 */
public class C02_LC0721_AccountsMerge {

    // APPROACH 1: DFS over an email graph.
    // Time O(E log E) overall (sorting)   Space O(E)
    static List<List<String>> dfs(List<List<String>> accounts) {
        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, String> owner = new HashMap<>();
        for (List<String> acc : accounts) {
            String first = acc.get(1);
            for (int i = 1; i < acc.size(); i++) {
                String e = acc.get(i);
                owner.put(e, acc.get(0));
                adj.computeIfAbsent(e, k -> new HashSet<>()).add(first);
                adj.computeIfAbsent(first, k -> new HashSet<>()).add(e);
            }
        }
        Set<String> seen = new HashSet<>();
        List<List<String>> res = new ArrayList<>();
        for (String e : adj.keySet()) {
            if (seen.contains(e)) continue;
            TreeSet<String> comp = new TreeSet<>();
            explore(e, adj, seen, comp);
            List<String> row = new ArrayList<>();
            row.add(owner.get(e));
            row.addAll(comp);
            res.add(row);
        }
        return res;
    }

    private static void explore(String start, Map<String, Set<String>> adj, Set<String> seen, Set<String> comp) {
        java.util.ArrayDeque<String> st = new java.util.ArrayDeque<>();     // iterative to be safe on big components
        st.push(start);
        seen.add(start);
        while (!st.isEmpty()) {
            String u = st.pop();
            comp.add(u);
            for (String v : adj.get(u)) if (seen.add(v)) st.push(v);
        }
    }

    // APPROACH 2 (OPTIMAL, expected): Union-Find over account indices.
    // Time O(N * alpha + E log E)   Space O(E)
    static List<List<String>> unionFind(List<List<String>> accounts) {
        int n = accounts.size();
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        Map<String, Integer> emailOwner = new HashMap<>();
        for (int i = 0; i < n; i++)
            for (int j = 1; j < accounts.get(i).size(); j++) {
                String e = accounts.get(i).get(j);
                Integer prev = emailOwner.putIfAbsent(e, i);
                if (prev != null) parent[find(parent, i)] = find(parent, prev);
            }
        Map<Integer, TreeSet<String>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) {
            TreeSet<String> set = groups.computeIfAbsent(find(parent, i), k -> new TreeSet<>());
            for (int j = 1; j < accounts.get(i).size(); j++) set.add(accounts.get(i).get(j));
        }
        List<List<String>> res = new ArrayList<>();
        for (Map.Entry<Integer, TreeSet<String>> g : groups.entrySet()) {
            List<String> row = new ArrayList<>();
            row.add(accounts.get(g.getKey()).get(0));
            row.addAll(g.getValue());
            res.add(row);
        }
        return res;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    /*
     * TIPS & TRICKS
     *  - "Merge records that share a key (transitively)" => DSU. Union by KEY ownership: map each key
     *    to the first record that has it; later records union with that owner.
     *  - Do not merge by name - only by shared emails.
     *  - DSU needs path compression (and ideally union by rank) to be near O(1).
     *  - Related: 547 Provinces, 684/685 Redundant Connection, 990 Equality Equations, 128 (DSU view),
     *    1101, 1202 Smallest String With Swaps, 839 Similar String Groups, 399 Evaluate Division.
     */

    private static List<List<String>> acc(String[]... rows) {
        List<List<String>> r = new ArrayList<>();
        for (String[] row : rows) r.add(new ArrayList<>(Arrays.asList(row)));
        return r;
    }

    private static Set<List<String>> normalise(List<List<String>> in) {
        Set<List<String>> out = new HashSet<>();
        for (List<String> l : in) {
            List<String> c = new ArrayList<>(l.subList(1, l.size()));
            Collections.sort(c);
            c.add(0, l.get(0));
            out.add(c);
        }
        return out;
    }

    public static void main(String[] args) {
        List<List<String>> t1 = acc(new String[] {"John", "johnsmith@mail.com", "john_newyork@mail.com"},
            new String[] {"John", "johnsmith@mail.com", "john00@mail.com"}, new String[] {"Mary", "mary@mail.com"},
            new String[] {"John", "johnnybravo@mail.com"});
        List<List<String>> e1 = acc(new String[] {"John", "john00@mail.com", "john_newyork@mail.com", "johnsmith@mail.com"},
            new String[] {"Mary", "mary@mail.com"}, new String[] {"John", "johnnybravo@mail.com"});
        List<List<String>> t2 = acc(new String[] {"A", "a1", "a2"}, new String[] {"A", "a3", "a4"}, new String[] {"A", "a2", "a3"}, new String[] {"B", "b1"});
        List<List<String>> e2 = acc(new String[] {"A", "a1", "a2", "a3", "a4"}, new String[] {"B", "b1"});
        List<List<String>> t3 = acc(new String[] {"X", "x@m", "x@m"}, new String[] {"X", "y@m"});
        List<List<String>> e3 = acc(new String[] {"X", "x@m"}, new String[] {"X", "y@m"});
        List<List<List<String>>> in = Arrays.asList(t1, t2, t3), ex = Arrays.asList(e1, e2, e3);
        for (int i = 0; i < in.size(); i++) {
            Set<List<String>> exp = normalise(ex.get(i));
            if (!exp.equals(normalise(dfs(in.get(i))))) throw new AssertionError("dfs case " + i);
            if (!exp.equals(normalise(unionFind(in.get(i))))) throw new AssertionError("unionFind case " + i);
        }
        System.out.println("LC 721: all approaches passed");
    }
}
