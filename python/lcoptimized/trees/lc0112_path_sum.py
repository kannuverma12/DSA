"""LC 112 · Path Sum · LC 113 · Path Sum II · LC 437 · Path Sum III   Java: trees/LC0112_PathSum.java

112 : DFS subtracting from target; true at a leaf with remainder 0. O(n).
113 : backtracking with one shared path list; copy only at matching leaves.
437 : any downward path. Prefix sums on the root->node path + a Counter, undone on the way
      back up (backtracking). O(n) instead of O(n^2).
"""
from __future__ import annotations

from collections import Counter
from typing import Optional

from lcoptimized.common.check import eq, is_true
from lcoptimized.common.nodes import TreeNode


def has_path_sum(root: Optional[TreeNode], target: int) -> bool:
    if root is None:
        return False
    if root.left is None and root.right is None:
        return root.val == target
    return has_path_sum(root.left, target - root.val) or has_path_sum(root.right, target - root.val)


def path_sum(root: Optional[TreeNode], target: int) -> list[list[int]]:
    out: list[list[int]] = []
    path: list[int] = []

    def dfs(node: Optional[TreeNode], remaining: int) -> None:
        if node is None:
            return
        path.append(node.val)
        remaining -= node.val
        if node.left is None and node.right is None and remaining == 0:
            out.append(path[:])
        else:
            dfs(node.left, remaining)
            dfs(node.right, remaining)
        path.pop()
    dfs(root, target)
    return out


def path_sum_iii(root: Optional[TreeNode], target: int) -> int:
    seen = Counter({0: 1})

    def dfs(node: Optional[TreeNode], prefix: int) -> int:
        if node is None:
            return 0
        prefix += node.val
        res = seen[prefix - target]
        seen[prefix] += 1
        res += dfs(node.left, prefix) + dfs(node.right, prefix)
        seen[prefix] -= 1                                # backtrack
        return res
    return dfs(root, 0)


def main() -> None:
    t = TreeNode.of(5, 4, 8, 11, None, 13, 4, 7, 2, None, None, 5, 1)
    is_true(has_path_sum(t, 22))
    is_true(not has_path_sum(t, 5))
    eq(path_sum(t, 22), [[5, 4, 11, 2], [5, 8, 4, 5]])
    eq(path_sum_iii(TreeNode.of(10, 5, -3, 3, 2, None, 11, 3, -2, None, 1), 8), 3)


if __name__ == "__main__":
    main()
