"""LC 71 · Simplify Path (Medium)                  Java: stack/LC0071_SimplifyPath.java

Pattern : split on '/', push names, pop on "..", ignore "" and ".".
Optimal : O(n) time and space.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def simplify_path(path: str) -> str:
    stack: list[str] = []
    for part in path.split("/"):
        if part == "..":
            if stack:
                stack.pop()
        elif part and part != ".":
            stack.append(part)
    return "/" + "/".join(stack)


def main() -> None:
    eq(simplify_path("/home/"), "/home")
    eq(simplify_path("/a/./b/../../c/"), "/c")
    eq(simplify_path("/../"), "/")
    eq(simplify_path("/home//foo/../fcs"), "/home/fcs")
    eq(simplify_path("/.../a/../b"), "/.../b")


if __name__ == "__main__":
    main()
