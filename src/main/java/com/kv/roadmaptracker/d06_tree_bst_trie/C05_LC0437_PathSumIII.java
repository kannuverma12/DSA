package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Core 5 of 7

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q172 | LeetCode 437 - Path Sum III   [Medium]
 * Topics: Tree, DFS, Binary Tree, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 437 - Path Sum III)
 *   https://leetcode.com/problems/path-sum-iii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the root of a binary tree and an integer targetSum, return the number of paths where the sum of the values along
 *   the path equals targetSum.
 *
 *   The path does not need to start or end at the root or a leaf, but it must go downwards (i.e., traveling only from
 *   parent nodes to child nodes).
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [10,5,-3,3,2,null,11,3,-2,null,1], targetSum = 8
 *   Output: 3
 *   Explanation: The paths that sum to 8 are shown.
 *
 *   Example 2:
 *
 *   Input: root = [5,4,8,11,null,13,4,7,2,null,null,5,1], targetSum = 22
 *   Output: 3
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [0, 1000].
 *   - -10^9 <= Node.val <= 10^9
 *   - -1000 <= targetSum <= 1000
 *
 * PROBLEM
 *   Count the paths whose values sum to targetSum. A path may START and END at ANY node but must go DOWNWARD only
 *   (parent -> child).   [10,5,-3,3,2,null,11,3,-2,null,1], 8 -> 3 (5+3, 5+2+1, -3+11)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- PREFIX SUMS on a root-to-node path (Q042 560 on a tree)
 *   Along any root-to-node path the downward paths ending at the current node are the SUFFIXES of that path. With
 *   prefix[node] = sum from the root to the node, a downward path (ancestor -> node) has sum
 *   prefix[node] - prefix[ancestor's parent]. Count ancestors whose prefix equals prefix[node] - target using a
 *   HashMap<prefix, frequency> that holds ONLY the current root-to-node path: add the node's prefix when entering,
 *   REMOVE it when leaving (backtracking), because paths in other branches are not ancestors.
 *
 * STEP 2: EDGE CASES
 *   - negative values and zeros (no pruning by sum) ; the path may be a single node
 *   - seed the map with {0 : 1} (a path starting at the root)
 *   - undo the map update after both children (otherwise sibling subtrees leak into each other)
 *   - sums need long when values reach 10^9 over 1000 nodes
 */
public class C05_LC0437_PathSumIII {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1: Brute force - DFS from every node counting downward paths starting there.
    // Time O(n^2) worst (O(n log n) balanced)   Space O(h)
    static int bruteForce(TreeNode root, int target) {
        if (root == null) return 0;
        return from(root, (long) target) + bruteForce(root.left, target) + bruteForce(root.right, target);
    }

    private static int from(TreeNode n, long rem) {
        if (n == null) return 0;
        int here = n.val == rem ? 1 : 0;
        return here + from(n.left, rem - n.val) + from(n.right, rem - n.val);
    }

    // APPROACH 2 (OPTIMAL): Prefix-sum HashMap with backtracking.
    // Time O(n)   Space O(h)
    static int prefixSum(TreeNode root, int target) {
        Map<Long, Integer> freq = new HashMap<>();
        freq.put(0L, 1);
        return dfs(root, 0L, target, freq);
    }

    private static int dfs(TreeNode n, long prefix, int target, Map<Long, Integer> freq) {
        if (n == null) return 0;
        prefix += n.val;
        int count = freq.getOrDefault(prefix - target, 0);                 // ancestors with the matching prefix
        freq.merge(prefix, 1, Integer::sum);
        count += dfs(n.left, prefix, target, freq) + dfs(n.right, prefix, target, freq);
        freq.merge(prefix, -1, Integer::sum);                              // leave this node: undo
        return count;
    }

    // APPROACH 3: Same idea iteratively (explicit stack with enter/exit markers) for very deep trees.
    // Time O(n)   Space O(h)
    static int prefixSumIterative(TreeNode root, int target) {
        if (root == null) return 0;
        Map<Long, Integer> freq = new HashMap<>();
        freq.put(0L, 1);
        int count = 0;
        Deque<Object[]> st = new ArrayDeque<>();                           // {node, prefixBeforeNode, entered?}
        st.push(new Object[] {root, 0L, false});
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0];
            long prefix = (Long) top[1] + n.val;
            if ((Boolean) top[2]) { freq.merge(prefix, -1, Integer::sum); continue; }          // exit: undo
            count += freq.getOrDefault(prefix - target, 0);
            freq.merge(prefix, 1, Integer::sum);
            st.push(new Object[] {n, top[1], true});                       // schedule the exit after both children
            if (n.right != null) st.push(new Object[] {n.right, prefix, false});
            if (n.left != null) st.push(new Object[] {n.left, prefix, false});
        }
        return count;
    }

    /*
     * TIPS & TRICKS
     *  - "Count paths with a given sum" on a tree => prefix sums + HashMap exactly like arrays (Q042), BUT the map
     *    must describe only the CURRENT ROOT-TO-NODE path: increment on entry, decrement on exit.
     *  - Seed {0:1} so that paths starting at the root are counted.
     *  - Downward-only paths make the "ancestor prefix" argument valid; arbitrary paths (124 Q160) need the
     *    bend-at-node DP instead.
     *  - Related: 112/113 Path Sum (Q166), 560, 1248, 666, 124, 543, 129, 988.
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
        Integer[][] t = {{10, 5, -3, 3, 2, null, 11, 3, -2, null, 1}, {5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1}, {}, {1}, {1, -2, -3, 1, 3, -2, null, -1}, {0, 1, 1}, {1, null, 2, null, 3, null, 4, null, 5}};
        int[] target = {8, 22, 0, 1, -1, 1, 3};
        int[] e = {3, 3, 0, 1, 4, 4, 2};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(build(t[i]), target[i]));
            ck("prefixSum", e[i], prefixSum(build(t[i]), target[i]));
            ck("prefixSumIterative", e[i], prefixSumIterative(build(t[i]), target[i]));
        }
        System.out.println("LC 437: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
