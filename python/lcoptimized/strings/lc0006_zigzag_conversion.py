"""LC 6 · Zigzag Conversion (Medium)               Java: strings/LC0006_ZigzagConversion.java

Pattern : index arithmetic. cycle = 2(rows-1); row r takes k*cycle + r and, for middle rows,
          (k+1)*cycle - r.
Optimal : O(n) time.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def convert(s: str, num_rows: int) -> str:
    if num_rows == 1 or num_rows >= len(s):
        return s
    cycle = 2 * (num_rows - 1)
    out = []
    for r in range(num_rows):
        for k in range(r, len(s), cycle):
            out.append(s[k])
            diag = k + cycle - 2 * r
            if 0 < r < num_rows - 1 and diag < len(s):
                out.append(s[diag])
    return "".join(out)


def main() -> None:
    eq(convert("PAYPALISHIRING", 3), "PAHNAPLSIIGYIR")
    eq(convert("PAYPALISHIRING", 4), "PINALSIGYAHRPI")
    eq(convert("A", 1), "A")


if __name__ == "__main__":
    main()
