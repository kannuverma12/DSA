package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Core 7 of 7

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * Q160 | LeetCode 124 - Binary Tree Maximum Path Sum   [Hard]
 * Topics: Dynamic Programming, Tree, DFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 124 - Binary Tree Maximum Path Sum)
 *   https://leetcode.com/problems/binary-tree-maximum-path-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A path in a binary tree is a sequence of nodes where each pair of adjacent nodes in the sequence has an edge
 *   connecting them. A node can only appear in the sequence at most once. Note that the path does not need to pass through
 *   the root.
 *
 *   The path sum of a path is the sum of the node's values in the path.
 *
 *   Given the root of a binary tree, return the maximum path sum of any non-empty path.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [1,2,3]
 *   Output: 6
 *   Explanation: The optimal path is 2 -> 1 -> 3 with a path sum of 2 + 1 + 3 = 6.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [-10,9,20,null,null,15,7]
 *   Output: 42
 *   Explanation: The optimal path is 15 -> 20 -> 7 with a path sum of 15 + 20 + 7 = 42.
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [1, 3 * 10^4].
 *   - -1000 <= Node.val <= 1000
 *
 * PROBLEM
 *   A PATH is any sequence of nodes where consecutive nodes are connected by an edge, each node appearing at
 *   most once; it need NOT pass through the root and must contain at least one node. Return the maximum sum of
 *   node values over all paths.   [1,2,3] -> 6      [-10,9,20,null,null,15,7] -> 42 (15 + 20 + 7)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the "two different quantities" tree DP
 *   For each node x we need TWO different numbers:
 *     gain(x)  = best sum of a path that STARTS at x and goes DOWN (one branch only) - this is what a PARENT can
 *                extend:   gain(x) = x.val + max(0, gain(left), gain(right))
 *     through(x) = best path that has x as its TOP (highest) node = x.val + max(0, gain(left)) + max(0, gain(right))
 *   The answer is the maximum through(x) over all nodes. `max(0, ...)` drops negative branches.
 *   Computing it bottom-up in a single post-order DFS = O(n). (Compare with Q-list diameter of a tree: same
 *   structure, but with sums.)
 *
 * STEP 2: EDGE CASES
 *   - all negative values -> the answer is the largest single node (the max(0, ...) trick keeps this right,
 *     but the global best must start at MIN_VALUE, not 0)
 *   - a single node ; a skewed tree (recursion depth) ; the best path ignores the root
 *   - return gain (single branch) to the parent but update the global answer with through (both branches)
 */
public class C07_LC0124_BinaryTreeMaximumPathSum {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1: Brute force - for EVERY node compute the best path through it with fresh downward searches.
    // Time O(n^2) on a skewed tree   Space O(h)
    static int bruteForce(TreeNode root) {
        int[] best = {Integer.MIN_VALUE};
        visit(root, best);
        return best[0];
    }

    private static void visit(TreeNode n, int[] best) {
        if (n == null) return;
        int through = n.val + Math.max(0, downward(n.left)) + Math.max(0, downward(n.right));
        best[0] = Math.max(best[0], through);
        visit(n.left, best);
        visit(n.right, best);
    }

    private static int downward(TreeNode n) {                              // best path starting at n going down (recomputed every time)
        if (n == null) return 0;
        return n.val + Math.max(0, Math.max(downward(n.left), downward(n.right)));
    }

    // APPROACH 2 (OPTIMAL): One post-order DFS returning the single-branch gain, updating a global maximum.
    // Time O(n)   Space O(h)
    static int postOrder(TreeNode root) {
        int[] best = {Integer.MIN_VALUE};
        gain(root, best);
        return best[0];
    }

    private static int gain(TreeNode n, int[] best) {
        if (n == null) return 0;
        int l = Math.max(0, gain(n.left, best)), r = Math.max(0, gain(n.right, best));
        best[0] = Math.max(best[0], n.val + l + r);                        // path that bends at n
        return n.val + Math.max(l, r);                                     // path a parent can extend
    }

