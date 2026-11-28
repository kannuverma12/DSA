"""LC 102 Level Order · LC 103 Zigzag · LC 107 Bottom-Up   Java: trees/LC0102_LevelOrderTraversals.java

Pattern : BFS where the queue length at the start of each round is the level size.
Optimal : O(n) time, O(width) space. Zigzag fills each level with appendleft/append.
Same loop: right side view (LC 199), level averages (LC 637), max width (LC 662).
"""
from __future__ import annotations

from collections import deque
from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode


def level_order(root: Optional[TreeNode]) -> list[list[int]]:
    levels, queue = [], deque([root] if root else [])
    while queue:
        level = []
        for _ in range(len(queue)):
            node = queue.popleft()
            level.append(node.val)
            queue.extend(child for child in (node.left, node.right) if child)
        levels.append(level)
    return levels


def zigzag_level_order(root: Optional[TreeNode]) -> list[list[int]]:
    levels, queue, left_to_right = [], deque([root] if root else []), True
    while queue:
        level: deque[int] = deque()
        for _ in range(len(queue)):
            node = queue.popleft()
            if left_to_right:
                level.append(node.val)
            else:
                level.appendleft(node.val)
            queue.extend(child for child in (node.left, node.right) if child)
        levels.append(list(level))
        left_to_right = not left_to_right
    return levels


def level_order_bottom(root: Optional[TreeNode]) -> list[list[int]]:
    return level_order(root)[::-1]


def main() -> None:
    t = TreeNode.of(3, 9, 20, None, None, 15, 7)
    eq(level_order(t), [[3], [9, 20], [15, 7]])
    eq(zigzag_level_order(t), [[3], [20, 9], [15, 7]])
    eq(level_order_bottom(t), [[15, 7], [9, 20], [3]])
    eq(zigzag_level_order(TreeNode.of(1, 2, 3, 7, 6, 5, 4)), [[1], [3, 2], [7, 6, 5, 4]])
    eq(level_order(None), [])


if __name__ == "__main__":
    main()
