"""LC 114 · Flatten Binary Tree to Linked List (Medium)   Java: trees/LC0114_FlattenBinaryTree.java

Pattern : Morris-style. For a node with a left child, hook the left subtree's rightmost node
          onto node.right, move left to right, clear left.
Optimal : O(n) time, O(1) space (a stack or recursion would be O(h)).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode, to_level_order


def flatten(root: Optional[TreeNode]) -> None:
    cur = root
    while cur:
        if cur.left:
            rightmost = cur.left
            while rightmost.right:
                rightmost = rightmost.right
            rightmost.right = cur.right
            cur.right, cur.left = cur.left, None
        cur = cur.right


def main() -> None:
    t = TreeNode.of(1, 2, 5, 3, 4, None, 6)
    flatten(t)
    eq(to_level_order(t), [1, None, 2, None, 3, None, 4, None, 5, None, 6])
    flatten(None)


if __name__ == "__main__":
    main()
