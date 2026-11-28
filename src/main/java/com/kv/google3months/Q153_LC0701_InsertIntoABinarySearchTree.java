package com.kv.google3months;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q153 | LeetCode 701 - Insert into a Binary Search Tree   [Medium]
 * Topics: Tree, Binary Search Tree, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 701 - Insert into a Binary Search Tree)
 *   https://leetcode.com/problems/insert-into-a-binary-search-tree/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given the root node of a binary search tree (BST) and a value to insert into the tree. Return the root node of
 *   the BST after the insertion. It is guaranteed that the new value does not exist in the original BST.
 *
 *   Notice that there may exist multiple valid ways for the insertion, as long as the tree remains a BST after insertion.
 *   You can return any of them.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [4,2,7,1,3], val = 5
 *   Output: [4,2,7,1,3,5]
 *   Explanation: Another accepted tree is:
 *
 *   Example 2:
 *
 *   Input: root = [40,20,60,10,30,50,70], val = 25
 *   Output: [40,20,60,10,30,50,70,null,null,25]
 *
 *   Example 3:
 *
 *   Input: root = [4,2,7,1,3,null,null,null,null,null,null], val = 5
 *   Output: [4,2,7,1,3,5]
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree will be in the range [0, 10^4].
 *   - -10^8 <= Node.val <= 10^8
 *   - All the values Node.val are unique.
 *   - -10^8 <= val <= 10^8
 *   - It's guaranteed that val does not exist in the original BST.
 *
 * PROBLEM
 *   Insert a value (guaranteed NOT already in the tree) into a BST and return the root. Any valid resulting
 *   BST is accepted - the simplest is to attach the new node as a LEAF.
 *   [4,2,7,1,3] + 5 -> [4,2,7,1,3,5]
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   BST search path: go left if val < node, right otherwise, until you reach a null link; put the new node
 *   there. Recursion rewrites the child pointers on the way back (`node.left = insert(node.left, val)`);
 *   the iterative version walks with a pointer and attaches at the parent.
 *   (Balanced insertion needs rotations - AVL/Red-Black - not required here.)
 *
 * STEP 2: EDGE CASES
 *   - empty tree (root == null) -> the new node becomes the root
 *   - new value smaller than everything / larger than everything (attached to the leftmost/rightmost path)
 *   - skewed tree (recursion depth = n) -> iterative version
 *   - duplicates are excluded by the problem (otherwise decide: go right on equality)
 */
public class Q153_LC0701_InsertIntoABinarySearchTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1: Recursive insertion.
    // Time O(h)   Space O(h) recursion
    static TreeNode recursive(TreeNode root, int val) {
        if (root == null) return new TreeNode(val);
        if (val < root.val) root.left = recursive(root.left, val);
        else root.right = recursive(root.right, val);
        return root;
    }

    // APPROACH 2 (OPTIMAL): Iterative - walk down, attach at the first null link.
    // Time O(h)   Space O(1)
    static TreeNode iterative(TreeNode root, int val) {
        TreeNode node = new TreeNode(val);
        if (root == null) return node;
        TreeNode cur = root;
        while (true) {
            if (val < cur.val) {
                if (cur.left == null) { cur.left = node; break; }
                cur = cur.left;
            } else {
                if (cur.right == null) { cur.right = node; break; }
                cur = cur.right;
            }
        }
        return root;
    }

    // APPROACH 3: Rebuild via inorder list (shows the "BST = sorted order" fact). NOT recommended in practice.
    // Time O(n)   Space O(n)
    static TreeNode viaSortedList(TreeNode root, int val) {
        List<Integer> sorted = new ArrayList<>();
        inorder(root, sorted);
        int pos = 0;
        while (pos < sorted.size() && sorted.get(pos) < val) pos++;
        sorted.add(pos, val);
        return build(sorted, 0, sorted.size() - 1);                        // rebuild a balanced BST from the sorted values
    }

    private static void inorder(TreeNode n, List<Integer> out) { if (n == null) return; inorder(n.left, out); out.add(n.val); inorder(n.right, out); }

    private static TreeNode build(List<Integer> a, int lo, int hi) {
        if (lo > hi) return null;
        int mid = lo + (hi - lo) / 2;
        TreeNode n = new TreeNode(a.get(mid));
        n.left = build(a, lo, mid - 1);
        n.right = build(a, mid + 1, hi);
        return n;
    }

    /*
     * TIPS & TRICKS
     *  - BST insert/search/delete all follow ONE root-to-leaf path: O(h). Insert is the easiest: attach as a leaf.
     *  - Recursive idiom `node.child = insert(node.child, val)` re-links on the way back (also used in delete 450).
     *  - Inorder traversal of a BST is sorted: that is how you validate it (Q031 98) and how you convert it
     *    to/from a sorted array (108, 109, Q-list 37 variants).
     *  - Related: 700 Search in a BST, 450 Delete Node in a BST, 98, 235, 230 Kth Smallest, 653, 1382 Balance a BST.
     */

    static boolean isBst(TreeNode n, long lo, long hi) { return n == null || (n.val > lo && n.val < hi && isBst(n.left, lo, n.val) && isBst(n.right, n.val, hi)); }

    static int size(TreeNode n) { return n == null ? 0 : 1 + size(n.left) + size(n.right); }

    static boolean contains(TreeNode n, int v) { while (n != null && n.val != v) n = v < n.val ? n.left : n.right; return n != null; }

    public static void main(String[] args) {
        int[][] seeds = {{4, 2, 7, 1, 3}, {40, 20, 60, 10, 30, 50, 70}, {}, {5}, {1, 2, 3, 4}};
        int[] vals = {5, 25, 9, 3, 0};
        for (int i = 0; i < seeds.length; i++) {
            for (int variant = 0; variant < 3; variant++) {
                TreeNode root = null;
                for (int x : seeds[i]) root = iterative(root, x);
                int before = size(root);
                TreeNode res = variant == 0 ? recursive(root, vals[i]) : variant == 1 ? iterative(root, vals[i]) : viaSortedList(root, vals[i]);
                if (!isBst(res, Long.MIN_VALUE, Long.MAX_VALUE)) throw new AssertionError("not a BST, variant " + variant);
                if (size(res) != before + 1 || !contains(res, vals[i])) throw new AssertionError("wrong size / missing value, variant " + variant);
                for (int x : seeds[i]) if (!contains(res, x)) throw new AssertionError("lost a value, variant " + variant);
            }
        }
        System.out.println("LC 701: all approaches passed");
    }
}
