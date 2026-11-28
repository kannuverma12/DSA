"""LC 32 · Longest Valid Parentheses (Hard)        Java: stack/LC0032_LongestValidParentheses.java

A) Index stack seeded with -1 ("last unmatched index"): O(n) time and space.
B) Two counter passes (left-to-right, then right-to-left): O(n) time, O(1) space - the answer
   to "can you do O(1) space?".
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def longest_valid_parentheses(s: str) -> int:
    stack, best = [-1], 0
    for i, c in enumerate(s):
        if c == "(":
            stack.append(i)
        else:
            stack.pop()
            if not stack:
                stack.append(i)              # unmatched ')' becomes the new base
            else:
                best = max(best, i - stack[-1])
    return best


def longest_valid_parentheses_o1(s: str) -> int:
    def scan(chars, opener: str) -> int:
        best = open_ = close = 0
        for c in chars:
            if c == opener:
                open_ += 1
            else:
                close += 1
            if open_ == close:
                best = max(best, 2 * close)
            elif close > open_:
                open_ = close = 0
        return best
    return max(scan(s, "("), scan(reversed(s), ")"))


def main() -> None:
    for s, expected in [("(()", 2), (")()())", 4), ("", 0), ("(()(())", 6), ("()(()", 2)]:
        eq(longest_valid_parentheses(s), expected)
        eq(longest_valid_parentheses_o1(s), expected)


if __name__ == "__main__":
    main()
