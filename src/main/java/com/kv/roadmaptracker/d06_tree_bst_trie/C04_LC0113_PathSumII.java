package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Core 4 of 7

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q166 | LeetCode 113 - Path Sum II   [Medium]
 * Topics: Backtracking, Tree, DFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 113 - Path Sum II)
 *   https://leetcode.com/problems/path-sum-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the root of a binary tree and an integer targetSum, return all root-to-leaf paths where the sum of the node
 *   values in the path equals targetSum. Each path should be returned as a list of the node values, not node references.
 *
 *   A root-to-leaf path is a path starting from the root and ending at any leaf node. A leaf is a node with no children.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [5,4,8,11,null,13,4,7,2,null,null,5,1], targetSum = 22
 *   Output: [[5,4,11,2],[5,8,4,5]]
 *   Explanation: There are two paths whose sum equals targetSum:
 *   5 + 4 + 11 + 2 = 22
 *   5 + 8 + 4 + 5 = 22
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [1,2,3], targetSum = 5
 *   Output: []
 *
 *   Example 3:
 *
 *   Input: root = [1,2], targetSum = 0
 *   Output: []
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [0, 5000].
 *   - -1000 <= Node.val <= 1000
 *   - -1000 <= targetSum <= 1000
 *
 * PROBLEM
 *   Return all ROOT-TO-LEAF paths whose node values sum to targetSum (each path as a list of values).
 *   [5,4,8,11,null,13,4,7,2,null,null,5,1], 22 -> [[5,4,11,2],[5,8,4,5]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- DFS + a shared PATH list with backtracking (choose / explore / un-choose)
 *   Walk down carrying the remaining sum. Append the node to the shared path; at a LEAF (both children null) check
 *   `remaining == node.val` and record a COPY of the path; then recurse into the children and finally REMOVE the
 *   node from the path (backtrack). Because the same list is reused, copying on record is essential.
 *   A path must end at a LEAF - a partial path that happens to match the target is NOT valid.
 *
 * STEP 2: EDGE CASES
 *   - empty tree -> [] ; a single node equal to the target -> [[val]] (the root is a leaf)
 *   - NEGATIVE values and zeros (no pruning on "sum exceeded") ; several paths with the same values
 *   - an internal node whose prefix sum equals the target is not an answer unless it is a leaf
 *   - deep trees -> iterative version
 */
public class C04_LC0113_PathSumII {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1 (OPTIMAL, canonical): DFS with a shared path and backtracking.
    // Time O(n^2) worst (copying paths)   Space O(h) + output
    static List<List<Integer>> backtracking(TreeNode root, int target) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(root, target, new ArrayList<>(), res);
        return res;
    }

    private static void dfs(TreeNode n, int rem, List<Integer> path, List<List<Integer>> res) {
        if (n == null) return;
        path.add(n.val);
        if (n.left == null && n.right == null && rem == n.val) 
            res.add(new ArrayList<>(path));
        dfs(n.left, rem - n.val, path, res);
        dfs(n.right, rem - n.val, path, res);
        path.remove(path.size() - 1);                                      // un-choose
    }

    // APPROACH 2: DFS passing an immutable copy of the path down (no explicit backtracking, more allocation).
    // Time O(n^2)   Space O(n * h)
    static List<List<Integer>> copyingDfs(TreeNode root, int target) {
        List<List<Integer>> res = new ArrayList<>();
        walk(root, target, new ArrayList<>(), res);
        return res;
    }

    private static void walk(TreeNode n, int rem, List<Integer> pathSoFar, List<List<Integer>> res) {
        if (n == null) return;
        List<Integer> path = new ArrayList<>(pathSoFar);
        path.add(n.val);
        if (n.left == null && n.right == null) { if (rem == n.val) res.add(path); return; }
        walk(n.left, rem - n.val, path, res);
        walk(n.right, rem - n.val, path, res);
    }

    // APPROACH 3: Iterative DFS with parallel stacks of (node, remaining, path).
    // Time O(n^2)   Space O(n * h)
    static List<List<Integer>> iterative(TreeNode root, int target) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> nodes = new ArrayDeque<>();
        Deque<Integer> rems = new ArrayDeque<>();
        Deque<List<Integer>> paths = new ArrayDeque<>();
        nodes.push(root);
        rems.push(target);
        paths.push(new ArrayList<>());
        while (!nodes.isEmpty()) {
            TreeNode n = nodes.pop();
            int rem = rems.pop();
            List<Integer> path = new ArrayList<>(paths.pop());
            path.add(n.val);
            if (n.left == null && n.right == null) { if (rem == n.val) res.add(path); continue; }
            if (n.right != null) { nodes.push(n.right); rems.push(rem - n.val); paths.push(path); }
            if (n.left != null) { nodes.push(n.left); rems.push(rem - n.val); paths.push(path); }
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "List ALL root-to-leaf paths with property X" => DFS + shared path + undo; copy only when recording.
     *  - Leaf test first: `left == null && right == null`; compare the REMAINING sum with the leaf's value.
     *  - Do not prune on `rem < 0` - negative node values exist.
     *  - Count-only versions: 112 Path Sum (boolean), 437 Path Sum III (any start/end: prefix sums + hash),
     *    257 Binary Tree Paths, 129 Sum Root to Leaf Numbers, 988 Smallest String Starting From Leaf.
     *  - Related backtracking template: Q051 subsets, Q158 combination sum, Q097 palindrome partitioning.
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

    public static void main(String[] args) {
        Integer[][] t = {{5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1}, {1, 2, 3}, {1, 2}, {}, {1}, {-2, null, -3}, {0, 1, 1}, {1, -2, -3, 1, 3, -2, null, -1}};
        int[] target = {22, 5, 0, 0, 1, -5, 1, -1};
        String[] e = {"[5, 4, 11, 2]|[5, 8, 4, 5]", "", "", "", "[1]", "[-2, -3]", "[0, 1]|[0, 1]", "[1, -2, 1, -1]"};
        for (int i = 0; i < t.length; i++) {
            ck("backtracking", e[i], backtracking(build(t[i]), target[i]));
            ck("copyingDfs", e[i], copyingDfs(build(t[i]), target[i]));
            ck("iterative", e[i], iterative(build(t[i]), target[i]));
        }
        System.out.println("LC 113: all approaches passed");
    }

    // expected paths are given as "path|path|..." (order-insensitive comparison)
    private static void ck(String n, String e, List<List<Integer>> g) {
        List<String> got = new ArrayList<>();
        for (List<Integer> l : g) got.add(l.toString());
        java.util.Collections.sort(got);
        List<String> exp = new ArrayList<>();
        if (!e.isEmpty()) exp.addAll(java.util.Arrays.asList(e.split("\\|")));
        java.util.Collections.sort(exp);
        if (!got.equals(exp)) throw new AssertionError(n + " expected " + exp + " got " + got);
    }
}
