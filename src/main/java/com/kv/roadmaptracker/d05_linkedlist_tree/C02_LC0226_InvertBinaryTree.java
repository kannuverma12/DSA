package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 2 of 9

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 226 - Invert Binary Tree   [Easy]
 * Topics: Tree, DFS, BFS, Binary Tree
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/invert-binary-tree/)
 *   Given the root of a binary tree, mirror it (swap every node's left and right children)
 *   and return the root.
 *     [4,2,7,1,3,6,9] -> [4,7,2,9,6,3,1]      [2,1,3] -> [2,3,1]      [] -> []
 *   Constraints: 0..100 nodes.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "do the same thing at every node"
 *   Visit every node once (any order: pre, post, BFS) and swap its two children.
 *   It trains the most basic tree skill: trust the recursion for the subtrees.
 *
 * EDGE CASES
 *   - null root -> null
 *   - In-order traversal is a TRAP: after swapping at a node, "go right" visits the subtree
 *     you already inverted. Use pre-order, post-order or BFS.
 *
 * TIPS
 *   - Related: Symmetric Tree (LC 101) compares a tree with its mirror without building it;
 *     Same Tree (LC 100) is the same two-pointer recursion.
 */
public class C02_LC0226_InvertBinaryTree {

    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    /** Approach 1 - recursive (post-order). Time O(n), Space O(h). */
    static TreeNode recursive(TreeNode n) {
        if (n == null) return null;
        TreeNode l = recursive(n.left), r = recursive(n.right);
        n.left = r; n.right = l;
        return n;
    }

    /** Approach 2 - BFS, swap at each node. Time O(n), Space O(width). */
    static TreeNode bfs(TreeNode root) {
        if (root == null) return null;
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            TreeNode t = n.left; n.left = n.right; n.right = t;
            if (n.left != null) q.add(n.left);
            if (n.right != null) q.add(n.right);
        }
        return root;
    }

    public static void main(String[] args) {
        Random rnd = new Random(9);
        for (int t = 0; t < 1000; t++) {
            TreeNode a = random(rnd, 0), b = copy(a);
            String exp = mirrorString(a);
            String r1 = serial(recursive(a)), r2 = serial(bfs(b));
            if (!exp.equals(r1) || !exp.equals(r2)) throw new AssertionError(exp + " / " + r1 + " / " + r2);
        }
        TreeNode x = new TreeNode(2); x.left = new TreeNode(1); x.right = new TreeNode(3);
        if (!serial(recursive(x)).equals("(2 (3 # #) (1 # #))")) throw new AssertionError("example");
        System.out.println("LC 226: all approaches passed");
    }

    static TreeNode random(Random rnd, int d) {
        if (d > 6 || rnd.nextInt(4) == 0) return null;
        TreeNode n = new TreeNode(rnd.nextInt(100));
        n.left = random(rnd, d + 1); n.right = random(rnd, d + 1);
        return n;
    }

    static TreeNode copy(TreeNode n) {
        if (n == null) return null;
        TreeNode c = new TreeNode(n.val); c.left = copy(n.left); c.right = copy(n.right);
        return c;
    }

    static String serial(TreeNode n) {
        return n == null ? "#" : "(" + n.val + " " + serial(n.left) + " " + serial(n.right) + ")";
    }

    /** Independent oracle: serialise with children read in swapped order, without modifying. */
    static String mirrorString(TreeNode n) {
        return n == null ? "#" : "(" + n.val + " " + mirrorString(n.right) + " " + mirrorString(n.left) + ")";
    }
}
