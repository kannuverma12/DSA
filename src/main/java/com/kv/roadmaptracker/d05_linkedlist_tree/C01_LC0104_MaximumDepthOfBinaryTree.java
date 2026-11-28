package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 1 of 9

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 104 - Maximum Depth of Binary Tree   [Easy]
 * Topics: Tree, DFS, BFS, Binary Tree
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/maximum-depth-of-binary-tree/)
 *   Given the root of a binary tree, return its maximum depth: the number of nodes on the
 *   longest path from the root down to a leaf.
 *     [3,9,20,null,null,15,7] -> 3        [1,null,2] -> 2        [] -> 0
 *   Constraints: 0..10^4 nodes.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "ask the children, report to the parent"
 *   depth(node) = 1 + max(depth(left), depth(right)), depth(null) = 0.
 *   This is the simplest example of the post-order "return info upwards" pattern that solves
 *   diameter, balanced tree, max path sum (LC 124), LCA (LC 236)...
 *
 * EDGE CASES
 *   - empty tree -> 0 ; single node -> 1
 *   - a skewed tree with 10^4 nodes can overflow the recursion stack in some JVMs:
 *     the BFS / explicit-stack versions avoid that
 *
 * TIPS
 *   - BFS counts levels: process the queue one level (q.size()) at a time.
 *   - Minimum depth (LC 111) is NOT the mirror: a node with one child is not a leaf.
 */
public class C01_LC0104_MaximumDepthOfBinaryTree {

    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    /** Approach 1 - recursive DFS (post-order). Time O(n), Space O(h). */
    static int dfs(TreeNode n) {
        if (n == null) return 0;
        return 1 + Math.max(dfs(n.left), dfs(n.right));
    }

    /** Approach 2 - BFS level by level. Time O(n), Space O(width). */
    static int bfs(TreeNode root) {
        if (root == null) return 0;
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int depth = 0;
        while (!q.isEmpty()) {
            depth++;
            for (int sz = q.size(); sz > 0; sz--) {
                TreeNode n = q.poll();
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
        }
        return depth;
    }

    /** Approach 3 - iterative DFS with (node, depth) pairs. Time O(n), Space O(h). */
    static int iterativeDfs(TreeNode root) {
        if (root == null) return 0;
        Deque<Object[]> st = new ArrayDeque<>();
        st.push(new Object[]{root, 1});
        int best = 0;
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0]; int d = (Integer) top[1];
            best = Math.max(best, d);
            if (n.left != null) st.push(new Object[]{n.left, d + 1});
            if (n.right != null) st.push(new Object[]{n.right, d + 1});
        }
        return best;
    }

    public static void main(String[] args) {
        TreeNode t = new TreeNode(3);
        t.left = new TreeNode(9); t.right = new TreeNode(20);
        t.right.left = new TreeNode(15); t.right.right = new TreeNode(7);
        check(t, 3);
        check(null, 0);
        TreeNode chain = new TreeNode(0), c = chain;           // skewed tree, depth 3000
        for (int i = 1; i < 3000; i++) { c.right = new TreeNode(i); c = c.right; }
        check(chain, 3000);
        Random rnd = new Random(5);
        for (int k = 0; k < 500; k++) {
            int[] depth = new int[1];
            TreeNode r = random(rnd, 0, depth);
            check(r, depth[0]);
        }
        System.out.println("LC 104: all approaches passed");
    }

    static TreeNode random(Random rnd, int d, int[] maxDepth) {
        if (d > 8 || rnd.nextInt(4) == 0) return null;
        TreeNode n = new TreeNode(d);
        maxDepth[0] = Math.max(maxDepth[0], d + 1);
        n.left = random(rnd, d + 1, maxDepth);
        n.right = random(rnd, d + 1, maxDepth);
        return n;
    }

    private static void check(TreeNode r, int exp) {
        if (dfs(r) != exp || bfs(r) != exp || iterativeDfs(r) != exp) throw new AssertionError("expected " + exp);
    }
}
