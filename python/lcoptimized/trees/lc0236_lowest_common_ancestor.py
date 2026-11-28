"""LC 236 · LCA of a Binary Tree + LC 235 · LCA of a BST  [NEW]
                                                  Java: trees/LC0236_LowestCommonAncestor.java

Binary tree: post-order; return the node if it is p or q; if both subtrees return non-null,
             this node is the LCA. O(n) time, O(h) space.
BST: walk from the root to the split point. O(h) time, O(1) space.
Follow-ups: p or q may be absent (LC 1644) -> count found; parent pointers (LC 1650) ->
            intersection of two lists; many queries -> binary lifting / Euler tour + RMQ.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode


def lca(root: Optional[TreeNode], p: TreeNode, q: TreeNode) -> Optional[TreeNode]:
    if root is None or root is p or root is q:
        return root
    left = lca(root.left, p, q)
    right = lca(root.right, p, q)
    if left and right:
        return root
    return left or right


def lca_bst(root: Optional[TreeNode], p: TreeNode, q: TreeNode) -> Optional[TreeNode]:
    cur = root
    while cur:
        if p.val < cur.val and q.val < cur.val:
            cur = cur.left
        elif p.val > cur.val and q.val > cur.val:
            cur = cur.right
        else:
            return cur
    return None


def main() -> None:
    t = TreeNode.of(3, 5, 1, 6, 2, 0, 8, None, None, 7, 4)
    five, one, four = t.left, t.right, t.left.right.right
    eq(lca(t, five, one).val, 3)
    eq(lca(t, five, four).val, 5)
    bst = TreeNode.of(6, 2, 8, 0, 4, 7, 9, None, None, 3, 5)
    eq(lca_bst(bst, bst.left, bst.right).val, 6)
    eq(lca_bst(bst, bst.left, bst.left.right).val, 2)


if __name__ == "__main__":
    main()
