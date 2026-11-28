package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Stretch 1 of 1

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q233 | LeetCode 114 - Flatten Binary Tree to Linked List   [Medium]
 * Topics: Linked List, Stack, Tree, DFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 114 - Flatten Binary Tree to Linked List)
 *   https://leetcode.com/problems/flatten-binary-tree-to-linked-list/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the root of a binary tree, flatten the tree into a "linked list":
 *
 *   - The "linked list" should use the same TreeNode class where the right child pointer points to the next node in the
 *     list and the left child pointer is always null.
 *
 *   - The "linked list" should be in the same order as a pre-order traversal of the binary tree.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: root = [1,2,5,3,4,null,6]
 *   Output: [1,null,2,null,3,null,4,null,5,null,6]
 *
 *   Example 2:
 *
 *   Input: root = []
 *   Output: []
 *
 *   Example 3:
 *
 *   Input: root = [0]
 *   Output: [0]
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [0, 2000].
 *   - -100 <= Node.val <= 100
 *
 *   Follow up: Can you flatten the tree in-place (with O(1) extra space)?
 *
 * PROBLEM
 *   Flatten the tree IN PLACE into a "linked list" that follows the PREORDER traversal: each node's `right` pointer is the next
 *   node in preorder and every `left` is null.   [1,2,5,3,4,null,6] -> 1-2-3-4-5-6 (all via right pointers)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- three levels of cleverness
 *   (a) Collect the preorder into a list, then rewire: simple, O(n) extra space.
 *   (b) REVERSE POSTORDER with a `prev` pointer: visit RIGHT, then LEFT, then the node; at each node set
 *       node.right = prev ; node.left = null ; prev = node. Because we process the last preorder nodes first, `prev` is
 *       always the node that should FOLLOW the current one.
 *   (c) MORRIS-style O(1) space: for a node with a left child, find the RIGHTMOST node of the left subtree (its predecessor in
 *       preorder), hook the node's current right subtree after it, move the left subtree to the right, null the left, then step
 *       to node.right. No stack, no recursion.
 *
 * STEP 2: EDGE CASES
 *   - empty tree / single node ; a left-only chain (every node must be moved) ; a right-only chain (already flat)
 *   - always set `left = null` ; keep the original right subtree reachable (attach it BEFORE overwriting node.right)
 *   - recursion depth on skewed trees -> iterative/Morris variant
 */
public class S01_LC0114_FlattenBinaryTreeToLinkedList {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1: Preorder list, then re-link.
    // Time O(n)   Space O(n)
    static void withList(TreeNode root) {
        List<TreeNode> pre = new ArrayList<>();
        preorder(root, pre);
        for (int i = 0; i + 1 < pre.size(); i++) {
             pre.get(i).left = null; 
             pre.get(i).right = pre.get(i + 1); 
            }
        if (!pre.isEmpty()) { 
            pre.get(pre.size() - 1).left = null; 
        }
    }

    private static void preorder(TreeNode n, List<TreeNode> out) { 
        if (n == null) return; 
        out.add(n); 
        preorder(n.left, out); 
        preorder(n.right, out); 
    }

    // APPROACH 2: Reverse postorder (right, left, node) with a `prev` pointer.
    // Time O(n)   Space O(h) recursion
    private static TreeNode prev;

    static void reversePostorder(TreeNode root) {
        prev = null;
        flatten(root);
    }

    private static void flatten(TreeNode n) {
        if (n == null) return;
        flatten(n.right);
        flatten(n.left);
        n.right = prev;
        n.left = null;
        prev = n;
    }

    // APPROACH 3: Iterative with an explicit stack (preorder), relinking as we go.
    // Time O(n)   Space O(h)
    static void iterativeStack(TreeNode root) {
        if (root == null) return;
        Deque<TreeNode> st = new ArrayDeque<>();
        st.push(root);
        while (!st.isEmpty()) {
            TreeNode cur = st.pop();
            if (cur.right != null) st.push(cur.right);                        // push right first so the LEFT is processed first
            if (cur.left != null) st.push(cur.left);
            cur.left = null;
            cur.right = st.isEmpty() ? null : st.peek();                      // the next node in preorder
        }
    }

    // APPROACH 4 (OPTIMAL): Morris-style, O(1) extra space.
    // Time O(n)   Space O(1)
    static void morris(TreeNode root) {
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left != null) {
                TreeNode rightmost = cur.left;
                while (rightmost.right != null) rightmost = rightmost.right;   // preorder predecessor of cur.right
                rightmost.right = cur.right;                                    // splice the old right subtree after the left one
                cur.right = cur.left;
                cur.left = null;
            }
            cur = cur.right;
        }
    }

    /*
     * TIPS & TRICKS
     *  - Flatten to PREORDER: the last node of the left subtree must point to the old right child. Morris-style rewiring does
     *    this in O(1) space; reverse-postorder does it with a single `prev`.
     *  - "Process in reverse order with a running pointer" is a common trick for in-place relinking.
     *  - Do not lose the right subtree: connect it BEFORE you overwrite cur.right.
     *  - Related: 94/144/145 traversals (Morris), 426 Convert BST to Sorted Doubly Linked List, 897 Increasing Order Search Tree,
     *    Q086 92, Q167 143, 430 Flatten a Multilevel Doubly Linked List.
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

    static String flatString(TreeNode n) {
        StringBuilder sb = new StringBuilder();
        int guard = 0;
        for (; n != null; n = n.right) {
            if (n.left != null || guard++ > 1000) return "BROKEN";
            sb.append(n.val).append(',');
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        Integer[][] in = {{1, 2, 5, 3, 4, null, 6}, {}, {0}, {1, 2}, {1, null, 2}, {1, 2, null, 3, null, 4}, {3, 1, 4, null, 2}};
        String[] e = {"1,2,3,4,5,6,", "", "0,", "1,2,", "1,2,", "1,2,3,4,", "3,1,2,4,"};
        for (int i = 0; i < in.length; i++) {
            TreeNode a = build(in[i]), b = build(in[i]), c = build(in[i]), d = build(in[i]);
            withList(a); reversePostorder(b); iterativeStack(c); morris(d);
            ck("withList", e[i], flatString(a));
            ck("reversePostorder", e[i], flatString(b));
            ck("iterativeStack", e[i], flatString(c));
            ck("morris", e[i], flatString(d));
        }
        System.out.println("LC 114: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
