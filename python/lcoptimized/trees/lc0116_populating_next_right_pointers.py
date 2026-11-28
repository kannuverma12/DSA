"""LC 116 (perfect tree) + LC 117 (any tree) · Populating Next Right Pointers
                                                  Java: trees/LC0116_PopulatingNextRightPointers.java

Pattern : treat the already-linked level above as a linked list; build the next level with a
          dummy head + tail pointer.
Optimal : O(n) time, O(1) space - one method solves both problems.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq


class Node:
    def __init__(self, val: int, left: Optional[Node] = None, right: Optional[Node] = None) -> None:
        self.val, self.left, self.right = val, left, right
        self.next: Optional[Node] = None


def connect(root: Optional[Node]) -> Optional[Node]:
    level_head = root
    while level_head:
        dummy = tail = Node(0)
        p = level_head
        while p:
            for child in (p.left, p.right):
                if child:
                    tail.next = tail = child
            p = p.next
        level_head = dummy.next
    return root


def _levels(root: Optional[Node]) -> str:
    out, head = [], root
    while head:
        next_head, p = None, head
        while p:
            out.append(str(p.val))
            next_head = next_head or p.left or p.right
            p = p.next
        out.append("#")
        head = next_head
    return " ".join(out)


def main() -> None:
    perfect = Node(1, Node(2, Node(4), Node(5)), Node(3, Node(6), Node(7)))
    eq(_levels(connect(perfect)), "1 # 2 3 # 4 5 6 7 #")
    sparse = Node(1, Node(2, Node(4), Node(5)), Node(3, None, Node(7)))
    eq(_levels(connect(sparse)), "1 # 2 3 # 4 5 7 #")


if __name__ == "__main__":
    main()
