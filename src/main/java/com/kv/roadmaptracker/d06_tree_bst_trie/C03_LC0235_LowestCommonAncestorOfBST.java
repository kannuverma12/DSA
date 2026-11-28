package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Core 3 of 7

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q041 | LeetCode 235 - Lowest Common Ancestor of a Binary Search Tree   [Medium]
 * Topics: Tree, DFS, Binary Search Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 235 - Lowest Common Ancestor of a Binary Search Tree)
 *   https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a binary search tree (BST), find the lowest common ancestor (LCA) node of two given nodes in the BST.
 *
 *   According to the definition of LCA on Wikipedia: “The lowest common ancestor is defined between two nodes p and q as
 *   the lowest node in T that has both p and q as descendants (where we allow a node to be a descendant of itself).”
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 8
 *   Output: 6
 *   Explanation: The LCA of nodes 2 and 8 is 6.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 4
 *   Output: 2
 *   Explanation: The LCA of nodes 2 and 4 is 2, since a node can be a descendant of itself according to the LCA
 *   definition.
 *
 *   Example 3:
 *
 *   Input: root = [2,1], p = 2, q = 1
 *   Output: 2
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [2, 10^5].
 *   - -10^9 <= Node.val <= 10^9
 *   - All Node.val are unique.
 *   - p != q
 *   - p and q will exist in the BST.
 *
 * PROBLEM
 *   Given a BST and two nodes p and q, return their lowest common ancestor (a node may be its own
 *   descendant).
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   BST ordering gives a SPLIT POINT rule: starting at the root,
 *       both p, q < node  -> LCA is in the left subtree
 *       both p, q > node  -> LCA is in the right subtree
 *       otherwise (p <= node <= q, or node equals one of them) -> THIS node is the LCA
 *   (For a general binary tree you cannot use values - see LC 236; we show the path method too.)
 *
 * STEP 2: EDGE CASES
 *   - p is an ancestor of q (LCA == p) ; p == q ; root is the LCA
 *   - skewed tree (recursion depth) -> iterative version
 *   - p or q not in the tree (not allowed by the problem; path method returns null)
 */
public class C03_LC0235_LowestCommonAncestorOfBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1: General-tree method - store root->node paths, compare the longest common prefix.
    // Works for ANY binary tree; ignores BST structure (wasteful here).
    // Time O(n)   Space O(h)
    static TreeNode pathComparison(TreeNode root, TreeNode p, TreeNode q) {
        List<TreeNode> a = new ArrayList<>(), b = new ArrayList<>();
        if (!path(root, p, a) || !path(root, q, b)) return null;
        TreeNode lca = null;
        for (int i = 0; i < Math.min(a.size(), b.size()) && a.get(i) == b.get(i); i++) lca = a.get(i);
        return lca;
    }

    private static boolean path(TreeNode n, TreeNode target, List<TreeNode> out) {
        if (n == null) return false;
        out.add(n);
        if (n == target || path(n.left, target, out) || path(n.right, target, out)) return true;
        out.remove(out.size() - 1);
        return false;
    }

    // APPROACH 2: Recursive BST split-point.
    // Time O(h)   Space O(h)
    static TreeNode recursive(TreeNode root, TreeNode p, TreeNode q) {
        if (p.val < root.val && q.val < root.val) 
            return recursive(root.left, p, q);
        if (p.val > root.val && q.val > root.val) 
            return recursive(root.right, p, q);
        return root;
    }

    // APPROACH 3 (OPTIMAL): Iterative BST walk.
    // Time O(h) (O(log n) balanced, O(n) skewed)   Space O(1)
    static TreeNode iterative(TreeNode root, TreeNode p, TreeNode q) {
        TreeNode cur = root;
        while (cur != null) {
            if (p.val < cur.val && q.val < cur.val) cur = cur.left;
            else if (p.val > cur.val && q.val > cur.val) cur = cur.right;
            else return cur;
        }
        return null;
    }

    /*
     * TIPS & TRICKS
     *  - BST + "common ancestor" => the first node whose value lies between p and q (inclusive).
     *  - Do NOT forget equality: if node == p or q, that node is the answer.
     *  - General binary tree LCA (236): post-order: return node if it equals p/q, else combine left
     *    and right results (both non-null -> this node is the LCA). Multiple nodes: 1676.
     *  - Related: 236, 1650 (with parent pointers), 1644, 865, 701 Insert into BST, 700 Search BST.
     */

    private static TreeNode insert(TreeNode r, int v) {
        if (r == null) return new TreeNode(v);
        if (v < r.val) r.left = insert(r.left, v); else r.right = insert(r.right, v);
        return r;
    }

    private static TreeNode find(TreeNode r, int v) {
        while (r != null && r.val != v) r = v < r.val ? r.left : r.right;
        return r;
    }

    public static void main(String[] args) {
        TreeNode root = null;
        for (int v : new int[] {6, 2, 8, 0, 4, 7, 9, 3, 5}) root = insert(root, v);
        int[][] queries = {{2, 8, 6}, {2, 4, 2}, {3, 5, 4}, {0, 5, 2}, {7, 9, 8}, {3, 3, 3}, {0, 9, 6}, {4, 3, 4}};
        for (int[] qu : queries) {
            TreeNode p = find(root, qu[0]), q = find(root, qu[1]);
            ck("path", qu[2], pathComparison(root, p, q));
            ck("recursive", qu[2], recursive(root, p, q));
            ck("iterative", qu[2], iterative(root, p, q));
        }
        System.out.println("LC 235: all approaches passed");
    }

    private static void ck(String n, int e, TreeNode g) {
        if (g == null || g.val != e) throw new AssertionError(n + " expected " + e + " got " + (g == null ? "null" : g.val));
    }
}
