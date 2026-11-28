"""LC 255 · Verify Preorder Sequence in BST (Medium)   Java: stack/LC0255_VerifyPreorderBST.java

Pattern : monotonic stack. Popping smaller values = moving into a right subtree, which raises
          the lower bound every later value must exceed.
Optimal : O(n) time, O(n) stack (O(1) extra by reusing the input as the stack - see Java).
Follow-ups: postorder variant (scan right-to-left); build BST from preorder in O(n) (LC 1008).
"""
from __future__ import annotations

from lcoptimized.common.check import is_true


def verify_preorder(preorder: list[int]) -> bool:
    lower = float("-inf")
    stack: list[int] = []
    for v in preorder:
        if v < lower:
            return False
        while stack and stack[-1] < v:
            lower = stack.pop()
        stack.append(v)
    return True


def main() -> None:
    is_true(verify_preorder([5, 2, 1, 3, 6]))
    is_true(not verify_preorder([5, 2, 6, 1, 3]))
    is_true(verify_preorder([40, 30, 35, 80, 100]))
    is_true(not verify_preorder([40, 30, 35, 20, 80, 100]))
    is_true(verify_preorder([]))


if __name__ == "__main__":
    main()
