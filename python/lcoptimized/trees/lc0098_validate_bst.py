"""LC 98 · Validate Binary Search Tree (Medium)    Java: trees/LC0098_ValidateBST.java

Pattern : pass (low, high) bounds down; each node must lie strictly inside.
Optimal : O(n) time, O(h) space.
Python  : float('-inf') / float('inf') bounds are exact here (Python compares int and float
          correctly, even for huge ints), unlike Java doubles and longs.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import is_true
from lcoptimized.common.nodes import TreeNode


def is_valid_bst(root: Optional[TreeNode]) -> bool:
    def valid(node: Optional[TreeNode], low: float, high: float) -> bool:
        if node is None:
            return True
        if not low < node.val < high:
            return False
        return valid(node.left, low, node.val) and valid(node.right, node.val, high)
    return valid(root, float("-inf"), float("inf"))


def main() -> None:
    is_true(is_valid_bst(TreeNode.of(2, 1, 3)))
    is_true(not is_valid_bst(TreeNode.of(5, 1, 4, None, None, 3, 6)))
    is_true(not is_valid_bst(TreeNode.of(5, 4, 6, None, None, 3, 7)))
    is_true(is_valid_bst(TreeNode.of(2**31 - 1)))
    is_true(not is_valid_bst(TreeNode.of(1, 1)))


if __name__ == "__main__":
    main()
