"""LC 108 · Sorted Array to BST + LC 109 · Sorted List to BST   Java: trees/LC0108_SortedToBST.java

Array : middle element as root, recurse on halves. O(n) time, O(log n) stack.
List  : simulate inorder - build left subtree of size k, take the current list node as root,
        advance, build the right. O(n), no repeated middle-finding (that is O(n log n)).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, TreeNode, inorder, to_level_order


def sorted_array_to_bst(nums: list[int]) -> Optional[TreeNode]:
    def build(lo: int, hi: int) -> Optional[TreeNode]:
        if lo > hi:
            return None
        mid = (lo + hi) // 2
        return TreeNode(nums[mid], build(lo, mid - 1), build(mid + 1, hi))
    return build(0, len(nums) - 1)


def sorted_list_to_bst(head: Optional[ListNode]) -> Optional[TreeNode]:
    n, p = 0, head
    while p:
        n, p = n + 1, p.next
    cursor = head

    def build(size: int) -> Optional[TreeNode]:
        nonlocal cursor
        if size == 0:
            return None
        left = build(size // 2)
        root = TreeNode(cursor.val, left)
        cursor = cursor.next
        root.right = build(size - size // 2 - 1)
        return root
    return build(n)


def main() -> None:
    eq(to_level_order(sorted_array_to_bst([-10, -3, 0, 5, 9])), [0, -10, 5, None, -3, None, 9])
    eq(list(inorder(sorted_list_to_bst(ListNode.of(-10, -3, 0, 5, 9)))), [-10, -3, 0, 5, 9])
    eq(to_level_order(sorted_list_to_bst(ListNode.of(-10, -3, 0, 5, 9))), [0, -3, 9, -10, None, 5])


if __name__ == "__main__":
    main()
