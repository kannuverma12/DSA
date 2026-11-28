"""LC 43 · Multiply Strings (Medium)               Java: strings/LC0043_MultiplyStrings.java

Pattern : grade-school multiplication; digit i * digit j lands at positions i+j and i+j+1.
Optimal : O(m*n). (Karatsuba is O(n^1.585) for huge inputs.)
Python  : str(int(a) * int(b)) would work - the problem forbids it.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def multiply(a: str, b: str) -> str:
    pos = [0] * (len(a) + len(b))
    for i in range(len(a) - 1, -1, -1):
        for j in range(len(b) - 1, -1, -1):
            total = (ord(a[i]) - 48) * (ord(b[j]) - 48) + pos[i + j + 1]
            pos[i + j + 1] = total % 10
            pos[i + j] += total // 10
    return "".join(map(str, pos)).lstrip("0") or "0"


def main() -> None:
    eq(multiply("123", "456"), "56088")
    eq(multiply("12", "12"), "144")
    eq(multiply("0", "9999"), "0")
    eq(multiply("999", "999"), "998001")


if __name__ == "__main__":
    main()
