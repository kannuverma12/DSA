package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 8 of 9

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q068 | LeetCode 102 - Binary Tree Level Order Traversal   [Medium]
 * Topics: Tree, BFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 102 - Binary Tree Level Order Traversal)
 *   https://leetcode.com/problems/binary-tree-level-order-traversal/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the root of a binary tree, return the level order traversal of its nodes' values. (i.e., from left to right,
 *   level by level).
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [3,9,20,null,null,15,7]
 *   Output: [[3],[9,20],[15,7]]
 *
 *   Example 2:
 *
 *   Input: root = [1]
 *   Output: [[1]]
 *
 *   Example 3:
 *
 *   Input: root = []
 *   Output: []
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [0, 2000].
 *   - -1000 <= Node.val <= 1000
 *
 * PROBLEM
 *   Return the node values level by level, left to right.   [3,9,20,null,null,15,7] -> [[3],[9,20],[15,7]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- THE BFS TEMPLATE (reused by ~15 tree problems)
 *   Queue-based BFS where every outer iteration drains EXACTLY the nodes present at the start
 *   (`size = queue.size()`): that grouping IS the level. Variants differ only in what you do per level
 *   (last node -> right side view, sum -> average of levels, alternate direction -> zigzag, reverse list
 *   at the end -> level order bottom-up).
 *
 * STEP 2: EDGE CASES
 *   - null root -> [] (empty list, NOT [[]])
 *   - single node ; skewed tree (width 1) ; complete tree (queue holds ~n/2 nodes)
 *   - do not read queue.size() inside the loop condition - it changes as children are added
 */
public class C08_LC0102_BinaryTreeLevelOrderTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1 (OPTIMAL, canonical): BFS draining one level at a time.
    // Time O(n)   Space O(w) (maximum level width, <= n/2)
    static List<List<Integer>> bfsBySize(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            int size = q.size();
            List<Integer> level = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                TreeNode n = q.poll();
                level.add(n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            res.add(level);
        }
        return res;
    }

    // APPROACH 2: Preorder DFS carrying the depth; level list created on first visit of that depth.
    // Time O(n)   Space O(h) recursion + output
    static List<List<Integer>> dfsByDepth(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(root, 0, res);
        return res;
    }

    private static void dfs(TreeNode n, int depth, List<List<Integer>> res) {
        if (n == null) return;
        if (depth == res.size()) res.add(new ArrayList<>());
        res.get(depth).add(n.val);
        dfs(n.left, depth + 1, res);
        dfs(n.right, depth + 1, res);
    }

    // APPROACH 3: BFS with two lists (current level / next level) - no queue, no size trick.
    // Time O(n)   Space O(w)
    static List<List<Integer>> twoLists(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        List<TreeNode> cur = new ArrayList<>();
        if (root != null) cur.add(root);
        while (!cur.isEmpty()) {
            List<TreeNode> next = new ArrayList<>();
            List<Integer> vals = new ArrayList<>();
            for (TreeNode n : cur) {
                vals.add(n.val);
                if (n.left != null) next.add(n.left);
                if (n.right != null) next.add(n.right);
            }
            res.add(vals);
            cur = next;
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Memorise `int size = q.size(); for (i < size) {...}` - this one line makes BFS level-aware.
     *  - "Per level" answer => BFS; "per depth" via recursion => pass `depth` and index into the result.
     *  - Bottom-up (107): Collections.reverse at the end. Zigzag (103): reverse every odd level
     *    (or insert at the front using a Deque).
     *  - Related: 103, 107, 199, 515, 637, 429 N-ary, 116/117, 662, 513 Bottom-left Value, 1161.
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
        Integer[][] in = {{3, 9, 20, null, null, 15, 7}, {1}, {}, {1, 2, null, 3, null, 4}, {1, null, 2, null, 3}, {1, 2, 3, 4, 5, 6, 7}};
        String[] e = {"[[3], [9, 20], [15, 7]]", "[[1]]", "[]", "[[1], [2], [3], [4]]", "[[1], [2], [3]]", "[[1], [2, 3], [4, 5, 6, 7]]"};
        for (int i = 0; i < in.length; i++) {
            ck("bfsBySize", e[i], bfsBySize(build(in[i])));
            ck("dfsByDepth", e[i], dfsByDepth(build(in[i])));
            ck("twoLists", e[i], twoLists(build(in[i])));
        }
        System.out.println("LC 102: all approaches passed");
    }

    private static void ck(String n, String e, List<List<Integer>> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