    // APPROACH 3: Iterative post-order (explicit stack) for very deep trees.
    // Time O(n)   Space O(h)
    static int iterative(TreeNode root) {
        if (root == null) return 0;
        java.util.Map<TreeNode, Integer> gainOf = new java.util.IdentityHashMap<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root, lastVisited = null;
        int best = Integer.MIN_VALUE;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            TreeNode top = st.peek();
            if (top.right != null && top.right != lastVisited) { cur = top.right; continue; }
            st.pop();
            int l = Math.max(0, top.left == null ? 0 : gainOf.get(top.left));
            int r = Math.max(0, top.right == null ? 0 : gainOf.get(top.right));
            best = Math.max(best, top.val + l + r);
            gainOf.put(top, top.val + Math.max(l, r));
            lastVisited = top;
        }
        return best;
    }

    // APPROACH 4: Same DFS as Approach 2, but in the "find target node, then print path" style.
    //   Step 1 - findTopNode: post-order DFS; besides the best sum it remembers the TOP node where the best path
    //            bends (the analogue of "target leaf" in the root-to-leaf variant) and caches every node's gain.
    //   Step 2 - buildPath: from the top node walk DOWN the left side and the right side, each time following the
    //            child with the larger positive gain, and stitch  left chain + top + right chain  together.
    //   Note: the running best and the target node are kept in arrays (int[] / TreeNode[]) - a plain int
    //   parameter is passed BY VALUE in Java, so updates made in one subtree would be invisible to its sibling.
    // Time O(n)   Space O(n) for the gain cache
    static int maxSumPathWithNodes(TreeNode root) {
        if (root == null) return 0;
        Map<TreeNode, Integer> gainOf = new IdentityHashMap<>();
        int[] best = {Integer.MIN_VALUE};
        TreeNode[] top = new TreeNode[1];

        findTopNode(root, best, top, gainOf);                              // find the target (top) node and max sum

        List<Integer> path = buildPath(top[0], gainOf);                    // rebuild the nodes on the max sum path
        System.out.println("  max path sum " + best[0] + " via " + path);
        return best[0];
    }

    private static int findTopNode(TreeNode n, int[] best, TreeNode[] top, Map<TreeNode, Integer> gainOf) {
        if (n == null) return 0;
        int l = Math.max(0, findTopNode(n.left, best, top, gainOf));
        int r = Math.max(0, findTopNode(n.right, best, top, gainOf));
        if (n.val + l + r > best[0]) {                                     // a better path bends at n -> n is the new target
            best[0] = n.val + l + r;
            top[0] = n;
        }
        int g = n.val + Math.max(l, r);
        gainOf.put(n, g);
        return g;
    }

    private static List<Integer> buildPath(TreeNode top, Map<TreeNode, Integer> gainOf) {
        Deque<Integer> path = new ArrayDeque<>();
        for (TreeNode n = positive(top.left, gainOf); n != null; n = betterChild(n, gainOf)) path.addFirst(n.val);
        path.addLast(top.val);
        for (TreeNode n = positive(top.right, gainOf); n != null; n = betterChild(n, gainOf)) path.addLast(n.val);
        return new ArrayList<>(path);
    }

    private static TreeNode betterChild(TreeNode n, Map<TreeNode, Integer> gainOf) {   // child the downward chain continues into
        TreeNode l = positive(n.left, gainOf), r = positive(n.right, gainOf);
        if (l == null) return r;
        if (r == null) return l;
        return gainOf.get(l) >= gainOf.get(r) ? l : r;
    }

    private static TreeNode positive(TreeNode n, Map<TreeNode, Integer> gainOf) {      // keep a branch only if it adds > 0
        return n != null && gainOf.get(n) > 0 ? n : null;
    }

    /*
     * TIPS & TRICKS
     *  - Tree problems where the answer BENDS at a node (diameter 543, max path sum 124, longest univalue path 687,
     *    longest zigzag 1372): the DFS RETURNS the one-sided value for the parent and UPDATES a global with the
     *    two-sided value at the node.
     *  - Drop negative branches with max(0, child).
     *  - Initialise the global maximum with Integer.MIN_VALUE (all-negative trees!).
     *  - Related: 543, 687, 337 House Robber III, 968 Binary Tree Cameras, 437 Path Sum III, 113 Path Sum II (Q166).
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
        Integer[][] t = {{1, 2, 3}, {-10, 9, 20, null, null, 15, 7}, {-3}, {2, -1}, {-2, -1}, {5, 4, 8, 11, null, 13, 4, 7, 2, null, null, null, 1}, {1, -2, 3}, {9, 6, -3, null, null, -6, 2, null, null, 2, null, -6, -6, -6}};
        int[] e = {6, 42, -3, 2, -1, 48, 4, 16};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(build(t[i])));
            ck("postOrder", e[i], postOrder(build(t[i])));
            ck("iterative", e[i], iterative(build(t[i])));
            ck("maxSumPathWithNodes", e[i], maxSumPathWithNodes(build(t[i])));
        }
        System.out.println("LC 124: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
