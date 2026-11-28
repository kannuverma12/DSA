package com.kv.roadmaptracker.d06_tree_bst_trie;

// ROADMAP: Day 6 · Trees, BST, trie · Core 1 of 7

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q065 | LeetCode 199 - Binary Tree Right Side View   [Medium]
 * Topics: Tree, DFS, BFS, Binary Tree
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 199 - Binary Tree Right Side View)
 *   https://leetcode.com/problems/binary-tree-right-side-view/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the root of a binary tree, imagine yourself standing on the right side of it, return the values of the nodes you
 *   can see ordered from top to bottom.
 *
 *   Example 1:
 *
 *   Input: root = [1,2,3,null,5,null,4]
 *
 *   Output: [1,3,4]
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *
 *   Example 2:
 *
 *   Input: root = [1,2,3,4,null,null,null,5]
 *
 *   Output: [1,3,4,5]
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *
 *   Example 3:
 *
 *   Input: root = [1,null,3]
 *
 *   Output: [1,3]
 *
 *   Example 4:
 *
 *   Input: root = []
 *
 *   Output: []
 *
 *   Constraints:
 *
 *   - The number of nodes in the tree is in the range [0, 100].
 *   - -100 <= Node.val <= 100
 *
 * PROBLEM
 *   Standing on the RIGHT of a binary tree, return the values you can see, top to bottom
 *   (= the last node of every level; a left node is visible if the right side is shorter).
 *   [1,2,3,null,5,null,4] -> [1,3,4]
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "One value per level" => LEVEL-ORDER (BFS) and take the LAST node of each level.
 *   DFS alternative: traverse RIGHT-first, remember the depth; the FIRST node visited at a new depth is
 *   the rightmost one. (Left-first DFS also works by overwriting results[depth].)
 *
 * STEP 2: EDGE CASES
 *   - empty tree -> [] ; single node ; left-only chain (all visible) ; right-only chain
 *   - a left subtree deeper than the right subtree exposes its deeper nodes
 */
public class C01_LC0199_BinaryTreeRightSideView {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // APPROACH 1 (OPTIMAL, intuitive): BFS level by level, keep the last node of each level.
    // Time O(n)   Space O(w) (max width)
    static List<Integer> bfs(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            for (int size = q.size(), i = 0; i < size; i++) {
                TreeNode n = q.poll();
                if (i == size - 1) res.add(n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
        }
        return res;
    }

    // APPROACH 2 (OPTIMAL): DFS visiting RIGHT first; the first visit at each depth is the visible node.
    // Time O(n)   Space O(h)
    static List<Integer> dfsRightFirst(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        dfs(root, 0, res);
        return res;
    }

    private static void dfs(TreeNode n, int depth, List<Integer> res) {
        if (n == null) return;
        if (depth == res.size()) res.add(n.val);
        dfs(n.right, depth + 1, res);
        dfs(n.left, depth + 1, res);
    }

    // APPROACH 3: DFS left-first, overwrite the slot of each depth (last write = rightmost).
    // Time O(n)   Space O(h)
    static List<Integer> dfsOverwrite(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        overwrite(root, 0, res);
        return res;
    }

    private static void overwrite(TreeNode n, int depth, List<Integer> res) {
        if (n == null) return;
        if (depth == res.size()) res.add(n.val); else res.set(depth, n.val);
        overwrite(n.left, depth + 1, res);
        overwrite(n.right, depth + 1, res);
    }

    /*
     * TIPS & TRICKS
     *  - "Per level" => BFS with `for (size = q.size(); ...)`. "First/last at each depth" => DFS with depth
     *    compared to result.size().
     *  - Left view = same with LEFT-first DFS / first node of each BFS level.
     *  - Related: 102 Level Order, 103 Zigzag, 107, 515 Largest Value per Row, 116/117 Next Right Pointers,
     *    314 Vertical Order, 987, 662 Max Width, 655 Print Binary Tree, 637 Average of Levels.
     */

    static TreeNode build(Integer... v) {                       // level-order with nulls (LeetCode format)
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
        Integer[][] in = {{1, 2, 3, null, 5, null, 4}, {1, null, 3}, {}, {1}, {1, 2}, {1, 2, 3, 4}, {1, 2, 3, 4, null, null, null, 5}};
        List<List<Integer>> e = Arrays.asList(Arrays.asList(1, 3, 4), Arrays.asList(1, 3), Arrays.<Integer>asList(), Arrays.asList(1),
            Arrays.asList(1, 2), Arrays.asList(1, 3, 4), Arrays.asList(1, 3, 4, 5));
        for (int i = 0; i < in.length; i++) {
            ck("bfs", e.get(i), bfs(build(in[i])));
            ck("dfsRightFirst", e.get(i), dfsRightFirst(build(in[i])));
            ck("dfsOverwrite", e.get(i), dfsOverwrite(build(in[i])));
        }
        System.out.println("LC 199: all approaches passed");
    }

    private static void ck(String n, List<Integer> e, List<Integer> g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }
}
