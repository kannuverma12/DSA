"""Shared ListNode / TreeNode with LeetCode-style builders for tests."""
from __future__ import annotations

from collections import deque
from typing import Iterable, Optional


class ListNode:
    __slots__ = ("val", "next")

    def __init__(self, val: int = 0, next: Optional[ListNode] = None) -> None:
        self.val = val
        self.next = next

    @staticmethod
    def of(*vals: int) -> Optional[ListNode]:
        dummy = tail = ListNode()
        for v in vals:
            tail.next = ListNode(v)
            tail = tail.next
        return dummy.next

    def __repr__(self) -> str:
        """'1->2->3'; do not call on a cyclic list."""
        out, p = [], self
        while p:
            out.append(str(p.val))
            p = p.next
        return "->".join(out)


def list_str(head: Optional[ListNode]) -> str:
    return repr(head) if head else "None"


class TreeNode:
    __slots__ = ("val", "left", "right")

    def __init__(self, val: int = 0, left: Optional[TreeNode] = None, right: Optional[TreeNode] = None) -> None:
        self.val = val
        self.left = left
        self.right = right

    @staticmethod
    def of(*level_order: Optional[int]) -> Optional[TreeNode]:
        """Builds a tree from LeetCode level order, e.g. TreeNode.of(3, 9, 20, None, None, 15, 7)."""
        if not level_order or level_order[0] is None:
            return None
        root = TreeNode(level_order[0])
        queue, i = deque([root]), 1
        while i < len(level_order):
            node = queue.popleft()
            for side in ("left", "right"):
                if i < len(level_order) and level_order[i] is not None:
                    child = TreeNode(level_order[i])
                    setattr(node, side, child)
                    queue.append(child)
                i += 1
        return root

    def __repr__(self) -> str:
        return repr(to_level_order(self))


def to_level_order(root: Optional[TreeNode]) -> list[Optional[int]]:
    """Inverse of TreeNode.of: level order with Nones, trailing Nones trimmed."""
    out: list[Optional[int]] = []
    queue: list[Optional[TreeNode]] = [root]
    for node in queue:                       # appending while iterating is intended (BFS)
        if node is None:
            out.append(None)
        else:
            out.append(node.val)
            queue.extend((node.left, node.right))
    while out and out[-1] is None:
        out.pop()
    return out


def inorder(root: Optional[TreeNode]) -> Iterable[int]:
    stack, cur = [], root
    while cur or stack:
        while cur:
            stack.append(cur)
            cur = cur.left
        cur = stack.pop()
        yield cur.val
        cur = cur.right
