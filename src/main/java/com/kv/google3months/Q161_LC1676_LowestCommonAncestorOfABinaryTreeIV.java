package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * Q161 | LeetCode 1676 - Lowest Common Ancestor of a Binary Tree IV   [Medium]   (premium problem)
 * Topics: Hash Table, Tree, DFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1676 - Lowest Common Ancestor of a Binary Tree IV)
 *   https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree-iv/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   Given the root of a binary tree and an ARRAY of nodes (all of which exist in the tree), return their lowest
 *   common ancestor: the lowest node that has every node of the array in its subtree (a node counts as its
 *   own descendant). Values are unique.
 *   tree [3,5,1,6,2,0,8,null,null,7,4], nodes = [4,7] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the two-node LCA recursion works unchanged for MANY nodes
 *   Classic LCA (236) returns, for a subtree: "the node if it is one of the targets, else the LCA found in the
 *   left/right parts, else null". With a SET of targets the same post-order does the job:
 *        if root is null or root in targets -> return root
 *        left = lca(root.left), right = lca(root.right)
 *        if both non-null -> root is the first point where targets meet -> return root
 *        else return whichever is non-null
 *   Because all targets are guaranteed to exist, a non-null result from both sides (or a target hit) means the
 *   targets are split here, i.e. this node is the LCA.
 *
 * STEP 2: EDGE CASES
 *   - a single target -> that node ; all nodes of the tree ; targets on a single root-to-leaf path -> the
 *     TOPMOST target (it is its own ancestor)
 *   - targets given as nodes (use identity), not values ; unique values guaranteed
 *   - stop descending below a target: its subtree cannot contain a LOWER answer than the target itself
 */
public class Q161_LC1676_LowestCommonAncestorOfABinaryTreeIV {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1: Fold the classic two-node LCA over the array: lca(lca(a, b), c), ...
    // Time O(n * k)   Space O(h)
    static TreeNode pairwiseFold(TreeNode root, TreeNode[] nodes) {
        TreeNode cur = nodes[0];
        for (int i = 1; i < nodes.length; i++) cur = lca2(root, cur, nodes[i]);
        return cur;
    }

    private static TreeNode lca2(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode l = lca2(root.left, p, q), r = lca2(root.right, p, q);
        return l != null && r != null ? root : l != null ? l : r;
    }

    // APPROACH 2 (OPTIMAL): One post-order DFS with a HashSet of targets.
    // Time O(n)   Space O(h + k)
    static TreeNode singleDfs(TreeNode root, TreeNode[] nodes) {
        Set<TreeNode> targets = new HashSet<>();
        for (TreeNode n : nodes) targets.add(n);
        return dfs(root, targets);
    }

    private static TreeNode dfs(TreeNode n, Set<TreeNode> targets) {
        if (n == null || targets.contains(n)) return n;                    // a target: nothing below it can beat it
        TreeNode l = dfs(n.left, targets), r = dfs(n.right, targets);
        return l != null && r != null ? n : l != null ? l : r;
    }

    // APPROACH 3: Parent pointers + depths: repeatedly lift the deeper of two candidates (no recursion on the tree
    // itself except for building the maps).
    // Time O(n + k * h)   Space O(n)
    static TreeNode parentPointers(TreeNode root, TreeNode[] nodes) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        Map<TreeNode, Integer> depth = new HashMap<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        parent.put(root, null);
        depth.put(root, 0);
        st.push(root);
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            for (TreeNode c : new TreeNode[] {n.left, n.right})
                if (c != null) { parent.put(c, n); depth.put(c, depth.get(n) + 1); st.push(c); }
        }
        TreeNode cur = nodes[0];
        for (int i = 1; i < nodes.length; i++) {
            TreeNode a = cur, b = nodes[i];
            while (a != b) {
                if (depth.get(a) >= depth.get(b)) a = parent.get(a); else b = parent.get(b);
            }
            cur = a;
        }
        return cur;
    }

    /*
     * TIPS & TRICKS
     *  - LCA family template (236): post-order, `return node if node is a target; if both sides non-null return
     *    node; else the non-null side`. With a SET of targets it generalises to LCA of many nodes (1676).
     *  - If the nodes might NOT exist (1644 LCA II) count how many targets were seen in the DFS.
     *  - With parent pointers (1650 LCA III): climb the deeper pointer until they meet.
     *  - BST version (Q041 235) uses the value ordering instead.
     *  - Related: 235 (Q041), 236, 1644, 1650, 865 Smallest Subtree with all the Deepest Nodes, 1123.
     */

    static TreeNode build(Integer... v) {
        if (v.length == 0 || v[0] == null) return null;
        TreeNode root = new TreeNode(v[0]);
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < v.length) {
            TreeNode n = q.poll();
            if (i < v.length && v[i] != null) { n.left = new TreeNode(v[i]); q.add(n.left); }
            i++;
            if (i < v.length && v[i] != null) { n.right = new TreeNode(v[i]); q.add(n.right); }
            i++;
        }
        return root;
    }

    static TreeNode find(TreeNode n, int val) {
        if (n == null || n.val == val) return n;
        TreeNode l = find(n.left, val);
        return l != null ? l : find(n.right, val);
    }

    public static void main(String[] args) {
        TreeNode root = build(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        int[][] queries = {{4, 7}, {1}, {7, 6, 2, 4}, {0, 8}, {6, 7}, {5, 1}, {4, 7, 8}, {2, 4, 7}, {3}, {6, 2, 0}};
        int[] expected = {2, 1, 5, 1, 5, 3, 3, 2, 3, 3};
        for (int i = 0; i < queries.length; i++) {
            TreeNode[] nodes = new TreeNode[queries[i].length];
            for (int j = 0; j < nodes.length; j++) nodes[j] = find(root, queries[i][j]);
            ck("pairwiseFold", expected[i], pairwiseFold(root, nodes));
            ck("singleDfs", expected[i], singleDfs(root, nodes));
            ck("parentPointers", expected[i], parentPointers(root, nodes));
        }
        System.out.println("LC 1676: all approaches passed");
    }

    private static void ck(String n, int e, TreeNode g) { if (g == null || g.val != e) throw new AssertionError(n + " expected " + e + " got " + (g == null ? "null" : g.val)); }
}
