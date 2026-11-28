"""LC 938 · Range Sum of BST (Easy)                Java: trees/LC0938_RangeSumBST.java

Pattern : DFS pruned by BST order - skip the left subtree if node < low, the right if node > high.
Optimal : O(k + h) where k = nodes in range.
Follow-up: many queries -> augment nodes with subtree sums; answer in O(h).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode


def range_sum_bst(node: Optional[TreeNode], low: int, high: int) -> int:
    if node is None:
        return 0
    if node.val < low:
        return range_sum_bst(node.right, low, high)
    if node.val > high:
        return range_sum_bst(node.left, low, high)
    return node.val + range_sum_bst(node.left, low, high) + range_sum_bst(node.right, low, high)


def main() -> None:
    eq(range_sum_bst(TreeNode.of(10, 5, 15, 3, 7, None, 18), 7, 15), 32)
    eq(range_sum_bst(TreeNode.of(10, 5, 15, 3, 7, 13, 18, 1, None, 6), 6, 10), 23)


if __name__ == "__main__":
    main()
