package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q102 | LeetCode 1448 - Count Good Nodes in Binary Tree   [Medium]
 * Topics: Tree, DFS, BFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1448 - Count Good Nodes in Binary Tree)
 *   https://leetcode.com/problems/count-good-nodes-in-binary-tree/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a binary tree root, a node X in the tree is named good if in the path from root to X there are no nodes with a
 *   value greater than X.
 *
 *
 *
 *   Return the number of good nodes in the binary tree.
 *
 *
 *
 *
 *
 *   Example 1:
 *
 *
 *
 *   [image on LeetCode]
 *
 *
 *
 *
 *
 *   Input: root = [3,1,4,3,null,1,5]
 *   Output: 4
 *   Explanation: Nodes in blue are good.
 *   Root Node (3) is always a good node.
 *   Node 4 -> (3,4) is the maximum value in the path starting from the root.
 *   Node 5 -> (3,4,5) is the maximum value in the path
 *   Node 3 -> (3,1,3) is the maximum value in the path.
 *
 *
 *
 *   Example 2:
 *
 *
 *
 *   [image on LeetCode]
 *
 *
 *
 *
 *
 *   Input: root = [3,3,null,4,2]
 *   Output: 3
 *   Explanation: Node 2 -> (3, 3, 2) is not good, because "3" is higher than it.
 *
 *
 *
 *   Example 3:
 *
 *
 *
 *
 *
 *   Input: root = [1]
 *   Output: 1
 *   Explanation: Root is considered as good.
 *
 *
 *
 *
 *
 *   Constraints:
 *
 *
 *
 *
 *
 *   - The number of nodes in the binary tree is in the range [1, 10^5].
 *   - Each node's value is between [-10^4, 10^4].
 *
 * PROBLEM
 *   A node X is GOOD if, on the path from the root to X, no node has a value greater than X. Count the good
 *   nodes.   [3,1,4,3,null,1,5] -> 4 (nodes 3, 4, 3, 5)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "carry path state DOWN the tree"
 *   The condition depends only on the MAXIMUM value seen along the root-to-node path. So pass `maxSoFar`
 *   as a parameter in a preorder DFS (or store it alongside each node in the BFS queue):
 *       good = node.val >= maxSoFar ; recurse with max(maxSoFar, node.val)
 *   Top-down state passing (vs bottom-up return values) is the key distinction to practise.
 *
 * STEP 2: EDGE CASES
 *   - the root is always good ; single node -> 1
 *   - negative values (initialise maxSoFar with MIN_VALUE or the root value, not 0)
 *   - equal values count as good (>=, not >)
 *   - skewed (deep) trees -> recursion depth (use BFS/iterative DFS)
 */
public class Q102_LC1448_CountGoodNodesInBinaryTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1 (OPTIMAL, canonical): DFS passing the running maximum down.
    // Time O(n)   Space O(h)
    static int dfs(TreeNode root) { 
        return go(root, Integer.MIN_VALUE);
    }

    private static int go(TreeNode n, int max) {
        if (n == null) return 0;
        int self = n.val >= max ? 1 : 0;
        int next = Math.max(max, n.val);
        return self + go(n.left, next) + go(n.right, next);
    }

    // APPROACH 2: BFS where each queue entry carries the max of its root path.
    // Time O(n)   Space O(w)
    static int bfs(TreeNode root) {
        if (root == null) return 0;
        Deque<Object[]> q = new ArrayDeque<>();
        q.add(new Object[] {root, Integer.MIN_VALUE});
        int good = 0;
        while (!q.isEmpty()) {
            Object[] cur = q.poll();
            TreeNode n = (TreeNode) cur[0];
            int max = (Integer) cur[1];
            if (n.val >= max) good++;
            int next = Math.max(max, n.val);
            if (n.left != null) q.add(new Object[] {n.left, next});
            if (n.right != null) q.add(new Object[] {n.right, next});
        }
        return good;
    }

    // APPROACH 3: Iterative DFS with two parallel stacks (node, maxSoFar) - no recursion depth limit.
    // Time O(n)   Space O(h)
    static int iterativeDfs(TreeNode root) {
        if (root == null) return 0;
        Deque<TreeNode> nodes = new ArrayDeque<>();
        Deque<Integer> maxes = new ArrayDeque<>();
        nodes.push(root);
        maxes.push(Integer.MIN_VALUE);
        int good = 0;
        while (!nodes.isEmpty()) {
            TreeNode n = nodes.pop();
            int max = maxes.pop();
            if (n.val >= max) good++;
            int next = Math.max(max, n.val);
            if (n.right != null) { nodes.push(n.right); maxes.push(next); }
            if (n.left != null) { nodes.push(n.left); maxes.push(next); }
        }
        return good;
    }

    /*
     * TIPS & TRICKS
     *  - Two directions of information flow in tree recursion: TOP-DOWN (parameters: depth, max, parent,
     *    range) vs BOTTOM-UP (return values: height, sum, validity). Path-prefix conditions => top-down.
     *  - Same pattern: 98 Validate BST (range down), 437 Path Sum III (prefix sums down), 129 Sum Root to
     *    Leaf Numbers (value so far), 113 Path Sum II, 1026 Maximum Difference Between Node and Ancestor.
     *  - Initialise with MIN_VALUE so the root is always counted.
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
        Integer[][] t = {{3, 1, 4, 3, null, 1, 5}, {3, 3, null, 4, 2}, {1}, {}, {-1, -2, -3}, {5, 5, 5}, {2, 1, 3, 4}, {9, null, 8, null, 7, null, 6}, {1, 2, 3, 4, 5, 6, 7}};
        int[] e = {4, 3, 1, 0, 1, 3, 3, 1, 7};
        for (int i = 0; i < t.length; i++) {
            ck("dfs", e[i], dfs(build(t[i])));
            ck("bfs", e[i], bfs(build(t[i])));
            ck("iterativeDfs", e[i], iterativeDfs(build(t[i])));
        }
        System.out.println("LC 1448: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
