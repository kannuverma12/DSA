"""LC 20 · Valid Parentheses (Easy)                Java: stack/LC0020_ValidParentheses.java

Pattern : push the EXPECTED closer for each opener; a closer must match the top.
Optimal : O(n) time, O(n) space. Odd length fails fast.
Python  : a list is the idiomatic stack (append/pop are amortised O(1)).
"""
from __future__ import annotations

from lcoptimized.common.check import is_true

CLOSER = {"(": ")", "[": "]", "{": "}"}


def is_valid(s: str) -> bool:
    if len(s) % 2:
        return False
    stack = []
    for c in s:
        if c in CLOSER:
            stack.append(CLOSER[c])
        elif not stack or stack.pop() != c:
            return False
    return not stack


def main() -> None:
    is_true(is_valid("()[]{}"))
    is_true(is_valid("{[()]}"))
    is_true(not is_valid("(]"))
    is_true(not is_valid("((())("))
    is_true(not is_valid("]]"))


if __name__ == "__main__":
    main()
