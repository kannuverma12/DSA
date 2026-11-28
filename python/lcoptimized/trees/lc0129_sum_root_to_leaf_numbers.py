"""LC 129 · Sum Root to Leaf Numbers (Medium)     Java: trees/LC0129_SumRootToLeafNumbers.java

Pattern : DFS carrying the number formed so far; return it at leaves, sum the children otherwise.
Optimal : O(n) time, O(h) space.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode


def sum_numbers(root: Optional[TreeNode], prefix: int = 0) -> int:
    if root is None:
        return 0
    prefix = prefix * 10 + root.val
    if root.left is None and root.right is None:
        return prefix
    return sum_numbers(root.left, prefix) + sum_numbers(root.right, prefix)


def main() -> None:
    eq(sum_numbers(TreeNode.of(1, 2, 3)), 25)
    eq(sum_numbers(TreeNode.of(4, 9, 0, 5, 1)), 1026)
    eq(sum_numbers(None), 0)


if __name__ == "__main__":
    main()
