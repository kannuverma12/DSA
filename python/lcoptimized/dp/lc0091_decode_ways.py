"""LC 91 · Decode Ways (Medium)                    Java: dp/LC0091_DecodeWays.java

Pattern : Fibonacci-like. ways[i] = ways[i-1] (if s[i-1] != '0') + ways[i-2] (if s[i-2:i] in 10..26).
Optimal : O(n) time, O(1) space (two rolling variables).
Follow-up: '*' wildcards (LC 639) - same recurrence with multiplicities, mod 1e9+7.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def num_decodings(s: str) -> int:
    prev2, prev1 = 1, int(s[0] != "0")
    for i in range(1, len(s)):
        cur = prev1 if s[i] != "0" else 0
        if "10" <= s[i - 1:i + 1] <= "26":
            cur += prev2
        prev2, prev1 = prev1, cur
    return prev1


def main() -> None:
    for s, expected in [("12", 2), ("226", 3), ("06", 0), ("20", 1), ("100", 0), ("11106", 2)]:
        eq(num_decodings(s), expected)


if __name__ == "__main__":
    main()
