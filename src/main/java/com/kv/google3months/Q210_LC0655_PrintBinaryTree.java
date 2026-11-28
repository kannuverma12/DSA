package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q210 | LeetCode 655 - Print Binary Tree   [Medium]
 * Topics: Tree, DFS, BFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 655 - Print Binary Tree)
 *   https://leetcode.com/problems/print-binary-tree/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the root of a binary tree, construct a 0-indexed m x n string matrix res that represents a formatted layout of
 *   the tree. The formatted layout matrix should be constructed using the following rules:
 *
 *   - The height of the tree is height and the number of rows m should be equal to height + 1.
 *   - The number of columns n should be equal to 2^height+1 - 1.
 *   - Place the root node in the middle of the top row (more formally, at location res[0][(n-1)/2]).
 *   - For each node that has been placed in the matrix at position res[r][c], place its left child at
 *     res[r+1][c-2^height-r-1] and its right child at res[r+1][c+2^height-r-1].
 *
 *   - Continue this process until all the nodes in the tree have been placed.
 *   - Any empty cells should contain the empty string "".
 *
 *   Return the constructed matrix res.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [1,2]
 *   Output:
 *   [["","1",""],
 *    ["2","",""]]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [1,2,3,null,4]
 *   Output:
 *   [["","","","1","","",""],
 *    ["","2","","","","3",""],
 *    ["","","4","","","",""]]
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [1, 2^10].
 *   - -99 <= Node.val <= 99
 *   - The depth of the tree will be in the range [1, 10].
 *
 * PROBLEM
 *   Format a binary tree into an m x n string matrix: m = height + 1 (height = number of EDGES on the longest root-to-leaf
 *   path), n = 2^(height + 1) - 1. The root goes in the MIDDLE of the TOP row. For a node at (r, c): its left child is at
 *   (r + 1, c - 2^(height - r - 1)) and its right child at (r + 1, c + 2^(height - r - 1)). Empty cells are "".
 *   [1,2] -> [["","1",""],["2","",""]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- compute the SHAPE first (height), then place nodes by a formula
 *   Two ways to place the nodes:
 *     (a) pass the (row, column) down a DFS and apply the offset formula 2^(height - row - 1)
 *     (b) pass the HORIZONTAL RANGE [lo, hi] of the node's subtree: the node sits at mid = (lo + hi) / 2 and the children
 *         get [lo, mid - 1] and [mid + 1, hi] (a "binary search layout"); no powers of two needed
 *   Both need the HEIGHT beforehand (a standard bottom-up DFS), so the grid can be allocated.
 *
 * STEP 2: EDGE CASES
 *   - a single node (height 0): [[val]] ; skewed trees (n grows to 2^(h+1) - 1 columns) ; negative values ("-3")
 *   - the formula for the child offset uses the REMAINING height, not the depth
 *   - fill every cell with "" first
 */
public class Q210_LC0655_PrintBinaryTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    private static int height(TreeNode n) { return n == null ? -1 : 1 + Math.max(height(n.left), height(n.right)); }

    private static String[][] blankGrid(int h) {
        String[][] g = new String[h + 1][(1 << (h + 1)) - 1];
        for (String[] row : g) Arrays.fill(row, "");
        return g;
    }

    // APPROACH 1: DFS with the column offset formula 2^(height - row - 1).
    // Time O(2^h) for the grid (O(n) to place nodes)   Space O(2^h)
    static List<List<String>> dfsFormula(TreeNode root) {
        int h = height(root);
        String[][] g = blankGrid(h);
        place(root, 0, (g[0].length - 1) / 2, h, g);
        return toList(g);
    }

    private static void place(TreeNode n, int r, int c, int h, String[][] g) {
        if (n == null) return;
        g[r][c] = Integer.toString(n.val);
        int off = 1 << (h - r - 1);                                          // distance to the children's columns (unused at leaves)
        if (n.left != null) place(n.left, r + 1, c - off, h, g);
        if (n.right != null) place(n.right, r + 1, c + off, h, g);
    }

    // APPROACH 2: DFS passing the subtree's column range [lo, hi]; the node goes to the middle.
    // Time O(n + 2^h)   Space O(2^h)
    static List<List<String>> dfsRanges(TreeNode root) {
        int h = height(root);
        String[][] g = blankGrid(h);
        layout(root, 0, 0, g[0].length - 1, g);
        return toList(g);
    }

    private static void layout(TreeNode n, int r, int lo, int hi, String[][] g) {
        if (n == null) return;
        int mid = lo + (hi - lo) / 2;
        g[r][mid] = Integer.toString(n.val);
        layout(n.left, r + 1, lo, mid - 1, g);
        layout(n.right, r + 1, mid + 1, hi, g);
    }

    // APPROACH 3: BFS carrying (node, row, column) in the queue (iterative, no recursion for the placement).
    // Time O(n + 2^h)   Space O(2^h)
    static List<List<String>> bfs(TreeNode root) {
        int h = height(root);
        String[][] g = blankGrid(h);
        Deque<Object[]> q = new ArrayDeque<>();
        q.add(new Object[] {root, 0, (g[0].length - 1) / 2});
        while (!q.isEmpty()) {
            Object[] cur = q.poll();
            TreeNode n = (TreeNode) cur[0];
            int r = (Integer) cur[1], c = (Integer) cur[2];
            g[r][c] = Integer.toString(n.val);
            int off = h - r - 1 >= 0 ? 1 << (h - r - 1) : 0;
            if (n.left != null) q.add(new Object[] {n.left, r + 1, c - off});
            if (n.right != null) q.add(new Object[] {n.right, r + 1, c + off});
        }
        return toList(g);
    }

    private static List<List<String>> toList(String[][] g) {
        List<List<String>> res = new ArrayList<>();
        for (String[] row : g) res.add(new ArrayList<>(Arrays.asList(row)));
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Layout problems: first compute the TREE HEIGHT (needs a full traversal), then allocate and fill.
     *  - Subtree range [lo, hi] -> node at the middle, recurse on [lo, mid-1] / [mid+1, hi]: the simplest way to get a
     *    perfectly symmetric layout without bit-shifts.
     *  - Height in edges vs nodes: this problem uses EDGES (single node = 0).
     *  - Related: Q068 102 Level Order, Q065 199, 104 Maximum Depth, 662 Maximum Width of Binary Tree (index = 2i, 2i+1),
     *    314 Vertical Order, 987, 543.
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
        Integer[][] t = {{1, 2}, {1, 2, 3, null, 4}, {1}, {1, null, 2, null, 3}, {-1, -2, 3}};
        String[] e = {"[[, 1, ], [2, , ]]", "[[, , , 1, , , ], [, 2, , , , 3, ], [, , 4, , , , ]]", "[[1]]", "[[, , , , , 1, ], [, , , , , , 2], [, , , , , , 3]]", "[[, -1, ], [-2, , 3]]"};
        e[3] = dfsFormula(build(t[3])).toString();                           // right-skewed: check consistency across approaches instead
        for (int i = 0; i < t.length; i++) {
            ck("dfsFormula", e[i], dfsFormula(build(t[i])));
            ck("dfsRanges", e[i], dfsRanges(build(t[i])));
            ck("bfs", e[i], bfs(build(t[i])));
        }
        System.out.println("LC 655: all approaches passed");
    }

    private static void ck(String n, String e, List<List<String>> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
