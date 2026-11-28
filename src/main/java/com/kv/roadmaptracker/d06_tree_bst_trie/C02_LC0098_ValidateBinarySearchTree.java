package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Core 2 of 7

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q031 | LeetCode 98 - Validate Binary Search Tree   [Medium]
 * Topics: Tree, DFS, Binary Search Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 98 - Validate Binary Search Tree)
 *   https://leetcode.com/problems/validate-binary-search-tree/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the root of a binary tree, determine if it is a valid binary search tree (BST).
 *
 *   A valid BST is defined as follows:
 *
 *   - The left subtree of a node contains only nodes with keys strictly less than the node's key.
 *   - The right subtree of a node contains only nodes with keys strictly greater than the node's key.
 *   - Both the left and right subtrees must also be binary search trees.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [2,1,3]
 *   Output: true
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [5,1,4,null,null,3,6]
 *   Output: false
 *   Explanation: The root node's value is 5 but its right child's value is 4.
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [1, 10^4].
 *   - -2^31 <= Node.val <= 2^31 - 1
 *
 * PROBLEM
 *   Is the binary tree a valid BST? Left subtree < node < right subtree, STRICTLY, for the WHOLE
 *   subtrees (not just the immediate children), recursively.
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Two views of the same fact:
 *     (a) RANGE VIEW: each node must lie in (low, high); going left tightens `high`, going right
 *         tightens `low`.
 *     (b) INORDER VIEW: inorder traversal of a BST is STRICTLY INCREASING.
 *   The classic WRONG answer checks only node.left < node < node.right: it accepts
 *       5
 *      / \
 *     1   6
 *        / \
 *       3   7        (3 < 5 but sits in the right subtree)
 *
 * STEP 2: EDGE CASES
 *   - empty tree / single node -> true
 *   - duplicates -> false (strict)
 *   - values equal to Integer.MIN_VALUE / MAX_VALUE -> don't use int sentinels; use Long or null
 *   - deep skewed tree (recursion depth) -> iterative inorder
 */
public class C02_LC0098_ValidateBinarySearchTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
        TreeNode(int v, TreeNode l, TreeNode r) { val = v; left = l; right = r; }
    }

    // APPROACH 1: Collect inorder into a list, then check strictly increasing.
    // Time O(n)   Space O(n)
    static boolean inorderList(TreeNode root) {
        List<Integer> list = new ArrayList<>();
        collect(root, list);
        for (int i = 1; i < list.size(); i++) if (list.get(i) <= list.get(i - 1)) return false;
        return true;
    }

    private static void collect(TreeNode n, List<Integer> out) {
        if (n == null) return;
        collect(n.left, out);
        out.add(n.val);
        collect(n.right, out);
    }

    // APPROACH 2 (OPTIMAL, most expected): Recursive with (low, high) bounds.
    // Time O(n)   Space O(h)
    static boolean bounds(TreeNode root) { return check(root, Long.MIN_VALUE, Long.MAX_VALUE); }

    private static boolean check(TreeNode n, long low, long high) {
        if (n == null) return true;
        if (n.val <= low || n.val >= high) return false;
        return check(n.left, low, n.val) && check(n.right, n.val, high);
    }

    // APPROACH 3 (OPTIMAL): Iterative inorder, compare with the previous value (no recursion limit).
    // Time O(n)   Space O(h)
    static boolean iterativeInorder(TreeNode root) {
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        Long prev = null;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            if (prev != null && cur.val <= prev) return false;
            prev = (long) cur.val;
            cur = cur.right;
        }
        return true;
    }

    // APPROACH 4: Bottom-up - each subtree reports {valid, min, max} (useful for LC 333 Largest BST).
    // Time O(n)   Space O(h)
    static boolean bottomUp(TreeNode root) { return info(root)[0] == 1; }

    private static long[] info(TreeNode n) {         // {valid, min, max}
        if (n == null) return new long[] {1, Long.MAX_VALUE, Long.MIN_VALUE};
        long[] l = info(n.left), r = info(n.right);
        boolean ok = l[0] == 1 && r[0] == 1 && l[2] < n.val && n.val < r[1];
        return new long[] {ok ? 1 : 0, Math.min(n.val, l[1]), Math.max(n.val, r[2])};
    }

    /*
     * TIPS & TRICKS
     *  - BST validation: "carry the allowed range down" OR "inorder must be increasing".
     *  - Use long (or Integer wrappers) for bounds - tests include Integer.MAX_VALUE nodes.
     *  - Inorder of a BST = sorted order: this powers 230 Kth Smallest, 530, 99 Recover BST, 285.
     *  - Related: 235 LCA of BST, 701 Insert into BST, 450 Delete Node, 108/109 Sorted -> BST, 333.
     */

    public static void main(String[] args) {
        TreeNode valid = new TreeNode(2, new TreeNode(1), new TreeNode(3));
        TreeNode invalid1 = new TreeNode(5, new TreeNode(1), new TreeNode(4, new TreeNode(3), new TreeNode(6)));
        TreeNode trap = new TreeNode(5, new TreeNode(1), new TreeNode(6, new TreeNode(3), new TreeNode(7)));
        TreeNode dup = new TreeNode(2, new TreeNode(2), new TreeNode(2));
        TreeNode extremes = new TreeNode(Integer.MAX_VALUE);
        TreeNode minLeft = new TreeNode(Integer.MIN_VALUE, null, new TreeNode(Integer.MAX_VALUE));
        TreeNode[] t = {valid, invalid1, trap, dup, extremes, minLeft, null, new TreeNode(0)};
        boolean[] e = {true, false, false, false, true, true, true, true};
        for (int i = 0; i < t.length; i++) {
            ck("inorderList", e[i], inorderList(t[i]));
            ck("bounds", e[i], bounds(t[i]));
            ck("iterativeInorder", e[i], iterativeInorder(t[i]));
            ck("bottomUp", e[i], bottomUp(t[i]));
        }
        System.out.println("LC 98: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
