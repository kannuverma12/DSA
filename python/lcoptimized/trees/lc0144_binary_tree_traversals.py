"""LC 144 / 94 / 145 · Preorder, Inorder, Postorder   Java: trees/LC0144_BinaryTreeTraversals.java

Iterative with a list as the stack: O(n) time, O(h) space.
Morris: O(n) time, O(1) space - threads each predecessor's right pointer back to the current
node, then removes the thread. The answer to "can you do it without a stack?".
Python  : recursive DFS hits the 1000-frame recursion limit on skewed trees; iterative
          traversal is the safe default for large inputs.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode, to_level_order


def preorder(root: Optional[TreeNode]) -> list[int]:
    out, stack = [], [root] if root else []
    while stack:
        node = stack.pop()
        out.append(node.val)
        if node.right:
            stack.append(node.right)
        if node.left:
            stack.append(node.left)
    return out


def inorder(root: Optional[TreeNode]) -> list[int]:
    out, stack, cur = [], [], root
    while cur or stack:
        while cur:
            stack.append(cur)
            cur = cur.left
        cur = stack.pop()
        out.append(cur.val)
        cur = cur.right
    return out


def postorder(root: Optional[TreeNode]) -> list[int]:
    """Reverse of (root, right, left)."""
    out, stack = [], [root] if root else []
    while stack:
        node = stack.pop()
        out.append(node.val)
        if node.left:
            stack.append(node.left)
        if node.right:
            stack.append(node.right)
    return out[::-1]


def morris(root: Optional[TreeNode], pre: bool) -> list[int]:
    out, cur = [], root
    while cur:
        if cur.left is None:
            out.append(cur.val)
            cur = cur.right
            continue
        pred = cur.left
        while pred.right and pred.right is not cur:
            pred = pred.right
        if pred.right is None:                    # first visit: thread and go left
            if pre:
                out.append(cur.val)
            pred.right = cur
            cur = cur.left
        else:                                     # second visit: unthread and go right
            pred.right = None
            if not pre:
                out.append(cur.val)
            cur = cur.right
    return out


def main() -> None:
    t = TreeNode.of(1, 2, 3, 4, 5, None, 6)
    eq(preorder(t), [1, 2, 4, 5, 3, 6])
    eq(inorder(t), [4, 2, 5, 1, 3, 6])
    eq(postorder(t), [4, 5, 2, 6, 3, 1])
    eq(morris(t, pre=True), [1, 2, 4, 5, 3, 6])
    eq(morris(t, pre=False), [4, 2, 5, 1, 3, 6])
    eq(to_level_order(t), [1, 2, 3, 4, 5, None, 6])       # tree restored


if __name__ == "__main__":
    main()
