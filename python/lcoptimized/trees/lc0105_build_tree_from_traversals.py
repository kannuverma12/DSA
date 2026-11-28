"""LC 105 · Build Tree from Preorder + Inorder · LC 106 · from Inorder + Postorder
                                                  Java: trees/LC0105_BuildTreeFromTraversals.java

Pattern : root = next preorder value (or previous postorder value); its inorder index splits
          the range. A value -> index dict makes the split O(1), so O(n) overall (a linear scan
          is O(n^2) on skewed trees). Assumes unique values.
Python  : an iterator over preorder replaces index arithmetic; for 106 consume postorder
          reversed and build the RIGHT subtree first. Recursion depth = tree height, so a
          10^4-node chain needs sys.setrecursionlimit or an iterative build.
"""
from __future__ import annotations

from typing import Iterator, Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode, to_level_order


def build_tree_pre_in(preorder: list[int], inorder: list[int]) -> Optional[TreeNode]:
    idx = {v: i for i, v in enumerate(inorder)}
    it: Iterator[int] = iter(preorder)

    def build(lo: int, hi: int) -> Optional[TreeNode]:
        if lo > hi:
            return None
        root = TreeNode(next(it))
        mid = idx[root.val]
        root.left = build(lo, mid - 1)
        root.right = build(mid + 1, hi)
        return root
    return build(0, len(inorder) - 1)


def build_tree_in_post(inorder: list[int], postorder: list[int]) -> Optional[TreeNode]:
    idx = {v: i for i, v in enumerate(inorder)}
    it: Iterator[int] = reversed(postorder)

    def build(lo: int, hi: int) -> Optional[TreeNode]:
        if lo > hi:
            return None
        root = TreeNode(next(it))
        mid = idx[root.val]
        root.right = build(mid + 1, hi)
        root.left = build(lo, mid - 1)
        return root
    return build(0, len(inorder) - 1)


def main() -> None:
    expected = [3, 9, 20, None, None, 15, 7]
    eq(to_level_order(build_tree_pre_in([3, 9, 20, 15, 7], [9, 3, 15, 20, 7])), expected)
    eq(to_level_order(build_tree_in_post([9, 3, 15, 20, 7], [9, 15, 7, 20, 3])), expected)
    eq(to_level_order(build_tree_pre_in([1, 2, 4, 5, 3, 7, 6, 8], [4, 2, 5, 1, 6, 7, 3, 8])),
       [1, 2, 3, 4, 5, 7, 8, None, None, None, None, 6])


if __name__ == "__main__":
    main()
