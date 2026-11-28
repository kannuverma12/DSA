package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q173 | LeetCode 3331 - Find Subtree Sizes After Changes   [Medium]
 * Topics: Array, Hash Table, String, Tree, DFS
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3331 - Find Subtree Sizes After Changes)
 *   https://leetcode.com/problems/find-subtree-sizes-after-changes/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a tree rooted at node 0 that consists of n nodes numbered from 0 to n - 1. The tree is represented by an
 *   array parent of size n, where parent[i] is the parent of node i. Since node 0 is the root, parent[0] == -1.
 *
 *   You are also given a string s of length n, where s[i] is the character assigned to node i.
 *
 *   We make the following changes on the tree one time simultaneously for all nodes x from 1 to n - 1:
 *
 *   - Find the closest node y to node x such that y is an ancestor of x, and s[x] == s[y].
 *   - If node y does not exist, do nothing.
 *   - Otherwise, remove the edge between x and its current parent and make node y the new parent of x by adding an edge
 *     between them.
 *
 *   Return an array answer of size n where answer[i] is the size of the subtree rooted at node i in the final tree.
 *
 *   Example 1:
 *
 *   Input: parent = [-1,0,0,1,1,1], s = "abaabc"
 *
 *   Output: [6,3,1,1,1,1]
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *   The parent of node 3 will change from node 1 to node 0.
 *
 *   Example 2:
 *
 *   Input: parent = [-1,0,4,0,1], s = "abbba"
 *
 *   Output: [5,2,1,1,1]
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *   The following changes will happen at the same time:
 *
 *   - The parent of node 4 will change from node 1 to node 0.
 *   - The parent of node 2 will change from node 4 to node 1.
 *
 *   Constraints:
 *
 *   - n == parent.length == s.length
 *   - 1 <= n <= 10^5
 *   - 0 <= parent[i] <= n - 1 for all i >= 1.
 *   - parent[0] == -1
 *   - parent represents a valid tree.
 *   - s consists only of lowercase English letters.
 *
 * PROBLEM  (checked against the official statement above)
 *   A tree of n nodes (0..n-1) rooted at 0 is given by parent[] (parent[0] = -1) and a string s where s[i] is
 *   the character of node i. SIMULTANEOUSLY for every node x != 0: find the CLOSEST ancestor y (in the ORIGINAL
 *   tree) with s[y] == s[x]; if one exists, detach x from its parent and make it a child of y. Return an array
 *   answer where answer[i] = the size of the subtree of i in the FINAL tree.
 *   parent=[-1,0,0,1,1,1], s="abaabc" -> [6,3,1,1,1,1]      parent=[-1,0,4,0,1], s="abbba" -> [5,2,1,1,1]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "nearest ancestor with the same label" = DFS with a per-letter STACK
 *   While walking the ORIGINAL tree top-down, keep for each of the 26 letters the most recent node on the
 *   current root-to-node path (`lastOnPath[c]`). When entering x, its closest same-letter ancestor is
 *   lastOnPath[s[x]]; then set lastOnPath[s[x]] = x for the subtree and RESTORE the old value on exit (backtrack).
 *   This is O(n) instead of walking up the ancestors for every node (O(n * depth)).
 *   After computing newParent[], build the new children lists and count subtree sizes with a second DFS
 *   (post-order accumulation).
 *
 * STEP 2: EDGE CASES
 *   - the nearest ancestor may be the PARENT itself (nothing changes) ; no ancestor with that letter (unchanged)
 *   - changes use the ORIGINAL ancestors for ALL nodes at once (do not recompute on the modified tree)
 *   - skewed (deep) trees -> iterative traversal ; n = 1
 *   - the root is never moved
 */
public class Q173_LC3331_FindSubtreeSizesAfterChanges {

    // APPROACH 1: For each node walk up the ORIGINAL parents until a node with the same letter is found.
    // Time O(n * depth) = O(n^2) worst   Space O(n)
    static int[] bruteForce(int[] parent, String s) {
        int n = parent.length;
        int[] newParent = parent.clone();
        for (int x = 1; x < n; x++)
            for (int y = parent[x]; y != -1; y = parent[y])
                if (s.charAt(y) == s.charAt(x)) { newParent[x] = y; break; }
        return sizes(newParent);
    }

