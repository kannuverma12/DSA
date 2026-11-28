"""LC 124 · Binary Tree Maximum Path Sum (Hard)  [NEW]   Java: trees/LC0124_MaxPathSum.java

Pattern : post-order "return one thing, update another". gain(n) = best downward path from n
          (what the parent can use); candidate answer at n = n.val + max(0, L) + max(0, R).
Optimal : O(n) time, O(h) space.
Same shape: diameter (LC 543), longest univalue path (LC 687), cameras (LC 968).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode


def max_path_sum(root: Optional[TreeNode]) -> int:
    best = float("-inf")

    def gain(node: Optional[TreeNode]) -> int:
        nonlocal best
        if node is None:
            return 0
        left = max(0, gain(node.left))
        right = max(0, gain(node.right))
        best = max(best, node.val + left + right)
        return node.val + max(left, right)
    gain(root)
    return int(best)


def main() -> None:
    eq(max_path_sum(TreeNode.of(1, 2, 3)), 6)
    eq(max_path_sum(TreeNode.of(-10, 9, 20, None, None, 15, 7)), 42)
    eq(max_path_sum(TreeNode.of(-3)), -3)
    eq(max_path_sum(TreeNode.of(2, -1)), 2)


if __name__ == "__main__":
    main()
