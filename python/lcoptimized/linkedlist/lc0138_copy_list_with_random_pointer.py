"""LC 138 · Copy List with Random Pointer (Medium)   Java: linkedlist/LC0138_CopyListWithRandomPointer.java

Pattern : interleave copies (A -> A' -> B -> B'), set A'.random = A.random.next, then unzip.
Optimal : O(n) time, O(1) extra. Start with the dict old -> new (O(n) space), then optimise.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import is_true


class Node:
    def __init__(self, val: int, next: Optional[Node] = None, random: Optional[Node] = None) -> None:
        self.val, self.next, self.random = val, next, random


def copy_random_list(head: Optional[Node]) -> Optional[Node]:
    if not head:
        return None
    p = head
    while p:                                         # 1. interleave
        p.next = Node(p.val, p.next)
        p = p.next.next
    p = head
    while p:                                         # 2. random pointers
        p.next.random = p.random.next if p.random else None
        p = p.next.next
    new_head, p = head.next, head
    while p:                                         # 3. unzip, restoring the input
        copy = p.next
        p.next = copy.next
        copy.next = copy.next.next if copy.next else None
        p = p.next
    return new_head


def main() -> None:
    c = Node(11)
    b = Node(13, c)
    a = Node(7, b)
    b.random, c.random = a, c
    copy = copy_random_list(a)
    is_true(copy is not a and copy.val == 7 and copy.random is None)
    is_true(copy.next.random is copy and copy.next.next.random is copy.next.next)
    is_true(a.next is b and b.next is c and c.next is None)


if __name__ == "__main__":
    main()
