"""LC 1021 · Remove Outermost Parentheses (Easy)   Java: stack/LC1021_RemoveOutermostParentheses.java

Pattern : a depth counter replaces the stack - keep '(' when depth was > 0 before it, keep ')'
          when depth stays > 0 after it.
Optimal : O(n) time, O(1) extra.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def remove_outer_parentheses(s: str) -> str:
    out, depth = [], 0
    for c in s:
        if c == "(":
            if depth:
                out.append(c)
            depth += 1
        else:
            depth -= 1
            if depth:
                out.append(c)
    return "".join(out)


def main() -> None:
    eq(remove_outer_parentheses("(()())(())"), "()()()")
    eq(remove_outer_parentheses("(()()())"), "()()()")
    eq(remove_outer_parentheses("()()"), "")


if __name__ == "__main__":
    main()