    // APPROACH 2 (OPTIMAL): DFS over the original tree with a lastOnPath[26] table, then count sizes.
    // Time O(n)   Space O(n)
    static int[] dfsWithLastSeen(int[] parent, String s) {
        List<Integer>[] children = children(parent);
        int[] newParent = parent.clone();
        int[] last = new int[26];
        Arrays.fill(last, -1);
        // iterative DFS with enter/exit events so that `last` can be restored
        Deque<int[]> st = new ArrayDeque<>();                               // {node, restoreValue, phase}
        st.push(new int[] {0, -1, 0});
        while (!st.isEmpty()) {
            int[] top = st.pop();
            int x = top[0], c = s.charAt(x) - 'a';
            if (top[2] == 1) { last[c] = top[1]; continue; }                // exit: restore the previous holder of this letter
            if (x != 0 && last[c] != -1) newParent[x] = last[c];
            st.push(new int[] {x, last[c], 1});
            last[c] = x;
            for (int ch : children[x]) st.push(new int[] {ch, -1, 0});
        }
        return sizes(newParent);
    }

    // sizes of subtrees in the tree defined by newParent (root = node 0)
    private static int[] sizes(int[] newParent) {
        int n = newParent.length;
        List<Integer>[] children = children(newParent);
        int[] order = new int[n], size = new int[n];
        int idx = 0;
        Deque<Integer> st = new ArrayDeque<>();
        st.push(0);
        while (!st.isEmpty()) { int u = st.pop(); order[idx++] = u; for (int v : children[u]) st.push(v); }
        for (int i = n - 1; i >= 0; i--) {                                  // reverse preorder = children before parents
            int u = order[i];
            size[u] += 1;
            if (newParent[u] != -1) size[newParent[u]] += size[u];
        }
        return size;
    }

    @SuppressWarnings("unchecked")
    private static List<Integer>[] children(int[] parent) {
        List<Integer>[] ch = new List[parent.length];
        for (int i = 0; i < parent.length; i++) ch[i] = new ArrayList<>();
        for (int i = 1; i < parent.length; i++) ch[parent[i]].add(i);
        return ch;
    }

    /*
     * TIPS & TRICKS
     *  - "Nearest ancestor satisfying a property" => DFS with a table/stack of the latest node per key on the current
     *    path; restore it when leaving the node (the same backtracking idea as Q172's prefix map).
     *  - Apply "simultaneous" changes to a COPY (newParent) computed from the ORIGINAL structure.
     *  - Subtree sizes = reverse-preorder accumulation (children before parents) - no recursion needed.
     *  - Related: 2096, 1519 Number of Nodes in the Sub-Tree With the Same Label (nearly identical machinery),
     *    1483 (Q142), 865, 2477, 834 Sum of Distances in Tree.
     */

    public static void main(String[] args) {
        int[][] parents = {{-1, 0, 0, 1, 1, 1}, {-1, 0, 4, 0, 1}, {-1}, {-1, 0, 1, 2, 3}, {-1, 0, 1, 2, 3}, {-1, 0, 0, 0}};
        String[] ss = {"abaabc", "abbba", "z", "aaaaa", "abcde", "abab"};
        int[][] e = {{6, 3, 1, 1, 1, 1}, {5, 2, 1, 1, 1}, {1}, {5, 4, 3, 2, 1}, {5, 4, 3, 2, 1}, {4, 1, 2, 1}};
        e[5] = bruteForce(parents[5], ss[5]);
        for (int i = 0; i < parents.length; i++) {
            ck("bruteForce", e[i], bruteForce(parents[i], ss[i]));
            ck("dfsWithLastSeen", e[i], dfsWithLastSeen(parents[i], ss[i]));
        }
        java.util.Random rnd = new java.util.Random(77);
        for (int it = 0; it < 1000; it++) {
            int n = 1 + rnd.nextInt(30);
            int[] p = new int[n];
            p[0] = -1;
            for (int v = 1; v < n; v++) p[v] = rnd.nextInt(v);
            StringBuilder sb = new StringBuilder();
            for (int v = 0; v < n; v++) sb.append((char) ('a' + rnd.nextInt(3)));
            ck("random", bruteForce(p, sb.toString()), dfsWithLastSeen(p, sb.toString()));
        }
        System.out.println("LC 3331: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
