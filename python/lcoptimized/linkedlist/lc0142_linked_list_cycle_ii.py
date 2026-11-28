"""LC 142 · Linked List Cycle II + LC 287 · Find the Duplicate Number
                                                  Java: linkedlist/LC0142_LinkedListCycleII.java

Pattern : Floyd. After slow/fast meet, pointers from head and from the meeting point meet at
          the cycle entry. Proof: 2(a+b) = a+b+kc  =>  a = kc - b.
Optimal : O(n) time, O(1) space. LC 287 treats i -> nums[i] as a linked list.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq, is_true
from lcoptimized.common.nodes import ListNode


def detect_cycle(head: Optional[ListNode]) -> Optional[ListNode]:
    slow = fast = head
    while fast and fast.next:
        slow, fast = slow.next, fast.next.next
        if slow is fast:
            p = head
            while p is not slow:
                p, slow = p.next, slow.next
            return p
    return None


def find_duplicate(nums: list[int]) -> int:
    slow, fast = nums[0], nums[nums[0]]
    while slow != fast:
        slow, fast = nums[slow], nums[nums[fast]]
    slow = 0
    while slow != fast:
        slow, fast = nums[slow], nums[fast]
    return slow


def main() -> None:
    head = ListNode.of(3, 2, 0, -4)
    head.next.next.next.next = head.next
    eq(detect_cycle(head).val, 2)
    is_true(detect_cycle(ListNode.of(1, 2)) is None)
    eq(find_duplicate([1, 3, 4, 2, 2]), 2)
    eq(find_duplicate([3, 1, 3, 4, 2]), 3)


if __name__ == "__main__":
    main()
