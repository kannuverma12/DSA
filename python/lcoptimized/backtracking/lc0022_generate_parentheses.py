"""LC 22 · Generate Parentheses (Medium)           Java: backtracking/LC0022_GenerateParentheses.java

Pattern : backtracking with two counters - add '(' while open < n, ')' while close < open.
          Invalid prefixes are never built.
Optimal : O(Catalan(n) * n). A shared list buffer avoids building a new string per node.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def generate_parenthesis(n: int) -> list[str]:
    out: list[str] = []
    buf: list[str] = []

    def dfs(open_: int, close: int) -> None:
        if len(buf) == 2 * n:
            out.append("".join(buf))
            return
        if open_ < n:
            buf.append("(")
            dfs(open_ + 1, close)
            buf.pop()
        if close < open_:
            buf.append(")")
            dfs(open_, close + 1)
            buf.pop()
    dfs(0, 0)
    return out


def main() -> None:
    eq(generate_parenthesis(3), ["((()))", "(()())", "(())()", "()(())", "()()()"])
    eq(generate_parenthesis(1), ["()"])
    eq(len(generate_parenthesis(8)), 1430)


if __name__ == "__main__":
    main()
